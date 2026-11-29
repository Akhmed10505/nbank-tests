package specs;

import configs.Config;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import models.LoginUserRequest;
import requests.skelethon.ApiRequester;
import requests.skelethon.Endpoint;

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
                        Config.getProperty("server")
                                + Config.getProperty("apiVersion")
                );
    }

    public static RequestSpecification unauthSpec() {
        return defaultRequestBuilder().build();
    }

    public static RequestSpecification adminSpec() {
        String credentials = Config.getProperty("admin.username")
                + ":"
                + Config.getProperty("admin.password");

        String authorization = "Basic " + Base64.getEncoder().encodeToString(
                credentials.getBytes(StandardCharsets.UTF_8)
        );

        return defaultRequestBuilder()
                .addHeader("Authorization", authorization)
                .build();
    }

    public static RequestSpecification authAsUser(
            String username,
            String password
    ) {
        String authorization = AUTH_HEADERS.computeIfAbsent(
                username,
                ignored -> loginAndGetAuthorization(username, password)
        );

        return defaultRequestBuilder()
                .addHeader("Authorization", authorization)
                .build();
    }

    private static String loginAndGetAuthorization(
            String username,
            String password
    ) {
        LoginUserRequest request = LoginUserRequest.builder()
                .username(username)
                .password(password)
                .build();

        return new ApiRequester(
                unauthSpec(),
                ResponseSpecs.returnsOk())
                .post(Endpoint.LOGIN, request)
                .extract()
                .header("Authorization");
    }
}
