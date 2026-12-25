package api.specs;

import api.configs.Config;
import api.configs.FrameworkConstants;
import api.generators.RandomModelGenerator;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import api.models.LoginUserRequest;
import api.requests.skelethon.ApiRequester;
import api.requests.skelethon.Endpoint;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public final class RequestSpecs {
    private static final ConcurrentHashMap<String, String> AUTH_HEADERS =
            new ConcurrentHashMap<>();

    private RequestSpecs() {
    }

    private static RequestSpecBuilder defaultRequestBuilder() {
        return new RequestSpecBuilder()
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilters(List.of(
                        new RequestLoggingFilter(),
                        new ResponseLoggingFilter()
                ))
                .setBaseUri(
                        Config.getProperty(FrameworkConstants.SERVER_PROPERTY)
                                + Config.getProperty(FrameworkConstants.API_VERSION_PROPERTY));
    }

    public static RequestSpecification unauthSpec() {
        return defaultRequestBuilder().build();
    }

    public static RequestSpecification adminSpec() {
        String credentials =
                Config.getProperty(FrameworkConstants.ADMIN_USERNAME_PROPERTY)
                        + FrameworkConstants.CREDENTIALS_SEPARATOR
                        + Config.getProperty(FrameworkConstants.ADMIN_PASSWORD_PROPERTY);

        String authorization = FrameworkConstants.BASIC_AUTH_PREFIX
                + Base64.getEncoder().encodeToString(
                credentials.getBytes(StandardCharsets.UTF_8)
        );

        return defaultRequestBuilder()
                .addHeader(FrameworkConstants.AUTHORIZATION_HEADER, authorization)
                .build();
    }

    public static RequestSpecification authAsUser(String username, String password) {
        String authorization = getUserAuthHeader(username, password);

        return defaultRequestBuilder()
                .addHeader(FrameworkConstants.AUTHORIZATION_HEADER, authorization)
                .build();
    }

    public static String getUserAuthHeader(String username, String password) {
        return AUTH_HEADERS.computeIfAbsent(
                username,
                ignored -> loginAndGetAuthorization(username, password));
    }

    private static String loginAndGetAuthorization(String username, String password) {
        LoginUserRequest request = RandomModelGenerator.generate(
                LoginUserRequest.class,
                generated -> {
                    generated.setUsername(username);
                    generated.setPassword(password);
                }
        );

        return new ApiRequester(
                unauthSpec(),
                ResponseSpecs.returnsOk())
                .post(Endpoint.LOGIN, request)
                .extract()
                .header(FrameworkConstants.AUTHORIZATION_HEADER);
    }
}
