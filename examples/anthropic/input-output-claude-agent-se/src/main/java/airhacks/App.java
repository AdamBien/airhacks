package airhacks;

import airhacks.yoda.transformation.boundary.YodaTransformation;

/// @author airhacks.com
interface App {

    String version = "2026-12-14.2";

    static void main(String... args) {
        YodaTransformation.transform(args);
    }
}
