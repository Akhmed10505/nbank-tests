package iteration1.ui;

import api.configs.Config;
import api.models.CreateUserRequest;
import api.testdata.TestUser;
import com.codeborne.selenide.Configuration;
import common.extensions.AdminSessionExtension;
import common.extensions.BrowserMatchExtension;
import common.extensions.TimingExtension;
import common.extensions.UserSessionExtension;
import common.storage.SessionStorage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.ExtendWith;
import ui.pages.BasePage;

import java.util.Map;

import static com.codeborne.selenide.Selenide.closeWebDriver;


@ExtendWith(AdminSessionExtension.class)
@ExtendWith(UserSessionExtension.class)
@ExtendWith(BrowserMatchExtension.class)
@ExtendWith(TimingExtension.class)
public abstract class BaseUiTest {

    @BeforeAll
    public static void setupSelenoid() {
        Configuration.remote = Config.getProperty("uiRemote");
        Configuration.baseUrl = Config.getProperty("uiBaseUrl");
        Configuration.browser = Config.getProperty("browser");
        Configuration.browserSize = Config.getProperty("browserSize");
        Configuration.headless=true;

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
        BasePage.authAsUser(username, password);
    }

    @AfterEach
    void closeBrowser() {
        try {
            closeWebDriver();
        } finally {
            SessionStorage.clear();
        }
    }
}
