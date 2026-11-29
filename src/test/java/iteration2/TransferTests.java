package iteration2;

import models.TransferRequest;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import requests.skelethon.ApiRequester;
import requests.skelethon.Endpoint;
import specs.ResponseSpecs;
import testdata.TestData;

import java.math.BigDecimal;
import java.util.stream.Stream;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.within;

public class TransferTests extends BaseTest {

    public static Stream<Arguments> validTransferCases() {
        return Stream.of(
                Arguments.of("минимальный перевод", TestData.MIN_AMOUNT),
                Arguments.of("выше минимального", TestData.AMOUNT_ABOVE_MINIMUM),
                Arguments.of("ниже максимального", TestData.TRANSFER_BELOW_MAXIMUM),
                Arguments.of("максимальный перевод", TestData.MAX_TRANSFER_AMOUNT)
        );
    }

    public static Stream<Arguments> invalidTransferCases() {
        return Stream.of(
                Arguments.of("нулевой перевод", BigDecimal.ZERO, new BigDecimal("10000")),
                Arguments.of("ниже минимума", TestData.AMOUNT_BELOW_MINIMUM, new BigDecimal("10000")),
                Arguments.of("выше максимума", TestData.TRANSFER_ABOVE_MAXIMUM, new BigDecimal("10000")),
                Arguments.of("отрицательный перевод", BigDecimal.valueOf(-1), new BigDecimal("10000")),
                Arguments.of("недостаточно средств", new BigDecimal("6000"), new BigDecimal("5000"))
        );
    }

    @ParameterizedTest(name = "Перевод проходит: {0}")
    @MethodSource("validTransferCases")
    void userCanTransferValidAmount(String caseName, BigDecimal amount) {
        BigDecimal senderStartBalance = new BigDecimal("10000");

        long senderId = accountSteps.createFundedAccount(
                userSpec,
                senderStartBalance
        );
        long receiverId = accountSteps.createAccount(userSpec);

        sendTransfer(senderId, receiverId, amount, ResponseSpecs.returnsOk());

        assertThat(accountSteps.getBalance(userSpec, senderId))
                .isCloseTo(
                        senderStartBalance.subtract(amount).doubleValue(),
                        within(0.001)
                );

        assertThat(accountSteps.getBalance(userSpec, receiverId))
                .isCloseTo(amount.doubleValue(), within(0.001));
    }

    @ParameterizedTest(name = "Перевод отклоняется: {0}")
    @MethodSource("invalidTransferCases")
    void userCannotTransferInvalidAmount(
            String caseName,
            BigDecimal amount,
            BigDecimal senderStartBalance
    ) {
        long senderId = accountSteps.createFundedAccount(
                userSpec,
                senderStartBalance
        );
        long receiverId = accountSteps.createAccount(userSpec);

        sendTransfer(senderId, receiverId, amount, ResponseSpecs.returnsBadRequest());

        assertThat(accountSteps.getBalance(userSpec, senderId))
                .isCloseTo(senderStartBalance.doubleValue(), within(0.001));

        assertThat(accountSteps.getBalance(userSpec, receiverId))
                .isCloseTo(0.0, within(0.001));
    }

    private void sendTransfer(
            long senderId,
            long receiverId,
            BigDecimal amount,
            io.restassured.specification.ResponseSpecification responseSpec
    ) {
        TransferRequest request = TransferRequest.builder()
                .senderAccountId(senderId)
                .receiverAccountId(receiverId)
                .amount(amount.doubleValue())
                .build();

        new ApiRequester(userSpec, responseSpec)
                .post(Endpoint.TRANSFER, request);
    }
}
