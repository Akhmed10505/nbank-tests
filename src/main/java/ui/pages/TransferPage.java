package ui.pages;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class TransferPage extends BasePage<TransferPage> {

    private final SelenideElement senderSelect = $("select");
    private final SelenideElement recipientNameInput =
            $("[placeholder='Enter recipient name']");
    private final SelenideElement recipientAccountInput =
            $("[placeholder='Enter recipient account number']");
    private final SelenideElement amountInput = $("[placeholder='Enter amount']");
    private final SelenideElement confirmation = $("input[type='checkbox']");
    private final SelenideElement sendButton =
            $$("button").findBy(Condition.text("Send Transfer"));

    @Override
    public String url() {
        return "/transfer";
    }

    public TransferPage transfer(String senderAccountNumber, String recipientName, String recipientAccountNumber, String amount, boolean confirmed) {
        senderSelect.selectOptionContainingText(senderAccountNumber);
        recipientNameInput.setValue(recipientName);
        recipientAccountInput.setValue(recipientAccountNumber);
        amountInput.setValue(amount);
        confirmation.setSelected(confirmed);
        sendButton.click();
        return this;
    }
}
