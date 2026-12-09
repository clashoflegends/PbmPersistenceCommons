package persistenceCommons;

import java.io.FileNotFoundException;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;

/** A missing input file, reported once by the operation's UI or other caller. */
public final class MissingFileException extends PersistenceException {
    private static final long serialVersionUID = 1L;

    public MissingFileException(String message, FileNotFoundException cause) {
        super(message, cause, false);
    }

    /** Invalid or inaccessible paths are not evidence that the file is absent. */
    public static boolean isDefinitelyMissing(File file) {
        try {
            return Files.notExists(file.toPath());
        } catch (InvalidPathException | SecurityException ex) {
            return false;
        }
    }
}
