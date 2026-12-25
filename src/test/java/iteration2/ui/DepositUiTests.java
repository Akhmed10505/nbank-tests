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
import api.testdata.TestUser;
import ui.pages.BankAlert;
import ui.pages.UserDashboard;


import static org.assertj.core.api.Assertions.assertThat;

public class DepositUiTests extends BaseUiTest {
    @Test
    @UserSession
    public void userCanDeposit100ThroughUi() {
        TestUser user = SessionStorage.getUser();
        RequestSpecification userSpec = RequestSpecs.authAsUser(user.username(), user.password());
        AccountSteps accountSteps = new AccountSteps();

        CreateAccountResponse account = (CreateAccountResponse)
                new ApiRequester(userSpec, ResponseSpecs.entityWasCreated())
                        .postAndExtract(Endpoint.CREATE_ACCOUNT, null);
        double balanceBefore = accountSteps.getBalance(userSpec, account.getId());

        new UserDashboard().open().openDeposit()
                .deposit(account.getAccountNumber(), "100")
                .checkAlertMessageAndAccept(
                        BankAlert.DEPOSIT_SUCCEEDED.getMessage()
                                .formatted("100", account.getAccountNumber()));

        assertThat(accountSteps.getBalance(userSpec, account.getId()))
                .isEqualTo(balanceBefore + 100);
    }

    @Test
    @UserSession
    public void userCannotDepositMoreThan5000ThroughUi() {
        TestUser user = SessionStorage.getUser();
        RequestSpecification userSpec = RequestSpecs.authAsUser(user.username(), user.password());
        AccountSteps accountSteps = new AccountSteps();

        CreateAccountResponse account = (CreateAccountResponse)
                new ApiRequester(userSpec, ResponseSpecs.entityWasCreated())
                        .postAndExtract(Endpoint.CREATE_ACCOUNT, null);
        double balanceBefore = accountSteps.getBalance(userSpec, account.getId());

        new UserDashboard().open().openDeposit()
                .deposit(account.getAccountNumber(), "5000.01")
                .checkAlertMessageAndAccept(BankAlert.DEPOSIT_LIMIT_EXCEEDED.getMessage());

        assertThat(accountSteps.getBalance(userSpec, account.getId()))
                .isEqualTo(balanceBefore);
    }
}
