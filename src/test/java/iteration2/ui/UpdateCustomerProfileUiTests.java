package iteration2.ui;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Configuration;
import io.restassured.specification.RequestSpecification;
import api.models.CustomerProfileResponse;
import api.models.LoginUserRequest;
import api.models.UpdateCustomerProfileRequest;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Alert;
import api.requests.skelethon.ApiRequester;
import api.requests.skelethon.Endpoint;
import api.requests.steps.AdminSteps;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;
import api.testdata.TestUser;

import java.util.Map;

import static com.codeborne.selenide.Selenide.*;
import static org.assertj.core.api.Assertions.assertThat;

public class UpdateCustomerProfileUiTests {
    @BeforeAll
    public static void setupSelenoid() {
        Configuration.remote = "http://localhost:4444/wd/hub";
        Configuration.baseUrl = "http://192.168.1.226:3000";
        Configuration.browser = "chrome";
        Configuration.browserSize = "1920x1080";
        Configuration.browserCapabilities.setCapability(
                "selenoid:options",
                Map.of("enableVNC", true, "enableLog", true)
        );
    }

    @Test
    public void userCanUpdateNameThroughUi() {
        TestUser user = AdminSteps.createUser();

        RequestSpecification userSpec = RequestSpecs.authAsUser(user.username(), user.password());

        loginToUi(user);

        openProfile(user);

        $("input[placeholder='Enter new name']").shouldBe(Condition.visible)
                .setValue("John Smith");

        $$("button").findBy(Condition.text("Save Changes")).click();

        Alert alert = webdriver().driver().switchTo().alert();

        assertThat(alert.getText()).isEqualTo("✅ Name updated successfully!");

        alert.accept();

        $$("a, button").findBy(Condition.text("Home")).shouldBe(Condition.visible)
                .click();

        $("body").shouldHave(Condition.text("Welcome, John Smith!"));
        assertThat(getProfile(userSpec).getName()).isEqualTo("John Smith");
    }

    @Test
    public void userCannotSaveNameWithDigitsThroughUi() {
        TestUser user = AdminSteps.createUser();

        RequestSpecification userSpec = RequestSpecs.authAsUser(user.username(), user.password());

        new ApiRequester(userSpec, ResponseSpecs.returnsOk())
                .put(Endpoint.CUSTOMER_PROFILE, UpdateCustomerProfileRequest.builder()
                                .name("Jane Doe")
                                .build());

        loginToUi(user);

        openProfile(user);

        $("input[placeholder='Enter new name']").shouldBe(Condition.visible)
                .setValue("John123 Smith");

        $$("button").findBy(Condition.text("Save Changes"))
                .shouldBe(Condition.visible).click();

        Alert alert = switchTo().alert();

        assertThat(alert.getText()).isEqualTo("Name must contain two words with letters only");

        alert.accept();

        assertThat(getProfile(userSpec).getName()).isEqualTo("Jane Doe");
    }

    private void openProfile(TestUser user) {
        $$("*")
                .findBy(Condition.exactText("@" + user.username()))
                .shouldBe(Condition.visible)
                .click();
    }

    private CustomerProfileResponse getProfile(RequestSpecification userSpec) {
        return new ApiRequester(userSpec, ResponseSpecs.returnsOk())
                .get(Endpoint.CUSTOMER_PROFILE)
                .extract()
                .as(CustomerProfileResponse.class);
    }

    private void loginToUi(TestUser user) {
        String authorization = new ApiRequester(
                RequestSpecs.unauthSpec(),
                ResponseSpecs.returnsOk())
                .post(Endpoint.LOGIN, LoginUserRequest.builder()
                                .username(user.username())
                                .password(user.password())
                                .build())
                .extract()
                .header("Authorization");

        open("/");

        executeJavaScript("localStorage.setItem('authToken', arguments[0]);", authorization);

        open("/dashboard");
    }
}
