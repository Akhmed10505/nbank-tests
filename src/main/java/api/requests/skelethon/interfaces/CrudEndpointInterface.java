package api.requests.skelethon.interfaces;

import api.models.BaseModel;

public interface CrudEndpointInterface<R> {
    R post(BaseModel model);

    R get();

    R put(BaseModel model);
}
