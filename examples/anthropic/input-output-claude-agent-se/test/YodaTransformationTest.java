import airhacks.yoda.transformation.boundary.YodaTransformation;
import airhacks.yoda.transformation.entity.Files2Transform;

void main() {
    missingArgumentsFallBackToDefaults(new Files2Transform("input.txt", "yoda.txt"));
    missingArgumentsFallBackToDefaults(new Files2Transform("a.txt", "yoda.txt"), "a.txt");
    missingArgumentsFallBackToDefaults(new Files2Transform("a.txt", "b.txt"), "a.txt", "b.txt");
}

void missingArgumentsFallBackToDefaults(Files2Transform expected, String... args) {
    var actual = YodaTransformation.files(args);
    assert expected.equals(actual) : "expected %s but got %s".formatted(expected, actual);
}
