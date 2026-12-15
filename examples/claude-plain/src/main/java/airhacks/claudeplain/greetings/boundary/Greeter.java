package airhacks.claudeplain.greetings.boundary;

import java.io.UncheckedIOException;
import java.net.URI;
import java.util.List;
import java.util.Map;
import airhacks.claudeplain.greetings.control.Claude;
import airhacks.claudeplain.greetings.control.Log;
import airhacks.claudeplain.greetings.entity.Reply;

public interface Greeter {

    String version = "2026-12-15.1";
    String DEFAULT_GREETING = "Hello, Claude!";
    String API_KEY = "ANTHROPIC_API_KEY";
    String BASE_URL = "ANTHROPIC_BASE_URL";
    int SUCCESS = 0;
    int FAILURE = 1;
    String USAGE = """
            Says hello to Claude and prints the answer.

            usage: claude-plain [greeting...]

              greeting     what to say, defaults to "%s"
              -h, --help   this text
              --version    the version

            environment:
              %s    required, the API key
              %s   optional, overrides https://api.anthropic.com
            """.formatted(DEFAULT_GREETING, API_KEY, BASE_URL);

    static void greet(List<String> args) {
        var exitCode = greet(args, System.getenv());
        if (exitCode != SUCCESS) {
            System.exit(exitCode);
        }
    }

    static int greet(List<String> args, Map<String, String> environment) {
        if (args.contains("-h") || args.contains("--help")) {
            IO.println(USAGE);
            return SUCCESS;
        }
        if (args.contains("--version")) {
            IO.println(version);
            return SUCCESS;
        }
        var apiKey = environment.getOrDefault(API_KEY, "");
        if (apiKey.isBlank()) {
            Log.error("%s is not set. Create a key at https://platform.claude.com and export it.".formatted(API_KEY));
            return FAILURE;
        }
        var greeting = args.isEmpty() ? DEFAULT_GREETING : String.join(" ", args);
        Log.prompt("you ▸ " + greeting);
        try {
            var reply = Claude.say(baseUri(environment), apiKey, greeting);
            render(reply);
            return reply.isRefusal() ? FAILURE : SUCCESS;
        } catch (IllegalArgumentException | IllegalStateException | UncheckedIOException e) {
            Log.error("Claude did not answer: " + e.getMessage());
            return FAILURE;
        }
    }

    static URI baseUri(Map<String, String> environment) {
        var configured = environment.get(BASE_URL);
        return configured == null ? Claude.DEFAULT_BASE_URI : URI.create(configured);
    }

    static void render(Reply reply) {
        if (reply.isRefusal()) {
            Log.warning("Claude declined to answer.");
        }
        if (!reply.text().isBlank()) {
            Log.response("claude ◂ " + reply.text());
        }
        Log.metric(reply.usage());
    }
}
