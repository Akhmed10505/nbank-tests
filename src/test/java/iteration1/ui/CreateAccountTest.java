package iteration1.ui;

import api.models.CreateAccountResponse;
import org.junit.jupiter.api.Test;

import api.requests.skelethon.ApiRequester;
import api.requests.skelethon.Endpoint;
import api.requests.steps.AdminSteps;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;
import api.testdata.TestUser;
import ui.pages.BankAlert;
import ui.pages.UserDashboard;


import static org.assertj.core.api.Assertions.assertThat;

public class CreateAccountTest extends BaseUiTest {
    @Test
    public void userCanCreateAccountTest() {
        TestUser user = AdminSteps.createUser();
        authAsUser(user);

        UserDashboard dashboard = new UserDashboard().open().createNewAccount();
        String alertText = dashboard.readAlertAndAccept();

        CreateAccountResponse[] accounts = new ApiRequester(
                RequestSpecs.authAsUser(user.username(), user.password()),
                ResponseSpecs.returnsOk())
                .get(Endpoint.CUSTOMER_ACCOUNTS)
                .extract()
                .as(CreateAccountResponse[].class);

        assertThat(accounts).hasSize(1);

        CreateAccountResponse account = accounts[0];
        assertThat(account.getAccountNumber()).isNotBlank();
        assertThat(alertText)
                .isEqualTo(BankAlert.ACCOUNT_CREATED.getMessage() + account.getAccountNumber());
        assertThat(account.getBalance()).isZero();
    }
}
