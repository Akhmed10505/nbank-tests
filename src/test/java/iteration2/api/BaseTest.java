package iteration2.api;

import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeEach;
import api.requests.steps.AccountSteps;
import api.requests.steps.AdminSteps;
import api.specs.RequestSpecs;
import api.testdata.TestUser;

public abstract class BaseTest {
    protected TestUser testUser;
    protected RequestSpecification userSpec;
    protected AccountSteps accountSteps;

    @BeforeEach
    void createTestUser() {
        testUser = AdminSteps.createUser();

        userSpec = RequestSpecs.authAsUser(
                testUser.username(),
                testUser.password()
        );

        accountSteps = new AccountSteps();
    }
}
