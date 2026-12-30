package iteration2.api;


import api.dao.AccountDao;
import api.models.TransferResponse;
import api.requests.steps.AdminSteps;
import api.requests.steps.DataBaseSteps;
import api.requests.steps.FraudTransferSteps;
import api.specs.RequestSpecs;
import api.testdata.TestUser;
import common.annotations.FraudCheckMock;
import common.extensions.FraudCheckWireMockExtension;
import common.mocks.FraudCheckStub;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

@ExtendWith(FraudCheckWireMockExtension.class)
@Execution(ExecutionMode.SAME_THREAD)
public class TransferWithFraudCheckTest extends BaseTest {

    private static final BigDecimal INITIAL_BALANCE = new BigDecimal("500.00");
    private static final BigDecimal TRANSFER_AMOUNT = new BigDecimal("100.00");

    private final FraudTransferSteps fraudSteps = new FraudTransferSteps();

    private long senderId;
    private long receiverId;

    @BeforeEach
    public void prepareAccounts() {

        senderId = accountSteps.createAccount(userSpec);
        fraudSteps.deposit(userSpec, senderId, INITIAL_BALANCE);

        TestUser receiver = AdminSteps.createUser();
        RequestSpecification receiverSpec = RequestSpecs.authAsUser(
                receiver.username(), receiver.password());
        receiverId = accountSteps.createAccount(receiverSpec);

        assertThat(readBalance(senderId)).isEqualTo(INITIAL_BALANCE.doubleValue());
        assertThat(readBalance(receiverId)).isZero();
    }

    @Test
    @FraudCheckMock(decision = "APPROVED")
    public void approvedTransferUpdatesBothBalances() {
        assertTransfer("APPROVED", INITIAL_BALANCE.subtract(TRANSFER_AMOUNT), TRANSFER_AMOUNT);
    }

    @Test
    @FraudCheckMock(decision = "BLOCKED")
    public void blockedTransferLeavesBalancesUnchanged() {
        assertBalancesUnchanged("BLOCKED");
    }

    @ParameterizedTest
    @CsvSource({"REVIEW_REQUIRED, false", "APPROVED, true"})
    @FraudCheckMock
    public void transferRequiringReviewLeavesBalancesUnchanged(String decision, boolean requiresManualReview, FraudCheckStub mock) {
        mock.answer(decision, requiresManualReview, false);

        assertBalancesUnchanged("MANUAL_REVIEW_REQUIRED");
    }

    @ParameterizedTest
    @CsvSource({"VERIFICATION_REQUIRED, false", "APPROVED, true"})
    @FraudCheckMock
    public void transferRequiringVerificationLeavesBalancesUnchanged(String decision, boolean additionalVerificationRequired, FraudCheckStub mock) {
        mock.answer(decision, false, additionalVerificationRequired);

        assertBalancesUnchanged("VERIFICATION_REQUIRED");
    }

    @ParameterizedTest
    @EnumSource(FraudCheckStub.Failure.class)
    @FraudCheckMock
    public void fraudServiceFailureSendsTransferToManualReview(FraudCheckStub.Failure failure, FraudCheckStub mock) {
        mock.failWith(failure);

        assertBalancesUnchanged("MANUAL_REVIEW_REQUIRED");
    }

    private void assertBalancesUnchanged(String expectedStatus) {
        assertTransfer(expectedStatus, INITIAL_BALANCE, BigDecimal.ZERO);
    }

    private void assertTransfer(String expectedStatus, BigDecimal expectedSenderBalance, BigDecimal expectedReceiverBalance) {
        TransferResponse response = fraudSteps.transfer(userSpec, senderId, receiverId, TRANSFER_AMOUNT);

        assertSoftly(softly -> {
            softly.assertThat(response.getStatus())
                    .as("Статус перевода")
                    .isEqualTo(expectedStatus);

            softly.assertThat(response.getSenderAccountId())
                    .as("ID счёта отправителя")
                    .isEqualTo(senderId);

            softly.assertThat(response.getReceiverAccountId())
                    .as("ID счёта получателя")
                    .isEqualTo(receiverId);

            softly.assertThat(response.getAmount())
                    .as("Сумма перевода")
                    .isEqualTo(TRANSFER_AMOUNT.doubleValue());

            softly.assertThat(readBalance(senderId))
                    .as("Баланс отправителя в PostgreSQL")
                    .isEqualTo(expectedSenderBalance.doubleValue());

            softly.assertThat(readBalance(receiverId))
                    .as("Баланс получателя в PostgreSQL")
                    .isEqualTo(expectedReceiverBalance.doubleValue());
        });
    }

    private double readBalance(long accountId) {
        AccountDao account = DataBaseSteps.getAccountById(accountId);
        assertThat(account).as("Счёт в PostgreSQL с ID %s", accountId).isNotNull();
        return account.getBalance();
    }

}
