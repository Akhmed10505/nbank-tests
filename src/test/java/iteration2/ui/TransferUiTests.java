package iteration2.ui;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Configuration;
import io.restassured.specification.RequestSpecification;
import api.models.AccountResponse;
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
import api.testdata.TestData;
import api.testdata.TestUser;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Map;

import static com.codeborne.selenide.Selenide.*;
import static org.assertj.core.api.Assertions.assertThat;

public class TransferUiTests {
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
    public void userCanTransfer100ThroughUi() {

        // ШАГИ ПО НАСТРОЙКЕ ОКРУЖЕНИЯ

        TestUser user = AdminSteps.createUser();

        RequestSpecification userSpec =
                RequestSpecs.authAsUser(user.username(), user.password());

        AccountSteps accountSteps = new AccountSteps();

        // Создаём и пополняем счёт отправителя

        long senderId = accountSteps.createFundedAccount(userSpec, TestData.TRANSFER_INITIAL_BALANCE);

        // Создаём счёт получателя

        CreateAccountResponse receiver = (CreateAccountResponse)
                new ApiRequester(userSpec, ResponseSpecs.entityWasCreated())
                        .postAndExtract(Endpoint.CREATE_ACCOUNT, null);

        // Получаем балансы до перевода

        AccountResponse sender = getAccountById(userSpec, senderId);

        double senderBalanceBefore = sender.getBalance();

        double receiverBalanceBefore =
                accountSteps.getBalance(userSpec, receiver.getId());

        // Получаем токен и авторизуемся в UI

        loginToUi(user);

        // ШАГИ ТЕСТА

        // Открываем форму перевода

        $$("button").findBy(Condition.text("Make a Transfer")).click();

        // Заполняем форму перевода

        $("select").selectOptionContainingText(sender.getAccountNumber());
        $("[placeholder='Enter recipient name']").setValue(user.username());
        $("[placeholder='Enter recipient account number']").setValue(receiver.getAccountNumber());
        $("[placeholder='Enter amount']").setValue("100");
        $("input[type='checkbox']").setSelected(true);

        // Отправляем перевод

        $$("button").findBy(Condition.text("Send Transfer")).click();

        // Проверяем результат на UI

        Alert alert = switchTo().alert();

        String alertText = alert.getText();

        assertThat(alertText)
                .isEqualTo("✅ Successfully transferred $100 to account "
                        + receiver.getAccountNumber() + "!");

        alert.accept();

        // Проверяем изменение балансов через API

        assertThat(accountSteps.getBalance(userSpec, senderId))
                .isEqualTo(senderBalanceBefore - 100);

        assertThat(accountSteps.getBalance(userSpec, receiver.getId()))
                .isEqualTo(receiverBalanceBefore + 100);
    }

    @Test
    public void userCannotTransferMoreThan10000ThroughUi() {

        // ШАГИ ПО НАСТРОЙКЕ ОКРУЖЕНИЯ

        TestUser user = AdminSteps.createUser();

        RequestSpecification userSpec = RequestSpecs.authAsUser(user.username(), user.password());

        AccountSteps accountSteps = new AccountSteps();

        // Создаём и пополняем счёт отправителя

        long senderId = accountSteps.createFundedAccount(userSpec, TestData.TRANSFER_INITIAL_BALANCE);

        // Создаём счёт получателя

        CreateAccountResponse receiver = (CreateAccountResponse)
                new ApiRequester(userSpec, ResponseSpecs.entityWasCreated())
                        .postAndExtract(Endpoint.CREATE_ACCOUNT, null);

        // Получаем балансы до перевода

        AccountResponse sender = getAccountById(userSpec, senderId);

        double senderBalanceBefore = sender.getBalance();

        double receiverBalanceBefore =
                accountSteps.getBalance(userSpec, receiver.getId());

        // Авторизуемся в UI

        loginToUi(user);

        // Открываем форму перевода

        $$("button").findBy(Condition.text("Make a Transfer")).click();

        // Заполняем форму перевода

        $("select").selectOptionContainingText(sender.getAccountNumber());

        $("[placeholder='Enter recipient name']")
                .setValue(user.username());

        $("[placeholder='Enter recipient account number']")
                .setValue(receiver.getAccountNumber());

        $("[placeholder='Enter amount']")
                .setValue("10000.01");

        $("input[type='checkbox']").setSelected(true);

        // Отправляем перевод

        $$("button").findBy(Condition.text("Send Transfer")).click();

        // Проверяем сообщение об ошибке

        Alert alert = switchTo().alert();

        String alertText = alert.getText();

        assertThat(alertText)
                .isEqualTo("❌ Error: Transfer amount cannot exceed 10000");

        alert.accept();

        // Проверяем, что балансы не изменились

        assertThat(accountSteps.getBalance(userSpec, senderId))
                .isEqualTo(senderBalanceBefore);

        assertThat(accountSteps.getBalance(userSpec, receiver.getId()))
                .isEqualTo(receiverBalanceBefore);
    }

