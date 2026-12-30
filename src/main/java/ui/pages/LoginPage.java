package ui.pages;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class LoginPage extends BasePage<LoginPage> {
    private final SelenideElement usernameInput = $("[placeholder='Username']");
    private final SelenideElement passwordInput = $("[placeholder='Password']");
    private final SelenideElement loginButton = $$("button").findBy(exactText("Login"));

    @Override
    public String url() {
        return "/login";
    }

    public LoginPage login(String username, String password) {
        usernameInput.setValue(username);
        passwordInput.setValue(password);
        loginButton.click();
        return this;
    }
}
