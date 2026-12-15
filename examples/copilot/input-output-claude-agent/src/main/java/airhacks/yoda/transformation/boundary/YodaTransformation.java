package airhacks.yoda.transformation.boundary;

import module java.base;
import airhacks.yoda.transformation.control.YodaAgent;
import airhacks.yoda.transformation.entity.Files2Transform;

public interface YodaTransformation {

    int USAGE_ERROR = 2;

    String USAGE = """
            usage: java -jar input-output-claude-agent.jar [input] [output]

              input   text file to transform, default: input.txt
              output  file receiving the result, default: yoda.txt

            Both files are relative to the current directory.
            """;

    static void transform(String... args) {
        if (isHelpRequested(args)) {
            IO.println(USAGE);
            return;
        }
        if (args.length > 2) {
            IO.println(USAGE);
            System.exit(USAGE_ERROR);
        }
        YodaAgent.transform(Path.of("."), files(args));
    }

    static boolean isHelpRequested(String... args) {
        return Stream.of(args).anyMatch(Set.of("-h", "--help")::contains);
    }

    static Files2Transform files(String... args) {
        return switch (args.length) {
            case 0 -> Files2Transform.defaults();
            case 1 -> Files2Transform.defaults().withInput(args[0]);
            default -> new Files2Transform(args[0], args[1]);
        };
    }
}
