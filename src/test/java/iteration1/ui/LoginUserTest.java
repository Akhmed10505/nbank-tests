package iteration1.ui;

import api.dao.UserDao;
import api.models.CreateUserRequest;
import api.requests.skelethon.requesters.CrudRequester;
import api.requests.steps.DataBaseSteps;
import api.specs.ResponseSpecs;
import com.codeborne.selenide.Condition;
import common.annotations.Browsers;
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
import static org.assertj.core.api.Assertions.assertThat;

public class LoginUserTest extends BaseUiTest {

    @Test
    @Browsers({"chrome"})
    public void adminCanLoginWithCorrectDataTest() {
        CreateUserRequest admin = CreateUserRequest.getAdmin();

        new LoginPage().open().login(admin.getUsername(), admin.getPassword())
                .getPage(AdminPanel.class).getAdminPanelText().shouldBe(Condition.visible);

        String authorization = executeJavaScript("return localStorage.getItem('authToken');");
        new CrudRequester(RequestSpecs.unauthSpec().header(AUTHORIZATION_HEADER, authorization),
                CREATE_USER, ResponseSpecs.returnsOk())
                .get();

        UserDao adminDao = DataBaseSteps.getUserByUsername(admin.getUsername());
        assertThat(adminDao).isNotNull();
        assertThat(adminDao.getRole()).isEqualTo("ADMIN");
    }

    @Test
    public void userCanLoginWithCorrectDataTest() {
        TestUser user = AdminSteps.createUser();

        new LoginPage().open().login(user.username(), user.password())
                .getPage(UserDashboard.class).getWelcomeText()
                .shouldBe(Condition.visible).shouldHave(Condition.text("Welcome, noname!"));

        String authorization = executeJavaScript("return localStorage.getItem('authToken');");
        new CrudRequester(RequestSpecs.unauthSpec().header(AUTHORIZATION_HEADER, authorization),
                CUSTOMER_PROFILE, ResponseSpecs.returnsOk())
                .get();

        UserDao userDao = DataBaseSteps.getUserByUsername(user.username());
        assertThat(userDao).isNotNull();
        assertThat(userDao.getId()).isEqualTo(user.id());
        assertThat(userDao.getRole()).isEqualTo("USER");
    }
}
