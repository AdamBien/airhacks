package airhacks.yoda.transformation.control;

import module java.base;
import module java.net.http;
import java.net.http.HttpResponse.BodyHandlers;
import org.json.JSONObject;

/// The Claude Managed Agents REST API: JSON in, JSON out.
public interface ManagedAgents {

    String BASE_URL = System.getenv().getOrDefault("ANTHROPIC_BASE_URL", "https://api.anthropic.com");
    String API_VERSION = "2026-10-21";
    String BETA = "managed-agents-2026-04-01";
    String DATA = "data:";
    HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    static JSONObject post(String path, JSONObject body) {
        var request = request(path)
                .header("content-type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();
        var response = send(request, BodyHandlers.ofString());
        if (isFailure(response)) {
            throw failure(response, response.body());
        }
        return new JSONObject(response.body());
    }

    /// The server-sent events of a session. The connection is established when this method
    /// returns and is released by closing the stream.
    static Stream<JSONObject> events(String sessionId) {
        var request = request("sessions/%s/events/stream".formatted(sessionId))
                .header("accept", "text/event-stream")
                .build();
        var response = send(request, BodyHandlers.ofLines());
        if (isFailure(response)) {
            throw failure(response, response.body().collect(Collectors.joining("\n")));
        }
        return response.body()
                .filter(line -> line.startsWith(DATA))
                .map(line -> line.substring(DATA.length()))
                .map(JSONObject::new);
    }

    static HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create("%s/v1/%s".formatted(BASE_URL, path)))
                .header("x-api-key", apiKey())
                .header("anthropic-version", API_VERSION)
                .header("anthropic-beta", BETA);
    }

    static String apiKey() {
        return Optional.ofNullable(System.getenv("ANTHROPIC_API_KEY"))
                .orElseThrow(() -> new IllegalStateException("environment variable ANTHROPIC_API_KEY is not set"));
    }

    static <T> HttpResponse<T> send(HttpRequest request, HttpResponse.BodyHandler<T> handler) {
        try {
            return CLIENT.send(request, handler);
        } catch (IOException e) {
            throw new UncheckedIOException("cannot reach " + request.uri(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted while calling " + request.uri(), e);
        }
    }

    static boolean isFailure(HttpResponse<?> response) {
        return response.statusCode() >= 300;
    }

    static IllegalStateException failure(HttpResponse<?> response, String body) {
        return new IllegalStateException("%s %s failed with %d: %s".formatted(
                response.request().method(), response.uri(), response.statusCode(), body));
    }
}
