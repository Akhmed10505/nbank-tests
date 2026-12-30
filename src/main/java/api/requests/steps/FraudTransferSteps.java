package api.requests.steps;

import api.models.FraudDepositRequest;
import api.models.TransferRequest;
import api.models.TransferResponse;
import api.requests.skelethon.Endpoint;
import api.requests.skelethon.requesters.CrudRequester;
import api.requests.skelethon.requesters.ValidatedCrudRequester;
import api.specs.ResponseSpecs;
import io.restassured.specification.RequestSpecification;

import java.math.BigDecimal;

public class FraudTransferSteps {
    public void deposit(RequestSpecification userSpec, long accountId, BigDecimal amount) {

        FraudDepositRequest request = FraudDepositRequest.builder()
                .accountId(accountId)
                .amount(amount.doubleValue())
                .description("Test deposit")
                .build();

        new CrudRequester(userSpec, Endpoint.FRAUD_DEPOSIT, ResponseSpecs.returnsOk())
                .post(request);
    }

    public TransferResponse transfer(RequestSpecification userSpec, long senderId, long receiverId, BigDecimal amount) {

        TransferRequest request = TransferRequest.builder()
                .senderAccountId(senderId)
                .receiverAccountId(receiverId)
                .amount(amount.doubleValue())
                .build();

        return new ValidatedCrudRequester<TransferResponse>(
                userSpec,
                Endpoint.TRANSFER_WITH_FRAUD_CHECK,
                ResponseSpecs.returnsOk())
                .post(request);
    }
}
