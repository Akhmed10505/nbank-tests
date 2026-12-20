package iteration2.ui;

import io.restassured.specification.RequestSpecification;
import api.models.AccountResponse;
import api.models.CreateAccountResponse;
import iteration1.ui.BaseUiTest;
import org.junit.jupiter.api.Test;
import api.requests.skelethon.ApiRequester;
import api.requests.skelethon.Endpoint;
import api.requests.steps.AccountSteps;
import api.requests.steps.AdminSteps;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;
import api.testdata.TestData;
import api.testdata.TestUser;
import ui.pages.BankAlert;
import ui.pages.UserDashboard;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public class TransferUiTests extends BaseUiTest {
    @Test
    public void userCanTransfer100ThroughUi() {
        TestUser user = AdminSteps.createUser();
        RequestSpecification userSpec = RequestSpecs.authAsUser(user.username(), user.password());
        AccountSteps accountSteps = new AccountSteps();

        long senderId = accountSteps.createFundedAccount(userSpec, TestData.TRANSFER_INITIAL_BALANCE);
        CreateAccountResponse receiver = (CreateAccountResponse)
                new ApiRequester(userSpec, ResponseSpecs.entityWasCreated())
                        .postAndExtract(Endpoint.CREATE_ACCOUNT, null);

        AccountResponse sender = getAccountById(userSpec, senderId);
        double senderBalanceBefore = sender.getBalance();
        double receiverBalanceBefore = accountSteps.getBalance(userSpec, receiver.getId());

        authAsUser(user);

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
    public void userCannotTransferMoreThan10000ThroughUi() {
        TestUser user = AdminSteps.createUser();
        RequestSpecification userSpec = RequestSpecs.authAsUser(user.username(), user.password());
        AccountSteps accountSteps = new AccountSteps();

        long senderId = accountSteps.createFundedAccount(
                userSpec, TestData.TRANSFER_INITIAL_BALANCE);
        CreateAccountResponse receiver = (CreateAccountResponse)
                new ApiRequester(userSpec, ResponseSpecs.entityWasCreated())
                        .postAndExtract(Endpoint.CREATE_ACCOUNT, null);

        AccountResponse sender = getAccountById(userSpec, senderId);
        double senderBalanceBefore = sender.getBalance();
        double receiverBalanceBefore = accountSteps.getBalance(userSpec, receiver.getId());

        authAsUser(user);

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
    public void userCannotTransferWithoutConfirmationThroughUi() {
        TestUser user = AdminSteps.createUser();
        RequestSpecification userSpec = RequestSpecs.authAsUser(user.username(), user.password());
        AccountSteps accountSteps = new AccountSteps();

        long senderId = accountSteps.createFundedAccount(userSpec, BigDecimal.valueOf(500));
        CreateAccountResponse receiver = (CreateAccountResponse)
                new ApiRequester(userSpec, ResponseSpecs.entityWasCreated())
                        .postAndExtract(Endpoint.CREATE_ACCOUNT, null);

        AccountResponse sender = getAccountById(userSpec, senderId);
        double senderBalanceBefore = sender.getBalance();
        double receiverBalanceBefore = accountSteps.getBalance(userSpec, receiver.getId());

        authAsUser(user);

        new UserDashboard().open().openTransfer()
                .transfer(sender.getAccountNumber(), user.username(),
                        receiver.getAccountNumber(), "100", false)
                .checkAlertMessageAndAccept(BankAlert.TRANSFER_NOT_CONFIRMED.getMessage());

        assertThat(accountSteps.getBalance(userSpec, senderId))
                .isEqualTo(senderBalanceBefore);
        assertThat(accountSteps.getBalance(userSpec, receiver.getId()))
                .isEqualTo(receiverBalanceBefore);
    }

    private AccountResponse getAccountById(RequestSpecification userSpec, long accountId) {
        AccountResponse[] accounts = new ApiRequester(userSpec, ResponseSpecs.returnsOk())
                .get(Endpoint.CUSTOMER_ACCOUNTS)
                .extract()
                .as(AccountResponse[].class);

        return Arrays.stream(accounts)
                .filter(account -> account.getId() == accountId)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Счёт с id " + accountId + " не найден"));
    }
}
