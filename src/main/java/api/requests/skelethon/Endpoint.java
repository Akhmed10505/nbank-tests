package api.requests.skelethon;


import api.models.*;
import lombok.Getter;

@Getter
public enum Endpoint {

    CREATE_USER(
            "/admin/users",
            CreateUserRequest.class,
            CreateUserResponse.class
    ),

    LOGIN(
            "/auth/login",
            LoginUserRequest.class,
            LoginUserResponse.class
    ),

    CREATE_ACCOUNT(
            "/accounts",
            BaseModel.class,
            CreateAccountResponse.class
    ),

    DEPOSIT(
            "/accounts/deposit",
            DepositRequest.class,
            AccountResponse.class
    ),

    TRANSFER(
            "/accounts/transfer",
            TransferRequest.class,
            AccountResponse.class
    ),

    FRAUD_DEPOSIT(
            "/accounts/deposit",
            FraudDepositRequest.class,
            AccountResponse.class
    ),

    TRANSFER_WITH_FRAUD_CHECK(
            "/accounts/transfer-with-fraud-check",
            TransferRequest.class,
            TransferResponse.class
    ),

    CUSTOMER_ACCOUNTS(
            "/customer/accounts",
            BaseModel.class,
            AccountResponse.class
    ),

    CUSTOMER_PROFILE(
            "/customer/profile",
            UpdateCustomerProfileRequest.class,
            CustomerProfileResponse.class
    );

    private final String path;
    private final Class<? extends BaseModel> requestModel;
    private final Class<? extends BaseModel> responseModel;

    Endpoint(
            String path,
            Class<? extends BaseModel> requestModel,
            Class<? extends BaseModel> responseModel
    ) {
        this.path = path;
        this.requestModel = requestModel;
        this.responseModel = responseModel;
    }

}
