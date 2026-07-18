package service;

import crypto.CryptoUtils;
import exception.CryptoAppException;
import utility.InputValidator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Handles reading a source file from disk, running it through
 * CryptoUtils, and writing the result to a destination file.
 *
 * Writes go to a temporary sibling file first and are only moved
 * into place on success, so a crash or wrong password never leaves
 * behind a half-written output file.
 */
public final class FileEncryptionService {

    public FileEncryptionService() {
    }

    public Path encryptFile(Path inputFile, Path outputFile, char[] password) throws CryptoAppException {
        InputValidator.validateFileForRead(inputFile);
        InputValidator.validateOutputPath(outputFile);
        InputValidator.validatePassword(password);

        byte[] plainBytes = readAllBytes(inputFile);
        byte[] packed = CryptoUtils.encryptBytes(plainBytes, password);
        writeAllBytesAtomic(outputFile, packed);
        return outputFile;
    }

    public Path decryptFile(Path inputFile, Path outputFile, char[] password) throws CryptoAppException {
        InputValidator.validateFileForRead(inputFile);
        InputValidator.validateOutputPath(outputFile);
        InputValidator.validatePassword(password);

        byte[] packed = readAllBytes(inputFile);
        byte[] plainBytes = CryptoUtils.decryptBytes(packed, password);
        writeAllBytesAtomic(outputFile, plainBytes);
        return outputFile;
    }

    private byte[] readAllBytes(Path path) throws CryptoAppException {
        try {
            return Files.readAllBytes(path);
        } catch (IOException e) {
            throw new CryptoAppException("Could not read file: " + path, e);
        }
    }

    private void writeAllBytesAtomic(Path destination, byte[] data) throws CryptoAppException {
        Path tmp = destination.resolveSibling(destination.getFileName().toString() + ".tmp");
        try {
            Files.write(tmp, data);
            Files.move(tmp, destination, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new CryptoAppException("Could not write output file: " + destination, e);
        } finally {
            try {
                Files.deleteIfExists(tmp);
            } catch (IOException ignored) {
                // best effort cleanup
            }
        }
    }
}
