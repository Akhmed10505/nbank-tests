package iteration1.api;


import api.generators.RandomModelGenerator;
import api.models.CreateUserRequest;
import api.models.CreateUserResponse;
import api.models.comparison.ModelAssertions;
import api.requests.skelethon.ApiRequester;
import api.requests.skelethon.Endpoint;
import api.requests.steps.AdminSteps;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;

import org.junit.jupiter.api.Test;


import static org.assertj.core.api.Assertions.assertThat;

public class CreateUserTest {

    @Test
    public void adminCanCreateUserTest() {
        CreateUserRequest request = RandomModelGenerator.generate(CreateUserRequest.class);

        CreateUserResponse createdUser = (CreateUserResponse) new ApiRequester(
                RequestSpecs.adminSpec(),
                ResponseSpecs.entityWasCreated())
                .postAndExtract(Endpoint.CREATE_USER, request);

        ModelAssertions.assertThatModels(request, createdUser).match();

        assertThat(AdminSteps.getAllUsers())
                .anyMatch(user -> user.getId() == createdUser.getId()
                        && request.getUsername().equals(user.getUsername()));
    }
}
