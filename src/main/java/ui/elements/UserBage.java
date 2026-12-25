package ui.elements;

import com.codeborne.selenide.SelenideElement;
import lombok.Getter;

@Getter
public class UserBage extends BaseElement {
    private final String username;
    private final String role;

    public UserBage(SelenideElement element) {
        super(element);

        String[] parts = element.getText().split("\\R", 2);
        username = parts[0].trim();
        role = parts[1].trim();
    }
}
