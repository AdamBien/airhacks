package airhacks.qmp.tools.control;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CharacterCounterTest {

    CharacterCounter cut = new CharacterCounter();

    @ParameterizedTest
    @CsvSource({ "Jakarta EE, 10", "'', 0", "☕🚀, 2" })
    void countCharacters(String text, int expected) {
        assertEquals(expected, this.cut.countCharacters(text));
    }
}
