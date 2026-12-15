import org.json.JSONObject;
import airhacks.claudeplain.greetings.entity.Reply;

void main() {
    var reply = Reply.from(new JSONObject("""
            {
              "model": "claude-opus-5-5",
              "stop_reason": "end_turn",
              "content": [
                {"type": "thinking", "thinking": "", "signature": "abc"},
                {"type": "text", "text": "Hello!"},
                {"type": "fallback", "from": {"model": "a"}, "to": {"model": "b"}},
                {"type": "text", "text": "Nice to meet you."}
              ],
              "usage": {"input_tokens": 11, "output_tokens": 7}
            }
            """));

    var expectedText = "Hello!\nNice to meet you.";
    assert expectedText.equals(reply.text()) : "expected %s but got %s".formatted(expectedText, reply.text());
    assert !reply.isRefusal() : "end_turn must not be a refusal";

    var expectedUsage = "claude-opus-5-5 · end_turn · 11 in / 7 out tokens";
    assert expectedUsage.equals(reply.usage()) : "expected %s but got %s".formatted(expectedUsage, reply.usage());

    var refusal = Reply.from(new JSONObject("""
            {"model": "claude-opus-5-5", "stop_reason": "refusal", "content": [], "usage": {}}
            """));
    assert refusal.isRefusal() : "stop_reason refusal must be a refusal";
    assert refusal.text().isEmpty() : "expected no text but got " + refusal.text();
}
