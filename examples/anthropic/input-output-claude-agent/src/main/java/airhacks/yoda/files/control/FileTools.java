package airhacks.yoda.files.control;

import module java.base;

public interface FileTools {

    String READ_TEXT_FILE = "read_text_file";
    String WRITE_TEXT_FILE = "write_text_file";

    static String readTextFile(Path workingDirectory, String path) {
        try {
            return Files.readString(resolve(workingDirectory, path));
        } catch (IOException e) {
            throw new UncheckedIOException("cannot read " + path, e);
        }
    }

    static String writeTextFile(Path workingDirectory, String path, String content) {
        var file = resolve(workingDirectory, path);
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, content);
        } catch (IOException e) {
            throw new UncheckedIOException("cannot write " + path, e);
        }
        return "wrote %d characters to %s".formatted(content.length(), path);
    }

    static Path resolve(Path workingDirectory, String path) {
        var root = workingDirectory.toAbsolutePath().normalize();
        var file = root.resolve(path).normalize();
        if (isOutside(root, file)) {
            throw new IllegalArgumentException(path + " is not a file inside of the working directory");
        }
        return file;
    }

    static boolean isOutside(Path root, Path file) {
        return file.equals(root) || !file.startsWith(root);
    }
}
