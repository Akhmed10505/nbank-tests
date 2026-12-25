package api.requests.steps;

import api.models.CreateAccountResponse;
import api.requests.skelethon.ApiRequester;
import api.requests.skelethon.Endpoint;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;

import java.util.List;

public class UserSteps {
    private final String username;
    private final String password;

    public UserSteps(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public List<CreateAccountResponse> getAllAccounts() {
        CreateAccountResponse[] accounts = new ApiRequester(
                RequestSpecs.authAsUser(username, password), ResponseSpecs.returnsOk())
                .get(Endpoint.CUSTOMER_ACCOUNTS)
                .extract()
                .as(CreateAccountResponse[].class);

        return List.of(accounts);
    }
}
