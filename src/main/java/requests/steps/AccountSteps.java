package requests.steps;

import io.restassured.specification.RequestSpecification;
import models.CreateAccountResponse;
import models.DepositRequest;
import requests.skelethon.ApiRequester;
import requests.skelethon.Endpoint;
import specs.ResponseSpecs;

import java.math.BigDecimal;

public class AccountSteps {
    private static final BigDecimal MAX_DEPOSIT =
            new BigDecimal("5000.00");

    public long createAccount(RequestSpecification userSpec) {
        CreateAccountResponse account = (CreateAccountResponse)
                new ApiRequester(
                        userSpec,
                        ResponseSpecs.entityWasCreated())
                        .postAndExtract(Endpoint.CREATE_ACCOUNT, null);

        return account.getId();
    }

    public long createFundedAccount(
            RequestSpecification userSpec,
            BigDecimal initialBalance
    ) {
        long accountId = createAccount(userSpec);
        BigDecimal remaining = initialBalance;

        while (remaining.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal depositAmount = remaining.min(MAX_DEPOSIT);
            deposit(userSpec, accountId, depositAmount);
            remaining = remaining.subtract(depositAmount);
        }

        return accountId;
    }

    public void deposit(
            RequestSpecification userSpec,
            long accountId,
            BigDecimal amount
    ) {
        DepositRequest request = DepositRequest.builder()
                .id(accountId)
                .balance(amount.doubleValue())
                .build();

        new ApiRequester(
                userSpec,
                ResponseSpecs.returnsOk()
        ).post(Endpoint.DEPOSIT, request);
    }

    public double getBalance(
            RequestSpecification userSpec,
            long accountId
    ) {
        return new ApiRequester(
                userSpec,
                ResponseSpecs.returnsOk()
        ).get(Endpoint.CUSTOMER_ACCOUNTS)
                .extract()
                .jsonPath()
                .getDouble(
                        "find { it.id == " + accountId + " }.balance");
    }
}
