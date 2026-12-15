package airhacks.qmp.tools.control;

import java.util.random.RandomGenerator;
import dev.langchain4j.agent.tool.Tool;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class RandomNumbers {

    RandomGenerator random = RandomGenerator.getDefault();

    @Tool(name = "pick-random-number", value = "picks a random whole number from lowest to highest, both included")
    public long pickRandomNumber(long lowest, long highest) {
        if (lowest > highest) {
            throw new IllegalArgumentException("lowest is above highest");
        }
        if (highest < Long.MAX_VALUE) {
            return this.random.nextLong(lowest, highest + 1);
        }
        if (lowest > Long.MIN_VALUE) {
            return this.random.nextLong(lowest - 1, highest) + 1;
        }
        return this.random.nextLong();
    }
}
