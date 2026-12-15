package airhacks.claudeplain.greetings.control;

import java.io.PrintStream;

/// Copied from zcl, https://github.com/AdamBien/zcl — zero-dependency colour logger by Adam Bien, trimmed to the levels this application uses.
public enum Log {

    ERROR(Color.RED, System.err),
    PROMPT(Color.CYAN, System.out),
    RESPONSE(Color.GREEN, System.out),
    METRIC(Color.VIOLET, System.out),
    WARNING(Color.YELLOW, System.out);

    private PrintStream out;

    enum Color {
        YELLOW("\033[38;2;181;137;0m"),       // Solarized Yellow #b58900
        RED("\033[38;2;220;50;47m"),          // Solarized Red #dc322f
        VIOLET("\033[38;2;108;113;196m"),     // Solarized Violet #6c71c4
        CYAN("\033[38;2;42;161;152m"),        // Solarized Cyan #2aa198
        GREEN("\033[38;2;133;153;0m");

        String code;

        Color(String code) {
            this.code = code;
        }
    }

    private final String value;
    private final static String RESET = "\u001B[0m";

    private Log(Color color, PrintStream out) {
        this.value = (color.code + "%s" + RESET);
        this.out = out;
    }

    String formatted(String raw) {
        return this.value.formatted(raw);
    }

    void out(String message) {
        var colored = formatted(message);
        this.out.println(colored);
    }

    public static void error(String message) {
        Log.ERROR.out(message);
    }

    public static void prompt(String message) {
        Log.PROMPT.out(message);
    }

    public static void response(String message) {
        Log.RESPONSE.out(message);
    }

    public static void metric(String message) {
        Log.METRIC.out(message);
    }

    public static void warning(String message) {
        Log.WARNING.out(message);
    }
}
