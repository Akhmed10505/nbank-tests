package ui.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import lombok.Getter;
import org.openqa.selenium.support.ui.Quotes;
import ui.elements.UserBage;

import java.util.List;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selectors.byXpath;
import static com.codeborne.selenide.Selenide.$;

public class AdminPanel extends BasePage<AdminPanel> {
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

    public AdminPanel waitForUser(String username, String role) {
        String rowXPath = ".//li[normalize-space(text()[1]) = %s][./span[normalize-space(.) = %s]]"
                .formatted(Quotes.escape(username), Quotes.escape(role));
        $(byText("All Users")).parent().$(byXpath(rowXPath)).shouldBe(visible);
        return this;
    }

    public List<UserBage> getAllUsers() {
        return generatePageElements(userRows(), UserBage::new);
    }

    private ElementsCollection userRows() {
        return $(byText("All Users")).parent().findAll("li");
    }
}