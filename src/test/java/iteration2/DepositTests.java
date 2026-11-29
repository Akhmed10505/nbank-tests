package iteration2;


import models.DepositRequest;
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


public class DepositTests extends BaseTest {

    public static Stream<Arguments> validDepositCases() {
        return Stream.of(
                Arguments.of("минимальный депозит", TestData.MIN_AMOUNT),
                Arguments.of("выше минимального", TestData.AMOUNT_ABOVE_MINIMUM),
                Arguments.of("ниже максимального", TestData.DEPOSIT_BELOW_MAXIMUM),
                Arguments.of("максимальный депозит", TestData.MAX_DEPOSIT_AMOUNT)
        );
    }

    public static Stream<Arguments> invalidDepositCases() {
        return Stream.of(
                Arguments.of("нулевой депозит", BigDecimal.ZERO),
                Arguments.of("ниже минимального", TestData.AMOUNT_BELOW_MINIMUM),
                Arguments.of("выше максимального", TestData.DEPOSIT_ABOVE_MAXIMUM),
                Arguments.of("отрицательный депозит", BigDecimal.valueOf(-1))
        );
    }

    @ParameterizedTest(name = "Депозит проходит: {0}")
    @MethodSource("validDepositCases")
    void userCanDepositValidAmount(String caseName, BigDecimal amount) {
        long accountId = accountSteps.createAccount(userSpec);

        DepositRequest request = DepositRequest.builder()
                .id(accountId)
                .balance(amount.doubleValue())
                .build();

        new ApiRequester(userSpec, ResponseSpecs.returnsOk())
                .post(Endpoint.DEPOSIT, request);

        assertThat(accountSteps.getBalance(userSpec, accountId))
                .isCloseTo(amount.doubleValue(), within(0.001));
    }

    @ParameterizedTest(name = "Депозит отклоняется: {0}")
    @MethodSource("invalidDepositCases")
    void userCannotDepositInvalidAmount(String caseName, BigDecimal amount) {
        long accountId = accountSteps.createAccount(userSpec);

        DepositRequest request = DepositRequest.builder()
                .id(accountId)
                .balance(amount.doubleValue())
                .build();

        new ApiRequester(userSpec, ResponseSpecs.returnsBadRequest())
                .post(Endpoint.DEPOSIT, request);

        assertThat(accountSteps.getBalance(userSpec, accountId))
                .isCloseTo(0.0, within(0.001));
    }
}
