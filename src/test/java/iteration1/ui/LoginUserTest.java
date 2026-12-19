package iteration1.ui;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.Selenide;
import models.CreateUserRequest;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import requests.steps.AdminSteps;
import specs.RequestSpecs;
import testdata.TestUser;

import java.util.Map;

import static com.codeborne.selenide.Selenide.$;
import static io.restassured.RestAssured.given;

public class LoginUserTest {

    @BeforeAll
    public static void setupSelenoid() {
        Configuration.remote = "http://localhost:4444/wd/hub";
        Configuration.baseUrl = "http://192.168.1.226:3000";
        Configuration.browser = "chrome";
        Configuration.browserSize = "1920x1080";

        Configuration.browserCapabilities.setCapability("selenoid:options",
                Map.of("enableVNC", true, "enableLog", true)
        );

    }

    @Test
    public void adminCanLoginWithCorrectDataTest() {
        CreateUserRequest admin = CreateUserRequest.builder().username("admin").password("admin").build();

        Selenide.open("/login");

        $(Selectors.byAttribute("placeholder", "Username")).sendKeys(admin.getUsername());
        $(Selectors.byAttribute("placeholder", "Password")).sendKeys(admin.getPassword());
        $("button").click();

        $(Selectors.byText("Admin Panel")).shouldBe(Condition.visible);

        $(Selectors.byText("Admin Panel")).shouldBe(Condition.visible);

        String authorization = Selenide.executeJavaScript(
                "return localStorage.getItem('authToken');"
        );

        given()
                .spec(RequestSpecs.unauthSpec())
                .header("Authorization", authorization)
                .get("/admin/users")
                .then()
                .statusCode(200);
    }

    @Test
    public void userCanLoginWithCorrectDataTest() {
        TestUser user = AdminSteps.createUser();

        Selenide.open("/login");

        $(Selectors.byAttribute("placeholder", "Username")).sendKeys(user.username());
        $(Selectors.byAttribute("placeholder", "Password")).sendKeys(user.password());
        $("button").click();

        $(Selectors.byClassName("welcome-text")).shouldBe(Condition.visible).shouldHave(Condition.text("Welcome, noname!"));

        $(Selectors.byClassName("welcome-text"))
                .shouldBe(Condition.visible)
                .shouldHave(Condition.text("Welcome, noname!"));

        String authorization = Selenide.executeJavaScript(
                "return localStorage.getItem('authToken');"
        );

        given()
                .spec(RequestSpecs.unauthSpec())
                .header("Authorization", authorization)
                .get("/customer/profile")
                .then()
                .statusCode(200);
    }
}
