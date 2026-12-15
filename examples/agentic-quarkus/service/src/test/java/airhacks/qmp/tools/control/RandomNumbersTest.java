package airhacks.qmp.tools.control;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class RandomNumbersTest {

    RandomNumbers cut = new RandomNumbers();

    @Test
    void aPickLiesWithinTheBoundsAndReachesBoth() {
        var picked = Stream.generate(() -> this.cut.pickRandomNumber(1, 3))
                .limit(500)
                .collect(Collectors.toSet());
        assertEquals(Set.of(1L, 2L, 3L), picked);
    }

    @Test
    void equalBoundsGiveThatNumber() {
        assertEquals(5, this.cut.pickRandomNumber(5, 5));
    }

    @Test
    void theWholeRangeIsAccepted() {
        this.cut.pickRandomNumber(Long.MIN_VALUE, Long.MAX_VALUE);
        assertEquals(Long.MAX_VALUE, this.cut.pickRandomNumber(Long.MAX_VALUE, Long.MAX_VALUE));
    }

    @Test
    void aLowestAboveTheHighestIsRejected() {
        var rejection = assertThrows(IllegalArgumentException.class, () -> this.cut.pickRandomNumber(9, 1));
        assertEquals("lowest is above highest", rejection.getMessage());
    }
}
