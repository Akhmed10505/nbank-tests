package ui.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import lombok.Getter;

import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$;

public class AdminPanel extends BasePage<AdminPanel>{
    @Getter
    private final SelenideElement adminPanelText = $(byText("Admin Panel"));

    private final SelenideElement usernameInput = $("[placeholder='Username']");
    private final SelenideElement passwordInput = $("[placeholder='Password']");
    private final SelenideElement addUserButton = $(byText("Add User"));

    @Override
    public String url() {
        return "/admin";
    }

    public AdminPanel createUser(String username, String password) {
        usernameInput.setValue(username);
        passwordInput.setValue(password);
        addUserButton.click();
        return this;
    }

    public ElementsCollection getAllUsers() {
        return $(byText("All Users")).parent().findAll("li");
    }
}
