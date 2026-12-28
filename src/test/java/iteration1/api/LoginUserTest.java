package iteration1.api;

import api.models.CreateUserRequest;
import api.models.LoginUserRequest;
import api.requests.skelethon.ApiRequester;
import api.requests.skelethon.Endpoint;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;
import io.restassured.specification.SpecificationQuerier;
import org.junit.jupiter.api.Test;


import static api.configs.FrameworkConstants.AUTHORIZATION_HEADER;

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

        new ApiRequester(RequestSpecs.unauthSpec(), ResponseSpecs.returnsOk())
                .post(Endpoint.LOGIN, request)
                .header(AUTHORIZATION_HEADER, expectedAuthorization);
    }
}
