package iteration1.ui;

import api.models.CreateUserRequest;
import com.codeborne.selenide.Condition;
import common.annotations.Browsers;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.Test;
import api.requests.steps.AdminSteps;
import api.specs.RequestSpecs;
import api.testdata.TestUser;
import ui.pages.AdminPanel;
import ui.pages.LoginPage;
import ui.pages.UserDashboard;


import static api.configs.FrameworkConstants.AUTHORIZATION_HEADER;
import static api.requests.skelethon.Endpoint.CREATE_USER;
import static api.requests.skelethon.Endpoint.CUSTOMER_PROFILE;
import static com.codeborne.selenide.Selenide.executeJavaScript;
import static io.restassured.RestAssured.given;

public class LoginUserTest extends BaseUiTest {

    @Test
    @Browsers({"chrome"})
    public void adminCanLoginWithCorrectDataTest() {
        CreateUserRequest admin = CreateUserRequest.getAdmin();

        new LoginPage().open().login(admin.getUsername(), admin.getPassword())
                .getPage(AdminPanel.class).getAdminPanelText().shouldBe(Condition.visible);

        String authorization = executeJavaScript("return localStorage.getItem('authToken');");
        given().spec(RequestSpecs.unauthSpec())
                .header(AUTHORIZATION_HEADER, authorization)
                .get(CREATE_USER.getPath())
                .then().statusCode(HttpStatus.SC_OK);
    }

    @Test
    public void userCanLoginWithCorrectDataTest() {
        TestUser user = AdminSteps.createUser();

        new LoginPage().open().login(user.username(), user.password())
                .getPage(UserDashboard.class).getWelcomeText()
                .shouldBe(Condition.visible).shouldHave(Condition.text("Welcome, noname!"));

        String authorization = executeJavaScript("return localStorage.getItem('authToken');");
        given().spec(RequestSpecs.unauthSpec())
                .header(AUTHORIZATION_HEADER, authorization)
                .get(CUSTOMER_PROFILE.getPath())
                .then().statusCode(HttpStatus.SC_OK);
    }
}
