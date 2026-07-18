package exception;

/**
 * Application-level checked exception used to wrap and re-surface
 * any error that happens during validation, key derivation,
 * encryption, decryption, or file handling.
 *
 * Keeping a single custom exception type lets the GUI layer catch
 * one thing and show a clean, user-friendly message instead of
 * leaking raw stack traces or low-level crypto exception text.
 */
public class CryptoAppException extends Exception {

    public CryptoAppException(String message) {
        super(message);
    }

    public CryptoAppException(String message, Throwable cause) {
        super(message, cause);
    }
}
