package common.extensions;

import api.requests.steps.AdminSteps;
import api.testdata.TestUser;
import common.annotations.UserSession;
import common.storage.SessionStorage;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import ui.pages.BasePage;

import java.util.ArrayList;
import java.util.List;

import static common.utils.RepeatUtils.repeat;

public class UserSessionExtension implements BeforeEachCallback {
    @Override
    public void beforeEach(ExtensionContext context) {
        UserSession annotation = context.getRequiredTestMethod().getAnnotation(UserSession.class);
        if (annotation == null) {
            return;
        }

        SessionStorage.clear();

        List<TestUser> users = new ArrayList<>();
        repeat(annotation.value(), () -> users.add(AdminSteps.createUser()));

        SessionStorage.addUsers(users);

        TestUser user = SessionStorage.getUser(annotation.auth());
        BasePage.authAsUser(user.username(), user.password());
    }
}
