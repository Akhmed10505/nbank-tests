package api.testdata;

import java.math.BigDecimal;

public final class TestData {
    private TestData() {
    }

    public static final BigDecimal MIN_AMOUNT =
            new BigDecimal("0.01");

    public static final BigDecimal AMOUNT_BELOW_MINIMUM =
            new BigDecimal("0.001");

    public static final BigDecimal AMOUNT_ABOVE_MINIMUM =
            new BigDecimal("0.02");

    public static final BigDecimal MAX_DEPOSIT_AMOUNT =
            new BigDecimal("5000.00");

    public static final BigDecimal DEPOSIT_BELOW_MAXIMUM =
            new BigDecimal("4999.99");

    public static final BigDecimal DEPOSIT_ABOVE_MAXIMUM =
            new BigDecimal("5000.01");

    public static final BigDecimal MAX_TRANSFER_AMOUNT =
            new BigDecimal("10000.00");

    public static final BigDecimal TRANSFER_BELOW_MAXIMUM =
            new BigDecimal("9999.99");

    public static final BigDecimal TRANSFER_ABOVE_MAXIMUM =
            new BigDecimal("10000.01");

    public static final BigDecimal TRANSFER_INITIAL_BALANCE =
            new BigDecimal("10000.00");

    public static final BigDecimal INSUFFICIENT_TRANSFER_AMOUNT =
            new BigDecimal("6000.00");

    public static final BigDecimal INSUFFICIENT_TRANSFER_BALANCE =
            new BigDecimal("5000.00");

    public static final BigDecimal ZERO_BALANCE = BigDecimal.ZERO;
}