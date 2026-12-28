package common.storage;

import api.requests.steps.UserSteps;
import api.testdata.TestUser;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SessionStorage {
    private static final ThreadLocal<Map<TestUser, UserSteps>> USER_STEPS = ThreadLocal.withInitial(LinkedHashMap::new);

    private SessionStorage() {
    }

    public static void addUsers(List<TestUser> users) {
        Map<TestUser, UserSteps> userStepsMap = USER_STEPS.get();

        for (TestUser user : users) {
            userStepsMap.put(user, new UserSteps(user.username(), user.password()));
        }
    }

    public static TestUser getUser(int number) {
        return new ArrayList<>(USER_STEPS.get().keySet()).get(number - 1);
    }

    public static TestUser getUser() {
        return getUser(1);
    }

    public static UserSteps getSteps(int number) {
        return new ArrayList<>(USER_STEPS.get().values()).get(number - 1);
    }

    public static UserSteps getSteps() {
        return getSteps(1);
    }

    public static void clear() {
        USER_STEPS.remove();
    }
}
