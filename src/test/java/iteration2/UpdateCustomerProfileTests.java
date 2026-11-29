package iteration2;



import io.restassured.response.ValidatableResponse;
import models.UpdateCustomerProfileRequest;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import requests.skelethon.ApiRequester;
import requests.skelethon.Endpoint;
import specs.ResponseSpecs;


import java.util.stream.Stream;
import static org.hamcrest.Matchers.equalTo;

public class UpdateCustomerProfileTests extends BaseTest {

    public static Stream<Arguments> validNameCases() {
        return Stream.of(
                Arguments.of("два слова", "John Smith")
        );
    }

    public static Stream<Arguments> invalidNameCases() {
        return Stream.of(
                Arguments.of("одно слово", "John"),
                Arguments.of("три слова", "John Michael Smith"),
                Arguments.of("цифры в имени", "John123 Smith"),
                Arguments.of("несколько пробелов", "John  Smith"),
                Arguments.of("специальный символ", "John@ Smith")
        );
    }

    @ParameterizedTest(name = "Профиль принимает имя: {0}")
    @MethodSource("validNameCases")
    void userCanUpdateProfileWithValidName(String caseName, String name) {
        updateName(name, ResponseSpecs.returnsOk());

        getProfile()
                .body("name", equalTo(name));
    }

    @ParameterizedTest(name = "Профиль отклоняет имя: {0}")
    @MethodSource("invalidNameCases")
    void userCannotUpdateProfileWithInvalidName(String caseName, String name) {
        String nameBefore = getProfile()
                .extract()
                .jsonPath()
                .getString("name");

        updateName(name, ResponseSpecs.returnsBadRequest());

        getProfile()
                .body("name", equalTo(nameBefore));
    }

    private void updateName(
            String name,
            io.restassured.specification.ResponseSpecification responseSpec
    ) {
        UpdateCustomerProfileRequest request =
                UpdateCustomerProfileRequest.builder()
                        .name(name)
                        .build();

        new ApiRequester(userSpec, responseSpec)
                .put(Endpoint.CUSTOMER_PROFILE, request);
    }

    private ValidatableResponse getProfile() {
        return new ApiRequester(
                userSpec,
                ResponseSpecs.returnsOk()
        ).get(Endpoint.CUSTOMER_PROFILE);
    }
}

