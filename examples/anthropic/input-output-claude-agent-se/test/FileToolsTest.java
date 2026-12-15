import airhacks.yoda.files.control.FileTools;

void main() throws IOException {
    var workingDirectory = Files.createTempDirectory("yoda");

    var confirmation = FileTools.writeTextFile(workingDirectory, "nested/yoda.txt", "Strong with Java, you are.");
    assert "wrote 26 characters to nested/yoda.txt".equals(confirmation) : "unexpected confirmation: " + confirmation;

    var content = FileTools.readTextFile(workingDirectory, "nested/yoda.txt");
    assert "Strong with Java, you are.".equals(content) : "unexpected content: " + content;

    Stream.of("../secret.txt", "/etc/passwd", "nested/../../secret.txt", ".")
            .forEach(path -> rejectsPathOutsideOfWorkingDirectory(workingDirectory, path));
}

void rejectsPathOutsideOfWorkingDirectory(Path workingDirectory, String path) {
    rejects(() -> FileTools.readTextFile(workingDirectory, path), "read of " + path);
    rejects(() -> FileTools.writeTextFile(workingDirectory, path, "x"), "write to " + path);
}

void rejects(Runnable access, String description) {
    try {
        access.run();
    } catch (IllegalArgumentException _) {
        return;
    }
    throw new AssertionError(description + " was not rejected");
}
