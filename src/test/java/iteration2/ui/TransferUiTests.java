package iteration2.ui;

import common.annotations.UserSession;
import common.storage.SessionStorage;
import io.restassured.specification.RequestSpecification;
import api.models.CreateAccountResponse;
import iteration1.ui.BaseUiTest;
import org.junit.jupiter.api.Test;
import api.requests.skelethon.ApiRequester;
import api.requests.skelethon.Endpoint;
import api.requests.steps.AccountSteps;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;
import api.testdata.TestData;
import api.testdata.TestUser;
import ui.pages.BankAlert;
import ui.pages.UserDashboard;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

public class TransferUiTests extends BaseUiTest {
    @Test
    @UserSession
    public void userCanTransfer100ThroughUi() {
        TestUser user = SessionStorage.getUser();
        RequestSpecification userSpec = RequestSpecs.authAsUser(user.username(), user.password());
        AccountSteps accountSteps = new AccountSteps();

        long senderId = accountSteps.createFundedAccount(
                userSpec, TestData.TRANSFER_INITIAL_BALANCE);
        CreateAccountResponse receiver = (CreateAccountResponse)
                new ApiRequester(userSpec, ResponseSpecs.entityWasCreated())
                        .postAndExtract(Endpoint.CREATE_ACCOUNT, null);

        CreateAccountResponse sender = getAccountById(senderId);
        double senderBalanceBefore = sender.getBalance();
        double receiverBalanceBefore = accountSteps.getBalance(userSpec, receiver.getId());

        new UserDashboard().open().openTransfer()
                .transfer(sender.getAccountNumber(), user.username(),
                        receiver.getAccountNumber(), "100", true)
                .checkAlertMessageAndAccept(
                        BankAlert.TRANSFER_SUCCEEDED.getMessage()
                                .formatted("100", receiver.getAccountNumber()));

        assertThat(accountSteps.getBalance(userSpec, senderId))
                .isEqualTo(senderBalanceBefore - 100);
        assertThat(accountSteps.getBalance(userSpec, receiver.getId()))
                .isEqualTo(receiverBalanceBefore + 100);
    }

    @Test
    @UserSession
    public void userCannotTransferMoreThan10000ThroughUi() {
        TestUser user = SessionStorage.getUser();
        RequestSpecification userSpec = RequestSpecs.authAsUser(user.username(), user.password());
        AccountSteps accountSteps = new AccountSteps();

        long senderId = accountSteps.createFundedAccount(
                userSpec, TestData.TRANSFER_INITIAL_BALANCE);
        CreateAccountResponse receiver = (CreateAccountResponse)
                new ApiRequester(userSpec, ResponseSpecs.entityWasCreated())
                        .postAndExtract(Endpoint.CREATE_ACCOUNT, null);

        CreateAccountResponse sender = getAccountById(senderId);
        double senderBalanceBefore = sender.getBalance();
        double receiverBalanceBefore = accountSteps.getBalance(userSpec, receiver.getId());

        new UserDashboard().open().openTransfer()
                .transfer(sender.getAccountNumber(), user.username(),
                        receiver.getAccountNumber(), "10000.01", true)
                .checkAlertMessageAndAccept(BankAlert.TRANSFER_LIMIT_EXCEEDED.getMessage());

        assertThat(accountSteps.getBalance(userSpec, senderId))
                .isEqualTo(senderBalanceBefore);
        assertThat(accountSteps.getBalance(userSpec, receiver.getId()))
                .isEqualTo(receiverBalanceBefore);
    }

    @Test
    @UserSession
    public void userCannotTransferWithoutConfirmationThroughUi() {
        TestUser user = SessionStorage.getUser();
        RequestSpecification userSpec = RequestSpecs.authAsUser(user.username(), user.password());
        AccountSteps accountSteps = new AccountSteps();

        long senderId = accountSteps.createFundedAccount(userSpec, BigDecimal.valueOf(500));
        CreateAccountResponse receiver = (CreateAccountResponse)
                new ApiRequester(userSpec, ResponseSpecs.entityWasCreated())
                        .postAndExtract(Endpoint.CREATE_ACCOUNT, null);

        CreateAccountResponse sender = getAccountById(senderId);
        double senderBalanceBefore = sender.getBalance();
        double receiverBalanceBefore = accountSteps.getBalance(userSpec, receiver.getId());

        new UserDashboard().open().openTransfer()
                .transfer(sender.getAccountNumber(), user.username(),
                        receiver.getAccountNumber(), "100", false)
                .checkAlertMessageAndAccept(BankAlert.TRANSFER_NOT_CONFIRMED.getMessage());

        assertThat(accountSteps.getBalance(userSpec, senderId))
                .isEqualTo(senderBalanceBefore);
        assertThat(accountSteps.getBalance(userSpec, receiver.getId()))
                .isEqualTo(receiverBalanceBefore);
    }

    private CreateAccountResponse getAccountById(long accountId) {
        return SessionStorage.getSteps().getAllAccounts().stream()
                .filter(account -> account.getId() == accountId)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Счёт с id " + accountId + " не найден"));
    }
}
