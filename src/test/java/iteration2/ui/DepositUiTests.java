package iteration2.ui;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Configuration;
import io.restassured.specification.RequestSpecification;
import api.models.CreateAccountResponse;
import api.models.LoginUserRequest;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Alert;
import api.requests.skelethon.ApiRequester;
import api.requests.skelethon.Endpoint;
import api.requests.steps.AccountSteps;
import api.requests.steps.AdminSteps;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;
import api.testdata.TestUser;

import java.util.Map;

import static com.codeborne.selenide.Selenide.*;
import static org.assertj.core.api.Assertions.assertThat;

public class DepositUiTests {
    @BeforeAll
    public static void setupSelenoid() {
        Configuration.remote = "http://localhost:4444/wd/hub";
        Configuration.baseUrl = "http://192.168.1.226:3000";
        Configuration.browser = "chrome";
        Configuration.browserSize = "1920x1080";

        Configuration.browserCapabilities.setCapability(
                "selenoid:options",
                Map.of("enableVNC", true, "enableLog", true));
    }

    @Test
    public void userCanDeposit100ThroughUi() {

        // ШАГИ ПО НАСТРОЙКЕ ОКРУЖЕНИЯ

        TestUser user = AdminSteps.createUser();

        RequestSpecification userSpec = RequestSpecs.authAsUser(user.username(), user.password());

        AccountSteps accountSteps = new AccountSteps();

        // Создаём счёт пользователя

        CreateAccountResponse account = (CreateAccountResponse)
                new ApiRequester(userSpec, ResponseSpecs.entityWasCreated())
                        .postAndExtract(Endpoint.CREATE_ACCOUNT, null);

        // Получаем баланс до пополнения

        double balanceBefore = accountSteps.getBalance(userSpec, account.getId());

        // Получаем токен и авторизуемся в UI

        loginToUi(user);

        // ШАГИ ТЕСТА

        // Открываем форму пополнения

        $$("button").findBy(Condition.text("Deposit Money")).click();

        // Заполняем форму пополнения

        $("select").selectOptionContainingText(account.getAccountNumber());
        $("[placeholder='Enter amount']").setValue("100");

        // Отправляем пополнение

        $$("button").findBy(Condition.text("Deposit")).click();

        // Проверяем результат на UI

        Alert alert = switchTo().alert();

        String alertText = alert.getText();

        assertThat(alertText).isEqualTo("✅ Successfully deposited $100 to account "
                        + account.getAccountNumber() + "!");
        alert.accept();

        // Проверяем изменение баланса через API

        assertThat(accountSteps.getBalance(userSpec, account.getId()))
                .isEqualTo(balanceBefore + 100);
    }

    @Test
    public void userCannotDepositMoreThan5000ThroughUi() {

        // ШАГИ ПО НАСТРОЙКЕ ОКРУЖЕНИЯ

        TestUser user = AdminSteps.createUser();

        RequestSpecification userSpec = RequestSpecs.authAsUser(user.username(), user.password());

        AccountSteps accountSteps = new AccountSteps();

        // Создаём счёт пользователя

        CreateAccountResponse account = (CreateAccountResponse)
                new ApiRequester(userSpec, ResponseSpecs.entityWasCreated())
                        .postAndExtract(Endpoint.CREATE_ACCOUNT, null);

        // Получаем баланс до пополнения

        double balanceBefore = accountSteps.getBalance(userSpec, account.getId());

        // Авторизуемся в UI

        loginToUi(user);

        // ШАГИ ТЕСТА

        // Открываем форму пополнения

        $$("button").findBy(Condition.text("Deposit Money")).click();

        // Заполняем форму пополнения

        $("select").selectOptionContainingText(account.getAccountNumber());
        $("[placeholder='Enter amount']").setValue("5000.01");

        // Отправляем пополнение

        $$("button").findBy(Condition.text("Deposit")).click();

        // Проверяем сообщение об ошибке

        Alert alert = switchTo().alert();

        String alertText = alert.getText();

        assertThat(alertText).isEqualTo("❌ Please deposit less or equal to 5000$.");

        alert.accept();

        // Проверяем, что баланс не изменился

        assertThat(accountSteps.getBalance(userSpec, account.getId()))
                .isEqualTo(balanceBefore);
    }

    // Авторизация пользователя в UI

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

        executeJavaScript(
                "localStorage.setItem('authToken', arguments[0]);",
                authorization);

        open("/dashboard");
    }
}
