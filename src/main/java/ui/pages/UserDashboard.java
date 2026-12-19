package ui.pages;

import com.codeborne.selenide.SelenideElement;
import lombok.Getter;

import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$;

public class UserDashboard extends BasePage<UserDashboard> {
    @Getter
    private final SelenideElement welcomeText = $(".welcome-text");

    private final SelenideElement createAccountButton =
            $(byText("➕ Create New Account"));

    @Override
    public String url() {
        return "/dashboard";
    }

    public UserDashboard createNewAccount() {
        createAccountButton.click();
        return this;
    }
}
