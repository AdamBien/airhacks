package airhacks.qmp.tools.control;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.function.BinaryOperator;

public enum Operation {

    ADD(BigDecimal::add),
    SUBTRACT(BigDecimal::subtract),
    MULTIPLY(BigDecimal::multiply),
    DIVIDE(Operation::divide);

    static final int DECIMAL_PLACES = 10;

    BinaryOperator<BigDecimal> calculation;

    Operation(BinaryOperator<BigDecimal> calculation) {
        this.calculation = calculation;
    }

    BigDecimal apply(BigDecimal first, BigDecimal second) {
        return this.calculation.apply(first, second);
    }

    static BigDecimal divide(BigDecimal first, BigDecimal second) {
        if (second.signum() == 0) {
            throw new IllegalArgumentException("division by zero: the second number must not be zero");
        }
        try {
            return first.divide(second);
        } catch (ArithmeticException _) {
            // the division does not end, so there is no exact result
            return first.divide(second, DECIMAL_PLACES, RoundingMode.HALF_UP);
        }
    }
}
