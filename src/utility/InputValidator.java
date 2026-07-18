package utility;

import exception.CryptoAppException;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Centralised input validation so the GUI and service classes never
 * have to guess whether text, a password, or a file path is safe
 * to use. Every method throws a CryptoAppException with a message
 * that is safe to show directly to the user.
 */
public final class InputValidator {

    private InputValidator() {
        // utility class, no instances
    }

    public static void validateText(String text, String fieldLabel) throws CryptoAppException {
        if (text == null || text.isEmpty()) {
            throw new CryptoAppException(fieldLabel + " cannot be empty.");
        }
    }

    public static void validatePassword(char[] password) throws CryptoAppException {
        if (password == null || password.length == 0) {
            throw new CryptoAppException("Password cannot be empty.");
        }
        if (password.length < 6) {
            throw new CryptoAppException("Password should be at least 6 characters for this demo tool.");
        }
    }

    public static void validateFileForRead(Path path) throws CryptoAppException {
        if (path == null) {
            throw new CryptoAppException("No file was selected.");
        }
        if (!Files.exists(path)) {
            throw new CryptoAppException("Selected file does not exist: " + path);
        }
        if (!Files.isReadable(path)) {
            throw new CryptoAppException("Selected file cannot be read: " + path);
        }
        if (Files.isDirectory(path)) {
            throw new CryptoAppException("Please select a file, not a folder.");
        }
    }

    public static void validateOutputPath(Path path) throws CryptoAppException {
        if (path == null) {
            throw new CryptoAppException("No output location was chosen.");
        }
        Path parent = path.toAbsolutePath().getParent();
        if (parent == null || !Files.isDirectory(parent)) {
            throw new CryptoAppException("Output folder does not exist: " + parent);
        }
    }
}
