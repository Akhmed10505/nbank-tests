package iteration2.api;

import api.requests.skelethon.requesters.CrudRequester;
import api.requests.steps.DataBaseSteps;
import api.dao.AccountDao;
import api.generators.RandomModelGenerator;
import api.models.TransferRequest;
import common.annotations.APIVersion;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import api.requests.skelethon.Endpoint;
import api.specs.ResponseSpecs;
import api.testdata.TestData;

import java.math.BigDecimal;
import java.util.stream.Stream;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.within;

public class TransferTests extends BaseTest {

    public static Stream<Arguments> validTransferCases() {
        return Stream.of(
                Arguments.of("минимальный перевод", TestData.MIN_AMOUNT),
                Arguments.of("выше минимального", TestData.AMOUNT_ABOVE_MINIMUM),
                Arguments.of("ниже максимального", TestData.TRANSFER_BELOW_MAXIMUM),
                Arguments.of("максимальный перевод", TestData.MAX_TRANSFER_AMOUNT)
        );
    }

    public static Stream<Arguments> invalidTransferCases() {
        return Stream.of(
                Arguments.of("нулевой перевод", BigDecimal.ZERO, TestData.TRANSFER_INITIAL_BALANCE),
                Arguments.of("выше максимума", TestData.TRANSFER_ABOVE_MAXIMUM, TestData.TRANSFER_INITIAL_BALANCE),
                Arguments.of("отрицательный перевод", BigDecimal.valueOf(-1), TestData.TRANSFER_INITIAL_BALANCE),
                Arguments.of("недостаточно средств", TestData.INSUFFICIENT_TRANSFER_AMOUNT, TestData.INSUFFICIENT_TRANSFER_BALANCE)
        );
    }

    @ParameterizedTest(name = "Перевод проходит: {0}")
    @MethodSource("validTransferCases")
    public void userCanTransferValidAmount(String caseName, BigDecimal amount) {
        BigDecimal senderStartBalance = TestData.TRANSFER_INITIAL_BALANCE;

        long senderId = accountSteps.createFundedAccount(
                userSpec,
                senderStartBalance
        );
        long receiverId = accountSteps.createAccount(userSpec);

        sendTransfer(senderId, receiverId, amount, ResponseSpecs.returnsOk());

        assertThat(accountSteps.getBalance(userSpec, senderId))
                .isCloseTo(
                        senderStartBalance.subtract(amount).doubleValue(),
                        within(0.001)
                );

        assertThat(accountSteps.getBalance(userSpec, receiverId))
                .isCloseTo(amount.doubleValue(), within(0.001));

        AccountDao senderDao = DataBaseSteps.getAccountById(senderId);
        AccountDao receiverDao = DataBaseSteps.getAccountById(receiverId);
        assertThat(senderDao).isNotNull();
        assertThat(receiverDao).isNotNull();
        assertThat(senderDao.getBalance()).isCloseTo(senderStartBalance.subtract(amount).doubleValue(), within(0.001));
        assertThat(receiverDao.getBalance()).isCloseTo(amount.doubleValue(), within(0.001));
    }

    @ParameterizedTest(name = "Перевод отклоняется: {0}")
    @MethodSource("invalidTransferCases")
    public void userCannotTransferInvalidAmount(
            String caseName,
            BigDecimal amount,
            BigDecimal senderStartBalance
    ) {
        long senderId = accountSteps.createFundedAccount(
                userSpec,
                senderStartBalance
        );
        long receiverId = accountSteps.createAccount(userSpec);

        sendTransfer(senderId, receiverId, amount, ResponseSpecs.returnsBadRequest());

        assertThat(accountSteps.getBalance(userSpec, senderId))
                .isCloseTo(senderStartBalance.doubleValue(), within(0.001));

        assertThat(accountSteps.getBalance(userSpec, receiverId))
                .isCloseTo(TestData.ZERO_BALANCE.doubleValue(), within(0.001));

        AccountDao senderDao = DataBaseSteps.getAccountById(senderId);
        AccountDao receiverDao = DataBaseSteps.getAccountById(receiverId);
        assertThat(senderDao).isNotNull();
        assertThat(receiverDao).isNotNull();
        assertThat(senderDao.getBalance()).isCloseTo(senderStartBalance.doubleValue(), within(0.001));
        assertThat(receiverDao.getBalance()).isZero();
    }

    @Test
    @APIVersion("with_validation_fix")
    public void userCannotTransferBelowMinimumOnValidationFix() {
        BigDecimal senderStartBalance = TestData.TRANSFER_INITIAL_BALANCE;
        long senderId = accountSteps.createFundedAccount(userSpec, senderStartBalance);
        long receiverId = accountSteps.createAccount(userSpec);

        sendTransfer(senderId, receiverId, TestData.AMOUNT_BELOW_MINIMUM,
                ResponseSpecs.returnsBadRequest());

        assertThat(accountSteps.getBalance(userSpec, senderId))
                .isCloseTo(senderStartBalance.doubleValue(), within(0.001));
        assertThat(accountSteps.getBalance(userSpec, receiverId)).isZero();
    }

    @Test
    @APIVersion("with_database_with_fix")
    public void transferBelowMinimumLeavesBalancesUnchangedOnDatabase() {
        BigDecimal senderStartBalance = TestData.TRANSFER_INITIAL_BALANCE;
        long senderId = accountSteps.createFundedAccount(userSpec, senderStartBalance);
        long receiverId = accountSteps.createAccount(userSpec);

        sendTransfer(senderId, receiverId, TestData.AMOUNT_BELOW_MINIMUM,
                ResponseSpecs.returnsOk());

        AccountDao senderDao = DataBaseSteps.getAccountById(senderId);
        AccountDao receiverDao = DataBaseSteps.getAccountById(receiverId);

        assertThat(senderDao).isNotNull();
        assertThat(receiverDao).isNotNull();
        assertThat(senderDao.getBalance()).isEqualTo(senderStartBalance.doubleValue());
        assertThat(receiverDao.getBalance()).isZero();
    }

    private void sendTransfer(long senderId, long receiverId, BigDecimal amount, io.restassured.specification.ResponseSpecification responseSpec) {
        TransferRequest request = RandomModelGenerator.generate(
                TransferRequest.class,
                generated -> {
                    generated.setSenderAccountId(senderId);
                    generated.setReceiverAccountId(receiverId);
                    generated.setAmount(amount.doubleValue());
                }
        );

        new CrudRequester(userSpec, Endpoint.TRANSFER, responseSpec)
                .post(request);
    }
}
