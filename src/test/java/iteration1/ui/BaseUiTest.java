package iteration1.ui;

import api.models.CreateUserRequest;
import api.specs.RequestSpecs;
import api.testdata.TestUser;
import com.codeborne.selenide.Configuration;
import org.junit.jupiter.api.BeforeAll;

import java.util.Map;

import static com.codeborne.selenide.Selenide.executeJavaScript;
import static com.codeborne.selenide.Selenide.open;

public abstract class BaseUiTest {

    @BeforeAll
    public static void setupSelenoid() {
        Configuration.remote = "http://localhost:4444/wd/hub";
        Configuration.baseUrl = "http://192.168.1.226:3000";
        Configuration.browser = "chrome";
        Configuration.browserSize = "1920x1080";

        Configuration.browserCapabilities.setCapability("selenoid:options",
                Map.of("enableVNC", true, "enableLog", true));
    }

    protected void authAsUser(TestUser user) {
        authAsUser(user.username(), user.password());
    }

    protected void authAsUser(CreateUserRequest user) {
        authAsUser(user.getUsername(), user.getPassword());
    }

    protected void authAsUser(String username, String password) {
        String authorization = RequestSpecs.getUserAuthHeader(username, password);

        open("/");
        executeJavaScript("localStorage.setItem('authToken', arguments[0]);", authorization);
    }
}
