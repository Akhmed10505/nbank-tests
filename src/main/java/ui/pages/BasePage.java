package ui.pages;

import api.models.CreateUserRequest;
import api.specs.RequestSpecs;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import org.openqa.selenium.Alert;
import ui.elements.BaseElement;

import java.util.List;
import java.util.function.Function;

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

    public static void authAsUser(String username, String password) {
        String authorization = RequestSpecs.getUserAuthHeader(username, password);
        Selenide.open("/");
        Selenide.executeJavaScript("localStorage.setItem('authToken', arguments[0]);", authorization);
    }

    public static void authAsUser(CreateUserRequest user) {
        authAsUser(user.getUsername(), user.getPassword());
    }

    protected <E extends BaseElement> List<E> generatePageElements(
            ElementsCollection elements, Function<SelenideElement, E> constructor) {
        return elements.stream().map(constructor).toList();
    }
}
