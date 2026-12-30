package iteration1.api;


import api.dao.UserDao;
import api.dao.comparison.DaoAndModelAssertions;
import api.generators.RandomModelGenerator;
import api.models.CreateUserRequest;
import api.models.CreateUserResponse;
import api.models.comparison.ModelAssertions;

import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.ValidatedCrudRequester;
import api.requests.steps.AdminSteps;
import api.requests.steps.DataBaseSteps;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;

import org.junit.jupiter.api.Test;




public class CreateUserTest extends BaseTest {

    @Test
    public void adminCanCreateUserTest() {
        CreateUserRequest request = RandomModelGenerator.generate(CreateUserRequest.class);

        CreateUserResponse createdUser = new ValidatedCrudRequester<CreateUserResponse>(
                        RequestSpecs.adminSpec(), Endpoint.CREATE_USER,
                        ResponseSpecs.entityWasCreated())
                        .post(request);

        ModelAssertions.assertThatModels(request, createdUser).match();

        softly.assertThat(AdminSteps.getAllUsers())
                .anyMatch(user -> user.getId() == createdUser.getId()
                        && request.getUsername().equals(user.getUsername()));

        UserDao userDao = DataBaseSteps.getUserByUsername(request.getUsername());
        DaoAndModelAssertions.assertThat(createdUser, userDao).match();
    }
}
