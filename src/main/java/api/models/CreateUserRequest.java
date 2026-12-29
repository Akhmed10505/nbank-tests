package api.models;
import api.configs.Config;
import api.generators.GeneratingRule;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import static api.configs.FrameworkConstants.ADMIN_PASSWORD_PROPERTY;
import static api.configs.FrameworkConstants.ADMIN_USERNAME_PROPERTY;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateUserRequest extends BaseModel {
    @GeneratingRule(regex = "^[A-Za-z0-9]{3,15}$")
    private String username;

    @GeneratingRule(regex = "^[A-Z]{3}[a-z]{4}[0-9]{3}[$%&]{2}$")
    private String password;

    @GeneratingRule(regex = "^USER$")
    private String role;

    public static CreateUserRequest getAdmin() {
        return CreateUserRequest.builder()
                .username(Config.getProperty(ADMIN_USERNAME_PROPERTY))
                .password(Config.getProperty(ADMIN_PASSWORD_PROPERTY))
                .build();
    }
}
