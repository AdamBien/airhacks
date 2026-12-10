package airhacks;

import java.util.List;

import airhacks.hubtime.boundary.Hubtimes;

public interface App {

    static void main(String... args) {
        Hubtimes.showHubtimes(List.of(args));
    }

}
