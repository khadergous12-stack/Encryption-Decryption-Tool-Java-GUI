package crypto;

import exception.CryptoAppException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * All cryptography for the project lives in this one class so it can
 * be read, reviewed, and unit tested independently of the GUI.
 *
 * Algorithm choices (educational, but production-sound):
 *   - Key derivation : PBKDF2WithHmacSHA256, 120,000 iterations, 16-byte random salt, 256-bit key
 *   - Encryption      : AES/GCM/NoPadding (authenticated encryption), 12-byte random IV, 128-bit tag
 *
 * Output "package" format (what gets Base64-encoded for text, or written
 * directly as bytes for files):
 *
 *   [ "ENCR" (4 bytes) ][ version (1 byte) ][ saltLen (1 byte) ][ ivLen (1 byte) ]
 *   [ salt (saltLen bytes) ][ iv (ivLen bytes) ][ AES-GCM ciphertext + 16-byte tag ]
 *
 * No password or key is ever written to this package -- only the random
 * salt and IV needed to re-derive the same key and re-run the cipher.
 */
public final class CryptoUtils {

    private static final byte[] MAGIC = {'E', 'N', 'C', 'R'};
    private static final byte VERSION = 1;

    private static final int SALT_LEN_BYTES = 16;
    private static final int IV_LEN_BYTES = 12;
    private static final int GCM_TAG_BITS = 128;
    private static final int PBKDF2_ITERATIONS = 120_000;
    private static final int AES_KEY_BITS = 256;

    private static final SecureRandom RNG = new SecureRandom();

    private CryptoUtils() {
        // utility class, no instances
    }

    // ---------------------------------------------------------------
    // Key derivation
    // ---------------------------------------------------------------

    /** Derives a 256-bit AES key from a password + salt using PBKDF2-HMAC-SHA256. */
    public static SecretKey deriveKey(char[] password, byte[] salt) throws CryptoAppException {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, PBKDF2_ITERATIONS, AES_KEY_BITS);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] keyBytes = factory.generateSecret(spec).getEncoded();
            SecretKey key = new SecretKeySpec(keyBytes, "AES");
            Arrays.fill(keyBytes, (byte) 0);
            spec.clearPassword();
            return key;
        } catch (GeneralSecurityException e) {
            throw new CryptoAppException("Could not derive encryption key.", e);
        }
    }

    // ---------------------------------------------------------------
    // Raw byte-array encrypt / decrypt (used directly by file encryption)
    // ---------------------------------------------------------------

    /** Encrypts arbitrary bytes with a fresh random salt + IV and returns the packaged blob. */
    public static byte[] encryptBytes(byte[] plaintext, char[] password) throws CryptoAppException {
        byte[] salt = new byte[SALT_LEN_BYTES];
        byte[] iv = new byte[IV_LEN_BYTES];
        RNG.nextBytes(salt);
        RNG.nextBytes(iv);

        SecretKey key = deriveKey(password, salt);
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS, iv));
            byte[] cipherBytes = cipher.doFinal(plaintext);

            ByteBuffer buf = ByteBuffer.allocate(4 + 1 + 1 + 1 + salt.length + iv.length + cipherBytes.length);
            buf.put(MAGIC);
            buf.put(VERSION);
            buf.put((byte) salt.length);
            buf.put((byte) iv.length);
            buf.put(salt);
            buf.put(iv);
            buf.put(cipherBytes);
            return buf.array();
        } catch (GeneralSecurityException e) {
            throw new CryptoAppException("Encryption failed.", e);
        }
    }

    /** Decrypts a packaged blob produced by {@link #encryptBytes}. Fails loudly on wrong password or tampering. */
    public static byte[] decryptBytes(byte[] packed, char[] password) throws CryptoAppException {
        if (packed == null || packed.length < 4 + 1 + 1 + 1) {
            throw new CryptoAppException("Encrypted data is too short or corrupted.");
        }
        try {
            ByteBuffer buf = ByteBuffer.wrap(packed);
            byte[] magic = new byte[4];
            buf.get(magic);
            if (!Arrays.equals(magic, MAGIC)) {
                throw new CryptoAppException("This does not look like data produced by this tool.");
            }
            byte version = buf.get();
            if (version != VERSION) {
                throw new CryptoAppException("Unsupported data format version: " + version);
            }
            int saltLen = Byte.toUnsignedInt(buf.get());
            int ivLen = Byte.toUnsignedInt(buf.get());
            if (saltLen <= 0 || ivLen <= 0 || buf.remaining() < saltLen + ivLen) {
                throw new CryptoAppException("Encrypted data is corrupted (bad header).");
            }
            byte[] salt = new byte[saltLen];
            buf.get(salt);
            byte[] iv = new byte[ivLen];
            buf.get(iv);
            byte[] cipherBytes = new byte[buf.remaining()];
            buf.get(cipherBytes);

            SecretKey key = deriveKey(password, salt);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS, iv));
            return cipher.doFinal(cipherBytes);
        } catch (AEADBadTagException e) {
            // Wrong password OR tampered/corrupted ciphertext -- GCM cannot tell these apart,
            // and for security we should not tell an attacker which one it was either.
            throw new CryptoAppException("Decryption failed: wrong password or corrupted data.", e);
        } catch (GeneralSecurityException e) {
            throw new CryptoAppException("Decryption failed.", e);
        }
    }

    // ---------------------------------------------------------------
    // Text convenience wrappers (Base64 in/out so results are copy-paste friendly)
    // ---------------------------------------------------------------

    public static String encryptText(String plaintext, char[] password) throws CryptoAppException {
        byte[] packed = encryptBytes(plaintext.getBytes(StandardCharsets.UTF_8), password);
        return Base64.getEncoder().encodeToString(packed);
    }

    public static String decryptText(String base64Ciphertext, char[] password) throws CryptoAppException {
        byte[] packed;
        try {
            packed = Base64.getDecoder().decode(base64Ciphertext.trim());
        } catch (IllegalArgumentException e) {
            throw new CryptoAppException("Input is not valid Base64 text.", e);
        }
        byte[] plain = decryptBytes(packed, password);
        String result = new String(plain, StandardCharsets.UTF_8);
        Arrays.fill(plain, (byte) 0);
        return result;
    }
}
