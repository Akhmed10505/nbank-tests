package common.mocks;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;
import com.github.tomakehurst.wiremock.http.Fault;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

public class FraudCheckStub {

    private static final String FRAUD_PATH = "/fraud-check";
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final WireMockServer server;

    public FraudCheckStub(WireMockServer server) {
        this.server = server;
    }

    public void answer(String decision, boolean requiresManualReview, boolean additionalVerificationRequired) {
        stub(successResponse(decision, requiresManualReview, additionalVerificationRequired));
    }

    public void failWith(Failure failure) {
        switch (failure) {
            case TIMEOUT -> stub(successResponse("APPROVED", false, false)
                    .withFixedDelay(5000));
            case CONNECTION_ERROR -> stub(aResponse().withFault(Fault.EMPTY_RESPONSE));
            case HTTP_ERROR -> stub(aResponse().withStatus(503));
        }
    }

    private ResponseDefinitionBuilder successResponse(String decision, boolean requiresManualReview, boolean additionalVerificationRequired) {
        String body = MAPPER.createObjectNode()
                .put("status", "SUCCESS")
                .put("decision", decision)
                .put("riskScore", 0.2)
                .put("reason", "Fraud check test response")
                .put("requiresManualReview", requiresManualReview)
                .put("additionalVerificationRequired", additionalVerificationRequired)
                .toString();

        return aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody(body);
    }

    private void stub(ResponseDefinitionBuilder response) {
        server.stubFor(post(urlPathEqualTo(FRAUD_PATH)).willReturn(response));
    }

    public enum Failure {
        TIMEOUT,
        CONNECTION_ERROR,
        HTTP_ERROR
    }
}
