package api.requests.steps;

import api.generators.RandomData;
import api.generators.RandomModelGenerator;
import api.models.CreateUserRequest;
import api.models.CreateUserResponse;
import api.models.UserRole;
import api.models.comparison.ModelAssertions;
import api.requests.skelethon.ApiRequester;
import api.requests.skelethon.Endpoint;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;
import api.testdata.TestUser;

import java.util.List;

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
    public static List<CreateUserResponse> getAllUsers() {
        CreateUserResponse[] users = new ApiRequester(RequestSpecs.adminSpec(), ResponseSpecs.returnsOk())
                .get(Endpoint.CREATE_USER)
                .extract()
                .as(CreateUserResponse[].class);

        return List.of(users);
    }
}
