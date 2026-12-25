package api.requests.steps;

import api.generators.RandomModelGenerator;
import io.restassured.specification.RequestSpecification;
import api.models.AccountResponse;
import api.models.CreateAccountResponse;
import api.models.DepositRequest;
import api.requests.skelethon.ApiRequester;
import api.requests.skelethon.Endpoint;
import api.specs.ResponseSpecs;

import java.math.BigDecimal;
import java.util.Arrays;

import static api.testdata.TestData.MAX_DEPOSIT_AMOUNT;

public class AccountSteps {

    public long createAccount(RequestSpecification userSpec) {
        CreateAccountResponse account = (CreateAccountResponse)
                new ApiRequester(
                        userSpec,
                        ResponseSpecs.entityWasCreated())
                        .postAndExtract(Endpoint.CREATE_ACCOUNT, null);

        return account.getId();
    }

    public long createFundedAccount(RequestSpecification userSpec, BigDecimal initialBalance) {

        long accountId = createAccount(userSpec);
        BigDecimal remaining = initialBalance;

        while (remaining.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal depositAmount = remaining.min(MAX_DEPOSIT_AMOUNT);
            deposit(userSpec, accountId, depositAmount);
            remaining = remaining.subtract(depositAmount);
        }

        return accountId;
    }

    public void deposit(RequestSpecification userSpec, long accountId, BigDecimal amount) {
        DepositRequest request = RandomModelGenerator.generate(
                DepositRequest.class,
                generated -> {
                    generated.setId(accountId);
                    generated.setBalance(amount.doubleValue());
                }
        );
        new ApiRequester(userSpec, ResponseSpecs.returnsOk())
                .post(Endpoint.DEPOSIT, request);
    }

    public double getBalance(RequestSpecification userSpec, long accountId) {

        AccountResponse[] accounts = new ApiRequester(userSpec, ResponseSpecs.returnsOk())
                .get(Endpoint.CUSTOMER_ACCOUNTS)
                .extract()
                .as(AccountResponse[].class);
        return Arrays.stream(accounts)
                .filter(account -> account.getId() == accountId)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Счёт с id " + accountId + " не найден"))
                .getBalance();
    }
}
