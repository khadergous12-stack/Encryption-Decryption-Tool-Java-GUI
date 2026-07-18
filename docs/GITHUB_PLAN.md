# GitHub Strategy & Proof-of-Work Plan

## Repository setup
- **Name:** `Encryption-Decryption-Tool-Java-GUI`
- **Description:** "Java Swing desktop app for encrypting and decrypting text and files with a password, using AES-GCM and PBKDF2 key derivation."
- **Tags/topics:** `java`, `swing`, `aes-gcm`, `cryptography`, `desktop-app`, `security`, `pbkdf2`, `gui`
- **.gitignore:** already included — excludes compiled classes, IDE files, and generated encrypted/decrypted test output
- Never commit real passwords, private keys, or confidential files — use `sample_files/` only

## Day-wise commit plan

| Day | Focus | Files to commit | Suggested commit message |
|---|---|---|---|
| 1 | Project setup & folder structure | `.gitignore`, empty package folders | `chore: initial project structure and gitignore` |
| 2 | Validation & exceptions | `exception/CryptoAppException.java`, `utility/InputValidator.java` | `feat: add custom exception and input validation` |
| 3 | Crypto core | `crypto/CryptoUtils.java` | `feat: implement AES-GCM encryption with PBKDF2 key derivation` |
| 4 | File service | `service/FileEncryptionService.java` | `feat: add file encryption/decryption service with atomic writes` |
| 5 | GUI | `gui/MainWindow.java`, `main/Main.java` | `feat: build Swing GUI for text and file encryption` |
| 6 | Testing & fixes | any bug-fix commits, sample files | `test: verify text/file round trip, wrong password, tamper detection` |
| 7 | Documentation | `README.md`, `docs/` | `docs: add README, interview prep, and GitHub plan` |
| 8 | Screenshots & final polish | `screenshots/` | `docs: add GUI screenshots` |

## Screenshot checklist
- Project folder structure
- GUI home screen (empty state)
- Plaintext entered, before encrypting
- Ciphertext output after encrypting
- Successful decryption restoring original text
- Wrong-password error dialog
- File chooser during file encryption
- Encrypted `.enc` file shown in a file explorer
- Decrypted `.dec` file matching the original
- README preview on GitHub
