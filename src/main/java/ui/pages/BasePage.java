package ui.pages;

import com.codeborne.selenide.Selenide;
import org.openqa.selenium.Alert;

import static com.codeborne.selenide.Selenide.switchTo;
import static org.assertj.core.api.Assertions.assertThat;

public abstract class BasePage<T extends BasePage<T>> {
    public abstract String url();

    public T open() {
        return Selenide.open(url(), (Class<T>) this.getClass());
    }

    public <P extends BasePage<P>> P getPage(Class<P> pageClass) {
        return Selenide.page(pageClass);
    }

    public T checkAlertMessageAndAccept(String expectedMessage) {
        assertThat(readAlertAndAccept()).contains(expectedMessage);
        return (T) this;
    }

    public String readAlertAndAccept() {
        Alert alert = switchTo().alert();
        String message = alert.getText();
        alert.accept();
        return message;
    }
}
