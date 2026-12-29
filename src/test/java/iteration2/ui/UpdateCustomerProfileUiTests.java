package iteration2.ui;

import com.codeborne.selenide.Condition;
import common.annotations.UserSession;
import common.storage.SessionStorage;
import io.restassured.specification.RequestSpecification;
import api.models.CustomerProfileResponse;
import api.models.UpdateCustomerProfileRequest;
import iteration1.ui.BaseUiTest;
import org.junit.jupiter.api.Test;
import api.requests.skelethon.ApiRequester;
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
        RequestSpecification userSpec = RequestSpecs.authAsUser(user.username(), user.password());

        new UserDashboard().open().openProfile(user.username())
                .saveName("John Smith")
                .checkAlertMessageAndAccept(BankAlert.NAME_UPDATED.getMessage())
                .goHome()
                .getWelcomeText()
                .shouldHave(Condition.text("Welcome, John Smith!"));

        assertThat(getProfile(userSpec).getName()).isEqualTo("John Smith");
    }

    @Test
    @UserSession
    public void userCannotSaveNameWithDigitsThroughUi() {
        TestUser user = SessionStorage.getUser();
        RequestSpecification userSpec = RequestSpecs.authAsUser(user.username(), user.password());

        new ApiRequester(userSpec, ResponseSpecs.returnsOk())
                .put(Endpoint.CUSTOMER_PROFILE,
                        UpdateCustomerProfileRequest.builder().name("Jane Doe").build());

        new UserDashboard().open().openProfile(user.username())
                .saveName("John123 Smith")
                .checkAlertMessageAndAccept(BankAlert.INVALID_NAME.getMessage());

        assertThat(getProfile(userSpec).getName()).isEqualTo("Jane Doe");
    }

    private CustomerProfileResponse getProfile(RequestSpecification userSpec) {
        return new ApiRequester(userSpec, ResponseSpecs.returnsOk())
                .get(Endpoint.CUSTOMER_PROFILE)
                .extract()
                .as(CustomerProfileResponse.class);
    }
}
