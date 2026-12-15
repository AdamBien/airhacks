package airhacks.yoda.transformation.boundary;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import airhacks.yoda.transformation.entity.Files2Transform;

class YodaTransformationTest {

    static Stream<Arguments> arguments() {
        return Stream.of(
                Arguments.of(new String[] {}, new Files2Transform("input.txt", "yoda.txt")),
                Arguments.of(new String[] { "a.txt" }, new Files2Transform("a.txt", "yoda.txt")),
                Arguments.of(new String[] { "a.txt", "b.txt" }, new Files2Transform("a.txt", "b.txt")));
    }

    @ParameterizedTest
    @MethodSource("arguments")
    void missingArgumentsFallBackToDefaults(String[] args, Files2Transform expected) {
        assertThat(YodaTransformation.files(args)).isEqualTo(expected);
    }
}
