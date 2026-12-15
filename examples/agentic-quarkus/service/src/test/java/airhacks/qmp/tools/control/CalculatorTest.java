package airhacks.qmp.tools.control;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CalculatorTest {

    Calculator cut = new Calculator();

    @ParameterizedTest(name = "{0} {2} {1} = {3}")
    @CsvSource({
            "7,   5,   SUBTRACT, 2",
            "1.5, 2,   ADD,      3.5",
            "1.1, 1.1, MULTIPLY, 1.21",
            "1,   4,   DIVIDE,   0.25",
            "2,   3,   DIVIDE,   0.6666666667"
    })
    void calculate(BigDecimal first, BigDecimal second, Operation operation, BigDecimal expected) {
        assertEquals(expected, this.cut.calculate(first, second, operation));
    }

    @Test
    void aDivisionByZeroIsRejected() {
        var rejection = assertThrows(IllegalArgumentException.class,
                () -> this.cut.calculate(BigDecimal.ONE, BigDecimal.ZERO, Operation.DIVIDE));
        assertEquals("division by zero: the second number must not be zero", rejection.getMessage());
    }
}
