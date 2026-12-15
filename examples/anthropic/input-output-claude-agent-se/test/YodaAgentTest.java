import airhacks.yoda.transformation.control.YodaAgent;
import org.json.JSONObject;

void main() throws IOException {
    onlyAnIdleSessionWithoutPendingActionIsFinished();
    messageTextIsJoinedFromItsTextBlocks();
    toolCallsReadAndWriteFiles();
    failingToolCallIsReportedToTheAgent();
}

void onlyAnIdleSessionWithoutPendingActionIsFinished() {
    finished(true, """
            {"type":"session.status_terminated"}""");
    finished(true, """
            {"type":"session.status_idle","stop_reason":{"type":"end_turn"}}""");
    finished(false, """
            {"type":"session.status_idle","stop_reason":{"type":"requires_action","event_ids":["sevt_1"]}}""");
    finished(false, """
            {"type":"agent.message","content":[]}""");
}

void finished(boolean expected, String event) {
    var actual = YodaAgent.isFinished(new JSONObject(event));
    assert expected == actual : "expected finished=%s for %s".formatted(expected, event);
}

void messageTextIsJoinedFromItsTextBlocks() {
    var text = YodaAgent.text(new JSONObject("""
            {"type":"agent.message","content":[{"type":"text","text":"Written, "},{"type":"text","text":"the file is."}]}"""));
    assert "Written, the file is.".equals(text) : "unexpected text: " + text;
}

void toolCallsReadAndWriteFiles() throws IOException {
    var workingDirectory = Files.createTempDirectory("yoda");

    var written = YodaAgent.execute(workingDirectory, new JSONObject("""
            {"type":"agent.custom_tool_use","id":"sevt_1","name":"write_text_file",
             "input":{"path":"yoda.txt","content":"Line one.\\nA \\"quote\\", hmm."}}"""));
    var expected = "Line one.\nA \"quote\", hmm.";
    var stored = Files.readString(workingDirectory.resolve("yoda.txt"));
    assert expected.equals(stored) : "unexpected file content: " + stored;
    isResult(written, "sevt_1", "wrote 25 characters to yoda.txt", false);

    var read = YodaAgent.execute(workingDirectory, new JSONObject("""
            {"type":"agent.custom_tool_use","id":"sevt_2","name":"read_text_file","input":{"path":"yoda.txt"}}"""));
    isResult(read, "sevt_2", expected, false);
}

void failingToolCallIsReportedToTheAgent() throws IOException {
    var workingDirectory = Files.createTempDirectory("yoda");

    var outside = YodaAgent.execute(workingDirectory, new JSONObject("""
            {"type":"agent.custom_tool_use","id":"sevt_3","name":"read_text_file","input":{"path":"../secret.txt"}}"""));
    isResult(outside, "sevt_3", "../secret.txt is not a file inside of the working directory", true);

    var unknown = YodaAgent.execute(workingDirectory, new JSONObject("""
            {"type":"agent.custom_tool_use","id":"sevt_4","name":"delete_file","input":{"path":"yoda.txt"}}"""));
    isResult(unknown, "sevt_4", "unknown tool: delete_file", true);
}

void isResult(JSONObject result, String callId, String text, boolean isError) {
    var expected = Map.of(
            "type", "user.custom_tool_result",
            "custom_tool_use_id", callId,
            "content", List.of(Map.of("type", "text", "text", text)),
            "is_error", isError);
    assert expected.equals(result.toMap()) : "expected %s but got %s".formatted(expected, result);
}
