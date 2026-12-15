import module jdk.httpserver;
import airhacks.claudeplain.greetings.boundary.Greeter;

void main() throws IOException {
    var withoutKey = Greeter.greet(List.of(), Map.of());
    assert withoutKey == 1 : "expected exit code 1 without an API key but got " + withoutKey;

    var help = Greeter.greet(List.of("--help"), Map.of());
    assert help == 0 : "expected exit code 0 for --help but got " + help;

    var server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
    server.createContext("/v1/messages", exchange -> answer(exchange, 200, MESSAGE));
    server.start();
    var port = server.getAddress().getPort();
    try {
        var greeted = Greeter.greet(List.of("Hi", "Claude"), environment(port));
        assert greeted == 0 : "expected exit code 0 for an answered greeting but got " + greeted;
    } finally {
        server.stop(0);
    }

    var unreachable = Greeter.greet(List.of(), environment(port));
    assert unreachable == 1 : "expected exit code 1 for an unreachable API but got " + unreachable;
}

Map<String, String> environment(int port) {
    return Map.of(
            "ANTHROPIC_API_KEY", "test-key",
            "ANTHROPIC_BASE_URL", "http://localhost:" + port);
}

void answer(HttpExchange exchange, int status, String body) throws IOException {
    exchange.getRequestBody().readAllBytes();
    var response = body.getBytes(StandardCharsets.UTF_8);
    exchange.sendResponseHeaders(status, response.length);
    try (var out = exchange.getResponseBody()) {
        out.write(response);
    }
}

static String MESSAGE = """
        {
          "id": "msg_1", "type": "message", "role": "assistant", "model": "claude-opus-5-5",
          "content": [{"type": "text", "text": "Hello! Great to hear from you."}],
          "stop_reason": "end_turn",
          "usage": {"input_tokens": 10, "output_tokens": 9}
        }
        """;
