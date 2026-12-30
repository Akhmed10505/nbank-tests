package api.requests.skelethon.requesters;

import api.models.BaseModel;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.HttpRequest;
import api.requests.skelethon.interfaces.CrudEndpointInterface;
import common.helpers.StepLogger;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import static io.restassured.RestAssured.given;

public class CrudRequester extends HttpRequest implements CrudEndpointInterface<ValidatableResponse> {
    public CrudRequester(
            RequestSpecification requestSpecification,
            Endpoint endpoint,
            ResponseSpecification responseSpecification
    ) {
        super(requestSpecification, endpoint, responseSpecification);
    }

    @Override
    public ValidatableResponse post(BaseModel model) {
        validateModel(model);

        return StepLogger.log("POST " + endpoint.getPath(), () -> {
            var request = given().spec(requestSpecification);
            if (model != null) {
                request.body(model);
            }

            return request.post(endpoint.getPath())
                    .then()
                    .spec(responseSpecification);
        });
    }

    @Override
    public ValidatableResponse get() {
        return StepLogger.log("GET " + endpoint.getPath(), () ->
                given().spec(requestSpecification)
                        .get(endpoint.getPath())
                        .then()
                        .spec(responseSpecification));
    }

    @Override
    public ValidatableResponse put(BaseModel model) {
        validateModel(model);

        return StepLogger.log("PUT " + endpoint.getPath(), () ->
                given().spec(requestSpecification)
                        .body(model)
                        .put(endpoint.getPath())
                        .then()
                        .spec(responseSpecification));
    }

    private void validateModel(BaseModel model) {
        if (model != null && !endpoint.getRequestModel().isInstance(model)) {
            throw new IllegalArgumentException(
                    "Для %s ожидалась модель %s, передана %s".formatted(
                            endpoint,
                            endpoint.getRequestModel().getSimpleName(),
                            model.getClass().getSimpleName()));
        }
    }

}
