package ui.pages;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class EditProfilePage extends BasePage<EditProfilePage> {

    private final SelenideElement nameInput = $("[placeholder='Enter new name']");
    private final SelenideElement saveButton = $$("button").findBy(Condition.text("Save Changes"));
    private final SelenideElement homeButton = $$("a, button").findBy(Condition.text("Home"));

    @Override
    public String url() {
        return "/edit-profile";
    }

    public EditProfilePage waitForCurrentName(String expectedName) {
        nameInput.shouldHave(Condition.exactValue(expectedName));
        return this;
    }

    public EditProfilePage saveName(String name) {
        nameInput.setValue(name);
        saveButton.click();
        return this;
    }

    public UserDashboard goHome() {
        homeButton.click();
        return getPage(UserDashboard.class);
    }
}
