package airhacks.qmp.tools.control;

import java.math.BigDecimal;
import dev.langchain4j.agent.tool.Tool;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class Calculator {

    @Tool(name = "calculate", value = "adds, subtracts, multiplies or divides two numbers")
    public BigDecimal calculate(BigDecimal firstNumber, BigDecimal secondNumber, Operation operation) {
        return operation.apply(firstNumber, secondNumber);
    }
}
