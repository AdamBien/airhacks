package airhacks.claudeplain.greetings.entity;

import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.json.JSONObject;

public record Reply(String model, String text, String stopReason, int inputTokens, int outputTokens) {

    static String TEXT_BLOCK = "text";

    public static Reply from(JSONObject message) {
        var usage = message.getJSONObject("usage");
        return new Reply(
                message.getString("model"),
                text(message),
                message.optString("stop_reason", "unknown"),
                usage.optInt("input_tokens"),
                usage.optInt("output_tokens"));
    }

    static String text(JSONObject message) {
        var content = message.getJSONArray("content");
        return IntStream.range(0, content.length())
                .mapToObj(content::getJSONObject)
                .filter(Reply::isText)
                .map(block -> block.getString(TEXT_BLOCK))
                .collect(Collectors.joining("\n"));
    }

    static boolean isText(JSONObject block) {
        return TEXT_BLOCK.equals(block.optString("type"));
    }

    public boolean isRefusal() {
        return "refusal".equals(this.stopReason);
    }

    public String usage() {
        return "%s · %s · %d in / %d out tokens".formatted(this.model, this.stopReason, this.inputTokens, this.outputTokens);
    }
}
