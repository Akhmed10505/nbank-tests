package ui.pages;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import lombok.Getter;

import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class UserDashboard extends BasePage<UserDashboard> {
    @Getter
    private final SelenideElement welcomeText = $(".welcome-text");

    private final SelenideElement createAccountButton = $(byText("➕ Create New Account"));
    private final SelenideElement depositButton = $$("button").findBy(Condition.text("Deposit Money"));
    private final SelenideElement transferButton = $$("button").findBy(Condition.text("Make a Transfer"));

    @Override
    public String url() {
        return "/dashboard";
    }

    public UserDashboard createNewAccount() {
        createAccountButton.click();
        return this;
    }

    public DepositPage openDeposit() {
        depositButton.click();
        return getPage(DepositPage.class);
    }

    public TransferPage openTransfer() {
        transferButton.click();
        return getPage(TransferPage.class);
    }

    public EditProfilePage openProfile(String username) {
        $(".profile-header").shouldHave(Condition.text("@" + username)).click();
        return getPage(EditProfilePage.class);
    }
}
