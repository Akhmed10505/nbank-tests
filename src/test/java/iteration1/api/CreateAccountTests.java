package iteration1.api;

import api.models.CreateAccountResponse;
import api.requests.steps.AccountSteps;
import api.requests.steps.AdminSteps;
import api.requests.steps.UserSteps;
import api.specs.RequestSpecs;
import api.testdata.TestUser;

import org.junit.jupiter.api.Test;



public class CreateAccountTests extends BaseTest {

    @Test
    public void userCanCreateAccountTest() {
        TestUser user = AdminSteps.createUser();

        long createdAccountId = new AccountSteps().createAccount(
                RequestSpecs.authAsUser(user.username(), user.password()));

        softly.assertThat(new UserSteps(user.username(), user.password()).getAllAccounts())
                .extracting(CreateAccountResponse::getId)
                .contains(createdAccountId);
    }

    @Test
    public void userCanGetAccountsTest() {
        TestUser user = AdminSteps.createUser();

        softly.assertThat(new UserSteps(user.username(), user.password()).getAllAccounts())
                .isEmpty();
    }
}
