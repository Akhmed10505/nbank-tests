package api.requests.skelethon.interfaces;

import api.models.BaseModel;

import java.util.List;

public interface GetAllEndpointInterface<T extends BaseModel> {
    List<T> getAll(Class<T[]> arrayClass);
}
