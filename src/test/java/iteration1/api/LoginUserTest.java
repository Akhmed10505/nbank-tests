package iteration1.api;

import api.dao.UserDao;
import api.models.CreateUserRequest;
import api.models.LoginUserRequest;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.CrudRequester;
import api.requests.steps.DataBaseSteps;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;
import io.restassured.specification.SpecificationQuerier;
import org.junit.jupiter.api.Test;


import static api.configs.FrameworkConstants.AUTHORIZATION_HEADER;
import static org.assertj.core.api.Assertions.assertThat;

public class LoginUserTest extends BaseTest {

    @Test
    public void adminCanGenerateAuthTokenTest() {
        CreateUserRequest admin = CreateUserRequest.getAdmin();
        LoginUserRequest request = LoginUserRequest.builder()
                .username(admin.getUsername())
                .password(admin.getPassword())
                .build();

        String expectedAuthorization = SpecificationQuerier.query(RequestSpecs.adminSpec())
                .getHeaders()
                .getValue(AUTHORIZATION_HEADER);

        new CrudRequester(RequestSpecs.unauthSpec(), Endpoint.LOGIN, ResponseSpecs.returnsOk())
                .post(request)
                .header(AUTHORIZATION_HEADER, expectedAuthorization);
        UserDao adminDao = DataBaseSteps.getUserByUsername(admin.getUsername());
        assertThat(adminDao).isNotNull();
        assertThat(adminDao.getRole()).isEqualTo("ADMIN");
    }
}
