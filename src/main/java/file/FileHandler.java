package file;

import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Optional;

public class FileHandler {

    private final String directoryName;

    public FileHandler(final String directoryName) {

        this.directoryName = directoryName;
    }

    public Optional<String> getFileContentsIfExists(final String filename) {

        final var pathToFile = Paths.get(directoryName, filename);
        try {
            if (Files.notExists(pathToFile)) {
                return Optional.empty();
            }
            return Optional.of(Files.readAllLines(pathToFile).getFirst());
        } catch (IOException e) {
            System.out.println("Error reading file: " + pathToFile);
            throw new RuntimeException(e);
        }
    }

    public void createFile(final String filename, final byte[] body) {

        final var pathToFile = Paths.get(directoryName, filename);
        try {
            Files.write(pathToFile, body);
        } catch (IOException e) {
            System.out.println("Error writing file: " + pathToFile);
            throw new RuntimeException(e);
        }
    }
}
