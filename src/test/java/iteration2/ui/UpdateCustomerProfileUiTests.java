package iteration2.ui;

import api.requests.skelethon.requesters.CrudRequester;
import api.requests.steps.DataBaseSteps;
import api.dao.UserDao;
import com.codeborne.selenide.Condition;
import common.annotations.UserSession;
import common.storage.SessionStorage;
import io.restassured.specification.RequestSpecification;
import api.models.CustomerProfileResponse;
import api.models.UpdateCustomerProfileRequest;
import iteration1.ui.BaseUiTest;
import org.junit.jupiter.api.Test;
import api.requests.skelethon.Endpoint;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;
import api.testdata.TestUser;
import ui.pages.BankAlert;
import ui.pages.UserDashboard;


import static org.assertj.core.api.Assertions.assertThat;

public class UpdateCustomerProfileUiTests extends BaseUiTest {
    @Test
    @UserSession
    public void userCanUpdateNameThroughUi() {
        TestUser user = SessionStorage.getUser();
        RequestSpecification userSpec =
                RequestSpecs.authAsUser(user.username(), user.password());

        String currentName = "Jane Doe";
        String newName = "John Smith";

        new CrudRequester(userSpec, Endpoint.CUSTOMER_PROFILE, ResponseSpecs.returnsOk())
                .put(UpdateCustomerProfileRequest.builder().name(currentName).build());

        new UserDashboard().open().openProfile(user.username())
                .waitForCurrentName(currentName)
                .saveName(newName)
                .checkAlertMessageAndAccept(BankAlert.NAME_UPDATED.getMessage())
                .goHome()
                .getWelcomeText()
                .shouldHave(Condition.text("Welcome, " + newName + "!"));

        assertThat(getProfile(userSpec).getName()).isEqualTo(newName);

        UserDao userDao = DataBaseSteps.getUserById(user.id());
        assertThat(userDao).isNotNull();
        assertThat(userDao.getName()).isEqualTo(newName);
    }

    @Test
    @UserSession
    public void userCannotSaveNameWithDigitsThroughUi() {
        TestUser user = SessionStorage.getUser();
        RequestSpecification userSpec = RequestSpecs.authAsUser(user.username(), user.password());

        new CrudRequester(userSpec, Endpoint.CUSTOMER_PROFILE, ResponseSpecs.returnsOk())
                .put(UpdateCustomerProfileRequest.builder().name("Jane Doe").build());

        new UserDashboard().open().openProfile(user.username())
                .waitForCurrentName("Jane Doe")
                .saveName("John123 Smith")
                .checkAlertMessageAndAccept(BankAlert.INVALID_NAME.getMessage());
        assertThat(getProfile(userSpec).getName()).isEqualTo("Jane Doe");

        UserDao userDao = DataBaseSteps.getUserById(user.id());
        assertThat(userDao).isNotNull();
        assertThat(userDao.getName()).isEqualTo("Jane Doe");
    }

    private CustomerProfileResponse getProfile(RequestSpecification userSpec) {
        return new CrudRequester(userSpec, Endpoint.CUSTOMER_PROFILE, ResponseSpecs.returnsOk())
                .get()
                .extract()
                .as(CustomerProfileResponse.class);
    }
}
