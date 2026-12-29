package iteration2.api;


import api.requests.skelethon.requesters.CrudRequester;
import api.requests.steps.DataBaseSteps;
import api.dao.AccountDao;
import api.generators.RandomModelGenerator;
import common.annotations.APIVersion;
import io.restassured.specification.ResponseSpecification;
import api.models.DepositRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import api.requests.skelethon.Endpoint;
import api.specs.ResponseSpecs;
import api.testdata.TestData;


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
                Arguments.of("выше максимального", TestData.DEPOSIT_ABOVE_MAXIMUM),
                Arguments.of("отрицательный депозит", BigDecimal.valueOf(-1))
        );
    }

    @ParameterizedTest(name = "Депозит проходит: {0}")
    @MethodSource("validDepositCases")
    public void userCanDepositValidAmount(String caseName, BigDecimal amount) {
        long accountId = accountSteps.createAccount(userSpec);

        sendDeposit(accountId, amount, ResponseSpecs.returnsOk());
        assertThat(accountSteps.getBalance(userSpec, accountId))
                .isCloseTo(amount.doubleValue(), within(0.001));

        AccountDao accountDao = DataBaseSteps.getAccountById(accountId);
        assertThat(accountDao).isNotNull();
        assertThat(accountDao.getBalance()).isCloseTo(amount.doubleValue(), within(0.001));
    }

    @ParameterizedTest(name = "Депозит отклоняется: {0}")
    @MethodSource("invalidDepositCases")
    public void userCannotDepositInvalidAmount(String caseName, BigDecimal amount) {
        long accountId = accountSteps.createAccount(userSpec);

        sendDeposit(accountId, amount, ResponseSpecs.returnsBadRequest());

        assertThat(accountSteps.getBalance(userSpec, accountId))
                .isCloseTo(TestData.ZERO_BALANCE.doubleValue(), within(0.001));

        AccountDao accountDao = DataBaseSteps.getAccountById(accountId);
        assertThat(accountDao).isNotNull();
        assertThat(accountDao.getBalance()).isZero();
    }

    @Test
    @APIVersion("with_validation_fix")
    public void userCannotDepositBelowMinimumOnValidationFix() {
        long accountId = accountSteps.createAccount(userSpec);

        sendDeposit(accountId, TestData.AMOUNT_BELOW_MINIMUM, ResponseSpecs.returnsBadRequest());

        assertThat(accountSteps.getBalance(userSpec, accountId)).isZero();
    }

    @Test
    @APIVersion("with_database_with_fix")
    public void depositBelowMinimumLeavesBalanceUnchangedOnDatabase() {
        long accountId = accountSteps.createAccount(userSpec);

        sendDeposit(accountId, TestData.AMOUNT_BELOW_MINIMUM, ResponseSpecs.returnsOk());

        AccountDao accountDao = DataBaseSteps.getAccountById(accountId);
        assertThat(accountDao).isNotNull();
        assertThat(accountDao.getBalance()).isZero();
    }

    private void sendDeposit(long accountId, BigDecimal amount, ResponseSpecification responseSpec) {
        DepositRequest request = RandomModelGenerator.generate(
                DepositRequest.class,
                generated -> {
                    generated.setId(accountId);
                    generated.setBalance(amount.doubleValue());
                }
        );

        new CrudRequester(userSpec, Endpoint.DEPOSIT, responseSpec)
                .post(request);
    }
}
