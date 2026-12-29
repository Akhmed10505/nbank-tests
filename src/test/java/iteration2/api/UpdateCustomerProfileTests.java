package iteration2.api;



import api.requests.skelethon.requesters.CrudRequester;
import api.requests.steps.DataBaseSteps;
import api.dao.UserDao;
import api.generators.RandomModelGenerator;
import api.models.CustomerProfileResponse;
import api.models.UpdateCustomerProfileRequest;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import api.requests.skelethon.Endpoint;
import api.specs.ResponseSpecs;


import java.util.stream.Stream;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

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
    public void userCanUpdateProfileWithValidName(String caseName, String name) {
        updateName(name, ResponseSpecs.returnsOk());

        assertThat(getProfile().getName()).isEqualTo(name);

        UserDao userDao = DataBaseSteps.getUserById(testUser.id());
        assertThat(userDao).isNotNull();
        assertThat(userDao.getName()).isEqualTo(name);
    }

    @ParameterizedTest(name = "Профиль отклоняет имя: {0}")
    @MethodSource("invalidNameCases")
    public void userCannotUpdateProfileWithInvalidName(String caseName, String name) {
        String nameBefore = getProfile().getName();

        updateName(name, ResponseSpecs.returnsBadRequest());

        assertThat(getProfile().getName()).isEqualTo(nameBefore);

        UserDao userDao = DataBaseSteps.getUserById(testUser.id());
        assertThat(userDao).isNotNull();
        assertThat(userDao.getName()).isEqualTo(nameBefore);
    }

    private void updateName(String name, io.restassured.specification.ResponseSpecification responseSpec) {
        UpdateCustomerProfileRequest request = RandomModelGenerator.generate(
                UpdateCustomerProfileRequest.class,
                generated -> generated.setName(name));

        new CrudRequester(userSpec, Endpoint.CUSTOMER_PROFILE, responseSpec)
                .put(request);
    }

    private CustomerProfileResponse getProfile() {
        return new CrudRequester(userSpec, Endpoint.CUSTOMER_PROFILE, ResponseSpecs.returnsOk())
                .get()
                .extract()
                .as(CustomerProfileResponse.class);
    }
}

