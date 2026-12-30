package ui.pages;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class DepositPage extends BasePage<DepositPage> {
    private final SelenideElement accountSelect = $("select");
    private final SelenideElement amountInput = $("[placeholder='Enter amount']");
    private final SelenideElement depositButton =
            $$("button").findBy(Condition.text("Deposit"));

    @Override
    public String url() {
        return "/deposit";
    }

    public DepositPage deposit(String accountNumber, String amount) {
        accountSelect.selectOptionContainingText(accountNumber);
        amountInput.setValue(amount);
        depositButton.click();
        return this;
    }
}
