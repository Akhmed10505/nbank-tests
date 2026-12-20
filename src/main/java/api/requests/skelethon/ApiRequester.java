package api.requests.skelethon;

import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import api.models.BaseModel;

import static io.restassured.RestAssured.given;

public class ApiRequester {

    private final RequestSpecification requestSpecification;
    private final ResponseSpecification responseSpecification;

    public ApiRequester(
            RequestSpecification requestSpecification,
            ResponseSpecification responseSpecification
    ) {
        this.requestSpecification = requestSpecification;
        this.responseSpecification = responseSpecification;
    }

    public ValidatableResponse post(Endpoint endpoint, BaseModel model) {
        validateModel(endpoint, model);

        var request = given().spec(requestSpecification);

        if (model != null) {
            request.body(model);
        }

        return request
                .post(endpoint.getPath())
                .then()
                .spec(responseSpecification);
    }

    public ValidatableResponse get(Endpoint endpoint) {
        return given()
                .spec(requestSpecification)
                .get(endpoint.getPath())
                .then()
                .spec(responseSpecification);
    }

    public ValidatableResponse put(Endpoint endpoint, BaseModel model) {
        validateModel(endpoint, model);

        return given()
                .spec(requestSpecification)
                .body(model)
                .put(endpoint.getPath())
                .then()
                .spec(responseSpecification);
    }

    public BaseModel postAndExtract(Endpoint endpoint, BaseModel model) {
        return post(endpoint, model)
                .extract()
                .as(endpoint.getResponseModel());
    }

    private void validateModel(Endpoint endpoint, BaseModel model) {
        if (model != null && !endpoint.getRequestModel().isInstance(model)) {
            throw new IllegalArgumentException(
                    "Для " + endpoint
                            + " ожидалась модель "
                            + endpoint.getRequestModel().getSimpleName()
                            + ", но передана "
                            + model.getClass().getSimpleName()
            );
        }
    }
}
