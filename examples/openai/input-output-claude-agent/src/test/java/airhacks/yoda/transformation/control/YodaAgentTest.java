package airhacks.yoda.transformation.control;

import static org.assertj.core.api.Assertions.assertThat;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import airhacks.yoda.files.control.FileTools;

class YodaAgentTest {

    @TempDir
    Path workingDirectory;

    @Test
    void toolsWriteAndReadInTheWorkingDirectory() {
        var written = YodaAgent.result(this.workingDirectory, FileTools.WRITE_TEXT_FILE,
                """
                {"path":"yoda.txt","content":"Simple, code is."}
                """);
        var read = YodaAgent.result(this.workingDirectory, FileTools.READ_TEXT_FILE,
                """
                {"path":"yoda.txt"}
                """);

        assertThat(written).isEqualTo("wrote 16 characters to yoda.txt");
        assertThat(read).isEqualTo("Simple, code is.");
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "read_text_file  | {\"path\":\"../secret.txt\"} | ../secret.txt",
            "write_text_file | {\"path\":\"yoda.txt\"}      | content",
            "read_text_file  | {\"path\":42}                | path",
            "read_text_file  | not json                     | not JSON",
            "delete_file     | {\"path\":\"yoda.txt\"}      | unknown tool" })
    void failingToolCallIsReportedToTheModel(String tool, String arguments, String expected) {
        assertThat(YodaAgent.result(this.workingDirectory, tool, arguments))
                .startsWith("error: ")
                .contains(expected);
    }
}
