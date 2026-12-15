package airhacks.yoda.files.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class FileToolsTest {

    @TempDir
    Path workingDirectory;

    @Test
    void writtenTextIsReadBack() {
        var confirmation = FileTools.writeTextFile(this.workingDirectory, "nested/yoda.txt", "Strong with Java, you are.");

        assertThat(confirmation).isEqualTo("wrote 26 characters to nested/yoda.txt");
        assertThat(FileTools.readTextFile(this.workingDirectory, "nested/yoda.txt"))
                .isEqualTo("Strong with Java, you are.");
    }

    @ParameterizedTest
    @ValueSource(strings = { "../secret.txt", "/etc/passwd", "nested/../../secret.txt", "." })
    void pathsOutsideOfTheWorkingDirectoryAreRejected(String path) {
        assertThatThrownBy(() -> FileTools.readTextFile(this.workingDirectory, path))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> FileTools.writeTextFile(this.workingDirectory, path, "x"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
