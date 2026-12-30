package api.requests.skelethon.requesters;

import api.models.BaseModel;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.HttpRequest;
import api.requests.skelethon.interfaces.GetAllEndpointInterface;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import java.util.List;

public class ValidatedCrudRequester <T extends BaseModel> extends HttpRequest implements GetAllEndpointInterface<T> {
    private final CrudRequester requester;

    public ValidatedCrudRequester(
            RequestSpecification requestSpecification,
            Endpoint endpoint,
            ResponseSpecification responseSpecification
    ) {
        super(requestSpecification, endpoint, responseSpecification);
        this.requester = new CrudRequester(
                requestSpecification, endpoint, responseSpecification);
    }

    public T post(BaseModel model) {
        return (T) requester.post(model)
                .extract()
                .as(endpoint.getResponseModel());
    }

    @Override
    public List<T> getAll(Class<T[]> arrayClass) {
        T[] items = requester.get().extract().as(arrayClass);
        return List.of(items);
    }
}
