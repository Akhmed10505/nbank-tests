package requests.steps;

import generators.RandomData;
import generators.RandomModelGenerator;
import models.CreateUserRequest;
import models.CreateUserResponse;
import models.UserRole;
import models.comparison.ModelAssertions;
import requests.skelethon.ApiRequester;
import requests.skelethon.Endpoint;
import specs.RequestSpecs;
import specs.ResponseSpecs;
import testdata.TestUser;

public final class AdminSteps {

    private AdminSteps() {
    }

    public static TestUser createUser() {
        String username = RandomData.getUsername();
        String password = RandomData.getPassword();

        CreateUserRequest request = RandomModelGenerator.generate(
                CreateUserRequest.class,
                generated -> {
                    generated.setUsername(username);
                    generated.setPassword(password);
                    generated.setRole(UserRole.USER.name());
                }
        );

        CreateUserResponse response = (CreateUserResponse) new ApiRequester(
                RequestSpecs.adminSpec(),
                ResponseSpecs.entityWasCreated()
        ).postAndExtract(Endpoint.CREATE_USER, request);

        ModelAssertions.assertThatModels(request, response).match();

        return new TestUser(response.getId(), username, password);
    }
}
