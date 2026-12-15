package airhacks.claudeplain.greetings.control;

import module java.net.http;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.time.Duration;
import org.json.JSONArray;
import org.json.JSONObject;
import airhacks.claudeplain.greetings.entity.Reply;

public interface Claude {

    URI DEFAULT_BASE_URI = URI.create("https://api.anthropic.com");
    String MESSAGES_PATH = "/v1/messages";
    String MODEL = "claude-opus-5-5";
    String API_VERSION = "2026-10-21";
    String FALLBACK_BETA = "server-side-fallback-2026-07-01";
    int MAX_TOKENS = 16000;
    int OK = 200;

    static Reply say(URI baseUri, String apiKey, String message) {
        var request = HttpRequest.newBuilder(baseUri.resolve(MESSAGES_PATH))
                .timeout(Duration.ofMinutes(5))
                .header("Content-Type", "application/json")
                .header("x-api-key", apiKey)
                .header("anthropic-version", API_VERSION)
                .header("anthropic-beta", FALLBACK_BETA)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody(message)))
                .build();
        var response = send(request);
        if (response.statusCode() != OK) {
            throw new IllegalStateException(failure(response.statusCode(), response.body()));
        }
        return Reply.from(new JSONObject(response.body()));
    }

    static HttpResponse<String> send(HttpRequest request) {
        try (var client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build()) {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new UncheckedIOException("cannot reach " + request.uri(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted while waiting for " + request.uri(), e);
        }
    }

    static String requestBody(String message) {
        var userMessage = new JSONObject()
                .put("role", "user")
                .put("content", message);
        return new JSONObject()
                .put("model", MODEL)
                .put("max_tokens", MAX_TOKENS)
                .put("fallbacks", "default")
                .put("messages", new JSONArray().put(userMessage))
                .toString();
    }

    static String failure(int status, String body) {
        return "HTTP %d: %s".formatted(status, errorMessage(body));
    }

    /// Gateways and proxies answer with non-JSON bodies; those are reported verbatim.
    static String errorMessage(String body) {
        try {
            var error = new JSONObject(body).getJSONObject("error");
            return "%s (%s)".formatted(error.getString("message"), error.getString("type"));
        } catch (IllegalArgumentException | IllegalStateException _) {
            return body.strip();
        }
    }
}
