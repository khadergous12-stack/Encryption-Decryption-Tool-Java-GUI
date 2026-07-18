# Encryption Decryption Tool (Java GUI)

A desktop Java application with a Swing GUI that lets a user encrypt and
decrypt **text** and **files** using a password, built on modern,
industry-standard cryptography: **AES-GCM** authenticated encryption with
a **PBKDF2-HMAC-SHA256** password-derived key.

> Educational / defensive project. Built for learning applied
> cryptography, Java GUI development, and secure coding practices —
> not a replacement for a vetted, audited security product.

---

## 1. Overview

| | |
|---|---|
| **Problem it solves** | Sharing or storing sensitive text/files safely using nothing but a password. |
| **Core idea** | Turn readable **plaintext** into unreadable **ciphertext** with a key derived from a password, and reverse that with the correct password. |
| **Why it matters** | Data privacy is a baseline requirement in almost every software role — secure messaging, banking, password managers, cloud storage, and healthcare systems all rely on the same primitives used here. |

**Simple explanation:** you type a message and a password, click
*Encrypt*, and get back scrambled text that only someone with the same
password can turn back into your original message. Files work the same
way — pick a file, encrypt it, and a new `.enc` file is created.

**Technical explanation:** the password is run through PBKDF2 (a slow,
salted hashing algorithm) to produce a 256-bit AES key. That key is used
with AES in GCM mode, which both encrypts the data **and** attaches an
authentication tag, so any tampering or wrong-password attempt is
detected and rejected rather than silently producing garbage output.

### Workflow

```
User enters text or selects a file
        |
Provides a password
        |
PBKDF2-HMAC-SHA256 derives a 256-bit AES key (random salt)
        |
AES-GCM encrypts the data (random IV, 128-bit auth tag)
        |
Ciphertext (Base64 text) or encrypted file (.enc) is produced
        |
User provides the correct password to decrypt
        |
AES-GCM verifies the tag and restores the original data
   (wrong password / tampered data => clear error, never silent corruption)
```

---

## 2. Industry Relevance

The same building blocks (password-based key derivation + authenticated
encryption) show up in:

- Secure messaging apps (end-to-end encrypted chat)
- Banking and fintech software (data at rest / in transit)
- Password managers (vault encryption)
- Cloud storage providers (client-side encryption)
- Healthcare systems (PHI protection, HIPAA-adjacent tooling)
- Enterprise file-sharing and DevOps secrets handling

**Why Java, even in an AI-driven era:** Java remains dominant in
enterprise, financial, and backend systems; it ships with a mature,
audited cryptography API (`javax.crypto`) out of the box; it integrates
cleanly with cloud services, databases, and AI/ML pipelines; and every
AI-powered application still needs a boring, reliable way to store and
move data securely — which is exactly what this project demonstrates.

---

## 3. Tech Stack

This build uses **Option B → hardened toward Option C**:

- Java 17+ (standard library only, no external dependencies)
- Java Swing for the GUI
- `javax.crypto` — AES-GCM authenticated encryption
- PBKDF2-HMAC-SHA256 password-based key derivation
- `java.util.Base64` for copy-paste-friendly text ciphertext
- `java.nio.file` for safe file I/O

| Option | Description | Included here? |
|---|---|---|
| A — Easy | Caesar cipher, text-only | ❌ (mentioned for learning contrast only, **not** used for real secrecy) |
| B — Recommended | AES, password input, text + file, save/copy, error handling | ✅ |
| C — Advanced | AES-GCM, PBKDF2, file encryption, safe metadata handling | ✅ (drag-and-drop and activity log omitted as optional extensions) |

---

## 4. Java & Security Concepts Used

- **OOP**: classes/objects, encapsulation, package-by-responsibility design
- **Swing**: `JFrame`, `JTextArea`, `JPasswordField`, `JButton`,
  `JFileChooser`, `SwingWorker`, `ActionListener`
- **Exception handling**: a custom checked `CryptoAppException` keeps
  error messages clean and user-facing
- **File handling**: `java.nio.file`, atomic write-then-move to avoid
  half-written output files
- **Cryptography**: `Cipher`, `SecretKey`, `SecretKeyFactory`,
  `PBEKeySpec`, `GCMParameterSpec`, `SecureRandom`