    @Test
    public void userCannotTransferWithoutConfirmationThroughUi() {

        // ШАГИ ПО НАСТРОЙКЕ ОКРУЖЕНИЯ

        TestUser user = AdminSteps.createUser();

        RequestSpecification userSpec =
                RequestSpecs.authAsUser(user.username(), user.password());

        AccountSteps accountSteps = new AccountSteps();

        // Создаём и пополняем счёт отправителя

        long senderId = accountSteps.createFundedAccount(
                userSpec,
                BigDecimal.valueOf(500)
        );

        // Создаём счёт получателя

        CreateAccountResponse receiver = (CreateAccountResponse)
                new ApiRequester(userSpec, ResponseSpecs.entityWasCreated())
                        .postAndExtract(Endpoint.CREATE_ACCOUNT, null);

        // Получаем балансы до перевода

        AccountResponse sender = getAccountById(userSpec, senderId);

        double senderBalanceBefore = sender.getBalance();

        double receiverBalanceBefore =
                accountSteps.getBalance(userSpec, receiver.getId());

        // Авторизуемся в UI

        loginToUi(user);

        // Открываем форму перевода

        $$("button").findBy(Condition.text("Make a Transfer")).click();

        // Заполняем форму перевода

        $("select").selectOptionContainingText(sender.getAccountNumber());

        $("[placeholder='Enter recipient name']")
                .setValue(user.username());

        $("[placeholder='Enter recipient account number']")
                .setValue(receiver.getAccountNumber());

        $("[placeholder='Enter amount']")
                .setValue("100");

        // Не подтверждаем перевод

        $("input[type='checkbox']").setSelected(false);

        // Отправляем форму

        $$("button").findBy(Condition.text("Send Transfer")).click();

        // Проверяем сообщение об ошибке

        Alert alert = switchTo().alert();

        String alertText = alert.getText();

        assertThat(alertText)
                .isEqualTo("❌ Please fill all fields and confirm.");

        alert.accept();

        // Проверяем, что балансы не изменились

        assertThat(accountSteps.getBalance(userSpec, senderId))
                .isEqualTo(senderBalanceBefore);

        assertThat(accountSteps.getBalance(userSpec, receiver.getId()))
                .isEqualTo(receiverBalanceBefore);
    }

    // Получаем счёт пользователя по ID через API

    private AccountResponse getAccountById(RequestSpecification userSpec, long accountId) {
        AccountResponse[] accounts = new ApiRequester(userSpec,
                ResponseSpecs.returnsOk())
                .get(Endpoint.CUSTOMER_ACCOUNTS)
                .extract()
                .as(AccountResponse[].class);

        return Arrays.stream(accounts)
                .filter(account -> account.getId() == accountId)
                .findFirst()
                .orElseThrow(() ->
                        new AssertionError("Счёт с id " + accountId + " не найден"));
    }

    // Авторизация пользователя в UI

    private void loginToUi(TestUser user) {

        String authorization = new ApiRequester(
                RequestSpecs.unauthSpec(),
                ResponseSpecs.returnsOk())
                .post(Endpoint.LOGIN, LoginUserRequest.builder()
                                .username(user.username())
                                .password(user.password())
                                .build()
                )
                .extract()
                .header("Authorization");

        open("/");

        executeJavaScript("localStorage.setItem('authToken', arguments[0]);", authorization);

        open("/dashboard");
    }
}
