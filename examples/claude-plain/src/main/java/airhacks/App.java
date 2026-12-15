package airhacks;

import java.util.List;
import airhacks.claudeplain.greetings.boundary.Greeter;

public interface App {

    static void main(String... args) {
        Greeter.greet(List.of(args));
    }

}