- **Encoding**: Base64 for human-shareable ciphertext (Base64 is *not*
  encryption — it's just a way to represent binary bytes as text)
- **Input validation**: empty text/password checks, file existence checks

---

## 5. Architecture

```
Input Module            Processing Module              Output Module
------------            ------------------              -------------
plaintext / ciphertext  validate input                  encrypted text
password                derive key (PBKDF2)              decrypted text
selected file           generate random salt + IV        encrypted file (.enc)
                         AES-GCM encrypt / decrypt        decrypted file (.dec)
                         Base64 encode/decode (text)      success / error message
                         read/write file bytes
```

**Package layout mirrors this architecture:**

```
Encryption-Decryption-Tool-Java-GUI/
├── src/
│   ├── gui/        MainWindow.java        -> Swing UI, event wiring only
│   │               ActivityLogPanel.java  -> session activity dashboard tab
│   ├── crypto/     CryptoUtils.java       -> PBKDF2 key derivation + AES-GCM
│   ├── service/    FileEncryptionService.java -> file read/encrypt/decrypt/write
│   ├── utility/    InputValidator.java    -> shared validation helpers
│   ├── exception/  CryptoAppException.java -> one clean exception type
│   └── main/       Main.java              -> application entry point
├── sample_files/    sample.txt to test with (never real secrets)
├── encrypted_files/ suggested output location for demo .enc files
├── decrypted_files/ suggested output location for demo .dec files
├── outputs/         misc generated artifacts (screenshots, logs, etc.)
├── screenshots/     GUI screenshots for the README / proof-of-work
├── docs/            extra notes if needed
├── README.md
└── .gitignore
```

**Encrypted output format** (used for both text and files):

```
["ENCR"][version:1][saltLen:1][ivLen:1][salt][iv][AES-GCM ciphertext + 16-byte tag]
```

No password or derived key is ever stored — only the random salt and IV
needed to redo the key derivation on decrypt.

---

## 6. Features

**Implemented:**
- Encrypt / decrypt free-form text (Base64 output, copy-paste friendly)
- Encrypt / decrypt whole files via `JFileChooser`
- Password field with show/hide toggle
- Copy-output and clear buttons
- Empty-input and empty-password validation
- Clear, non-crashing error on wrong password or corrupted/tampered data
- Background file operations (`SwingWorker`) so large files never freeze the UI
- Atomic file writes — no partial `.enc`/`.dec` files left behind on failure
- **Activity Dashboard tab** — a session log table (time, action, type,
  detail, success/failure) with a running success/failure count, so you
  can see a history of everything the app has done. It **never** records
  passwords, plaintext, or ciphertext — only operation metadata — and
  resets when the app closes. A "Clear Log" button wipes it manually.

**Good next steps (optional, listed under Future Improvements):**
Caesar-cipher "learning mode", drag-and-drop file selection, dark theme,
password-strength meter, packaged executable JAR, JavaFX rewrite,
persisting the activity log to a local file across sessions.

---

## 7. How to Run

### Command line

```bash
cd Encryption-Decryption-Tool-Java-GUI
javac -d out $(find src -name "*.java")
java -cp out main.Main
```

### IntelliJ IDEA
1. Open the project folder (`File → Open`).
2. Mark `src` as *Sources Root* if it isn't already.
3. Set the Project SDK to Java 17+.
4. Run `main.Main`.

### Eclipse
1. `File → New → Java Project`, uncheck "use default location", point at this folder.
2. Ensure `src` is on the build path with the `gui`, `crypto`, `service`,
   `utility`, `exception`, `main` packages showing under it.
3. Right-click `Main.java` → `Run As → Java Application`.

---

## 8. Manual Test Plan

| Test | Steps | Expected Result |
|---|---|---|
| Text round trip | Encrypt sample text, copy output, paste into input, decrypt with same password | Original text restored exactly |
| Wrong password | Encrypt with password A, attempt decrypt with password B | Clear "wrong password or corrupted data" error, no plaintext shown |
| Empty text | Click Encrypt/Decrypt with empty input | Validation error, no crash |
| Empty password | Click Encrypt/Decrypt with empty password field | Validation error, no crash |
| Unicode / emoji text | Encrypt text containing non-ASCII characters | Round trip restores identical text |
| File round trip | Encrypt `sample_files/sample.txt`, then decrypt the resulting `.enc` | `.dec` file byte-for-byte matches original |
| Corrupted file | Flip a byte in a `.enc` file, attempt decrypt | Authentication failure error, no output written |
| Large file | Encrypt/decrypt a multi-MB file | UI stays responsive (background worker), round trip succeeds |

This has been verified with an automated smoke test covering the text
round trip, wrong-password rejection, file round trip, and tamper
detection — all passed during development.

---

## 9. Security Notes & Limitations

- This is an **educational** project; it has not been independently
  security-audited. Don't use it to protect anything genuinely
  high-stakes.
- Security depends entirely on password strength — a weak password can
  still be brute-forced even with strong AES-GCM + PBKDF2 underneath.
- Passwords are cleared from `char[]` arrays after use, but Java cannot
  guarantee secrets are fully scrubbed from memory (e.g. JIT copies, GC).
- No key file, hardware key storage, or password manager integration —
  the password itself is the only secret.
- Never commit real passwords, private keys, or confidential files to
  this repository. Use `sample_files/` for demos only.

---

## 10. Future Improvements

- AES-GCM streaming for very large files instead of loading them fully into memory
- Drag-and-drop file selection
- Password-strength indicator
- Packaged executable JAR / native installer
- JavaFX version with a modern theme
- Optional digital signatures for authenticity beyond confidentiality

---

## 11. Learning Outcomes

Building this project covers: Java Swing GUI development, event-driven
programming, the `javax.crypto` API, safe password-based key derivation,
authenticated encryption vs. plain encryption, safe file I/O, custom
exception design, and writing GUI apps that fail safely instead of
silently producing wrong output.

---

## 12. Author

Built as a Java course / portfolio project demonstrating applied
cryptography and desktop GUI development skills for Java Developer,
Software Engineer, and Cybersecurity-adjacent roles.
#   E n c r y p t i o n - D e c r y p t i o n - T o o l - J a v a - G U I  
 #   E n c r y p t i o n - D e c r y p t i o n - T o o l - J a v a - G U I  
 