package iteration1.api;

import api.dao.AccountDao;
import api.dao.comparison.DaoAndModelAssertions;
import api.models.CreateAccountResponse;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.ValidatedCrudRequester;
import api.requests.steps.AdminSteps;
import api.requests.steps.DataBaseSteps;
import api.requests.steps.UserSteps;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;
import api.testdata.TestUser;

import org.junit.jupiter.api.Test;



public class CreateAccountTests extends BaseTest {

    @Test
    public void userCanCreateAccountTest() {
        TestUser user = AdminSteps.createUser();

        CreateAccountResponse account = new ValidatedCrudRequester<CreateAccountResponse>(
                        RequestSpecs.authAsUser(user.username(), user.password()),
                        Endpoint.CREATE_ACCOUNT, ResponseSpecs.entityWasCreated())
                        .post(null);

        softly.assertThat(new UserSteps(user.username(), user.password()).getAllAccounts())
                .extracting(CreateAccountResponse::getId)
                .contains(account.getId());

        AccountDao accountDao = DataBaseSteps.getAccountByAccountNumber(account.getAccountNumber());
        DaoAndModelAssertions.assertThat(account, accountDao).match();
    }

    @Test
    public void userCanGetAccountsTest() {
        TestUser user = AdminSteps.createUser();

        softly.assertThat(new UserSteps(user.username(), user.password()).getAllAccounts())
                .isEmpty();

        softly.assertThat(DataBaseSteps.getAccountByCustomerId(user.id())).isNull();
    }
}
