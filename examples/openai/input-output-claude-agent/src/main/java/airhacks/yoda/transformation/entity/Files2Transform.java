package airhacks.yoda.transformation.entity;

public record Files2Transform(String input, String output) {

    public static Files2Transform defaults() {
        return new Files2Transform("input.txt", "yoda.txt");
    }

    public Files2Transform withInput(String input) {
        return new Files2Transform(input, this.output);
    }

    public String asInstruction() {
        return "Read the file '%s', transform its text and write the result to '%s'."
                .formatted(this.input, this.output);
    }
}
