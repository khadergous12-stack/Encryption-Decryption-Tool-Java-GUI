# 🔐 Encryption Decryption Tool — Java GUI

![Java](https://img.shields.io/badge/Java-17%2B-orange?style=flat-square&logo=openjdk)
![Swing](https://img.shields.io/badge/GUI-Java%20Swing-blue?style=flat-square)
![AES--GCM](https://img.shields.io/badge/Encryption-AES--GCM-green?style=flat-square)
![PBKDF2](https://img.shields.io/badge/Key%20Derivation-PBKDF2--HMAC--SHA256-informational?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-lightgrey?style=flat-square)
![Status](https://img.shields.io/badge/Status-Complete-success?style=flat-square)

A desktop **Java Swing application** that encrypts and decrypts both **text**
and **files** using a password, built entirely on industry-standard
cryptography — **AES-256-GCM authenticated encryption** with a
**PBKDF2-HMAC-SHA256** password-derived key.

Built as a portfolio project to demonstrate applied cryptography, secure
Java development, and GUI engineering skills relevant to **Java Developer**,
**Software Engineer**, and **Cybersecurity / Application Security** roles.

> 🎓 Educational / defensive-security project — demonstrates secure design
> patterns and is not a substitute for an independently audited security
> product.

---

## 📌 Table of Contents

- [Overview](#-overview)
- [Why This Project Matters](#-why-this-project-matters)
- [Tech Stack](#-tech-stack)
- [Architecture](#-architecture)
- [Features](#-features)
- [Screenshots](#-screenshots)
- [How to Run](#-how-to-run)
- [Testing](#-testing)
- [Security Design Notes](#-security-design-notes)
- [Skills Demonstrated](#-skills-demonstrated)
- [Future Improvements](#-future-improvements)
- [Author](#-author)

---

## 📖 Overview

| | |
|---|---|
| **Problem it solves** | Safely encrypt and share sensitive text or files using nothing but a password — no server, account, or cloud dependency required. |
| **Core idea** | Convert readable **plaintext** into unreadable **ciphertext** with a key derived from a password, and reverse it only with the correct password. |
| **Why it matters** | Data privacy is a baseline requirement across nearly every software role — secure messaging, banking, password managers, cloud storage, and healthcare systems all rely on the same cryptographic primitives implemented here. |

**In plain terms:** type a message and a password, click *Encrypt*, and get
back scrambled text that only someone with the same password can restore.
Files work the same way — select a file, encrypt it, and a new `.enc` file
is created alongside it.

**Technically:** the password is passed through PBKDF2 (a slow, salted
key-derivation function) to produce a 256-bit AES key. That key drives
AES in **GCM mode**, which encrypts the data *and* attaches an
authentication tag — so a wrong password or tampered ciphertext is
detected and rejected instead of silently producing corrupted output.

### Encryption / Decryption Workflow

```
User enters text or selects a file
                │
        Provides a password
                │
  PBKDF2-HMAC-SHA256 derives a 256-bit AES key (random salt)
                │
   AES-GCM encrypts the data (random IV, 128-bit auth tag)
                │
  Ciphertext (Base64 text) or encrypted file (.enc) is produced
                │
      User provides the correct password to decrypt
                │
  AES-GCM verifies the tag and restores the original data
  (wrong password / tampered data → clear error, never silent corruption)
```

---

## 💼 Why This Project Matters

The same building blocks used here — password-based key derivation and
authenticated encryption — power real production systems across:

- 🔒 Secure messaging apps (end-to-end encrypted chat)
- 🏦 Banking & fintech software (data at rest / in transit)
- 🔑 Password managers (vault encryption)
- ☁️ Cloud storage providers (client-side encryption)
- 🏥 Healthcare systems (PHI protection, HIPAA-adjacent tooling)
- 🏢 Enterprise file-sharing and DevOps secrets management

**Why Java, in today's AI-driven landscape:** Java remains the backbone of
enterprise, financial, and backend systems. It ships with a mature, audited
cryptography API (`javax.crypto`) out of the box, integrates cleanly with
cloud services, databases, and AI/ML pipelines, and every AI-powered
application still needs a reliable, secure way to store and move data —
exactly what this project demonstrates.

---

## 🛠 Tech Stack

- **Language:** Java 17+ (standard library only — zero external dependencies)
- **GUI:** Java Swing
- **Cryptography:** `javax.crypto` — AES-256-GCM authenticated encryption
- **Key Derivation:** PBKDF2-HMAC-SHA256 (120,000 iterations, random salt)
- **Encoding:** `java.util.Base64` for copy-paste-friendly ciphertext
- **I/O:** `java.nio.file` for safe, atomic file handling
- **Concurrency:** `SwingWorker` to keep the UI responsive during file operations

| Design Tier | Description | Included? |
|---|---|---|
| Basic | Caesar cipher, text-only | Referenced only as a learning contrast — **not used for real secrecy** |
| Recommended | AES, password input, text + file support, save/copy, error handling | ✅ |
| Advanced | AES-GCM, PBKDF2, file encryption, safe metadata handling, activity log | ✅ |

---

## 🏗 Architecture

```
Input Module            Processing Module               Output Module
──────────────          ───────────────────              ──────────────
plaintext/ciphertext     validate input                   encrypted text
password                 derive key (PBKDF2)               decrypted text
selected file            generate random salt + IV         encrypted file (.enc)
                         AES-GCM encrypt / decrypt          decrypted file (.dec)
                         Base64 encode/decode (text)        success / error message
                         read/write file bytes
```

### Project Structure

```
Encryption-Decryption-Tool-Java-GUI/
├── src/
│   ├── gui/
│   │   ├── MainWindow.java          → Swing UI, event wiring
│   │   └── ActivityLogPanel.java    → session activity dashboard tab
│   ├── crypto/
│   │   └── CryptoUtils.java         → PBKDF2 key derivation + AES-GCM
│   ├── service/
│   │   └── FileEncryptionService.java → file read/encrypt/decrypt/write
│   ├── utility/
│   │   └── InputValidator.java      → shared input validation
│   ├── exception/
│   │   └── CryptoAppException.java  → single clean exception type
│   └── main/
│       └── Main.java                → application entry point
├── sample_files/       → sample.txt for safe demo/testing
├── encrypted_files/    → demo .enc output location
├── decrypted_files/    → demo .dec output location
├── screenshots/        → GUI screenshots for documentation
├── docs/                → interview prep & GitHub proof-of-work plan
├── README.md
└── .gitignore
```

### Encrypted Payload Format

Both text ciphertext and encrypted files use the same compact binary layout:

```
[ "ENCR" ][ version:1 ][ saltLen:1 ][ ivLen:1 ][ salt ][ iv ][ AES-GCM ciphertext + 16-byte tag ]
```

No password or derived key is ever stored — only the random salt and IV
needed to re-derive the same key on decryption.

---

## ✨ Features

| Feature | Status |
|---|---|
| Encrypt / decrypt free-form text (Base64 output) | ✅ |
| Encrypt / decrypt whole files via file chooser | ✅ |
| Password field with show/hide toggle | ✅ |
| Copy-output and clear buttons | ✅ |
| Input validation (empty text/password) | ✅ |
| Safe error handling on wrong password / tampered data | ✅ |
| Background file processing (UI never freezes) | ✅ |
| Atomic file writes (no corrupted partial output) | ✅ |
| **Activity Dashboard** — session log of every operation | ✅ |

**Activity Dashboard:** a dedicated tab showing a live table of every
encrypt/decrypt action performed in the session — timestamp, action type,
detail, and success/failure — with a running counter. It **never** logs
passwords, plaintext, or ciphertext, only operation metadata, and resets
when the app closes.

---

## 🚀 How to Run

### Command Line

```bash
cd Encryption-Decryption-Tool-Java-GUI
javac -d out $(find src -name "*.java")     # macOS/Linux
java -cp out main.Main
```

**Windows PowerShell:**
```powershell
javac -d out (Get-ChildItem -Recurse -Filter *.java -Path src).FullName
java -cp out main.Main
```

### VS Code
1. Install the **Extension Pack for Java** (Microsoft)
2. Open the project folder
3. Open `src/main/Main.java` and click the **Run** ▷ link above `main()`

### IntelliJ IDEA
1. Open the project folder
2. Mark `src` as *Sources Root*
3. Set Project SDK to Java 17+
4. Run `main.Main`

### Eclipse
1. Create a new Java Project pointing at this folder
2. Ensure all packages under `src` are on the build path
3. Right-click `Main.java` → **Run As → Java Application**

---

## 🧪 Testing

| Test Case | Steps | Expected Result |
|---|---|---|
| Text round trip | Encrypt sample text → decrypt with same password | Original text restored exactly |
| Wrong password | Encrypt with password A → decrypt with password B | Clear error, no plaintext exposed |
| Empty input | Encrypt/decrypt with empty text or password | Validation error, no crash |
| Unicode / emoji text | Encrypt non-ASCII characters | Round trip restores identical text |
| File round trip | Encrypt `sample_files/sample.txt` → decrypt the `.enc` | `.dec` file matches original byte-for-byte |
| Corrupted ciphertext | Flip one byte in a `.enc` file → decrypt | Authentication failure, no output written |
| Large file | Encrypt/decrypt a multi-MB file | UI stays responsive, round trip succeeds |

✅ Verified via automated smoke testing covering text round-trip, wrong-password
rejection, file round-trip, and tamper detection — all passing.

---

## 🔒 Security Design Notes

- Uses **AES-256-GCM** (authenticated encryption) rather than plain AES-CBC,
  so tampering is detected rather than silently producing corrupted plaintext
- **PBKDF2-HMAC-SHA256** with 120,000 iterations and a random 16-byte salt
  makes brute-force and rainbow-table attacks significantly harder
- Passwords are handled as `char[]` and explicitly zeroed after use
- File writes are **atomic** (write to temp file → move) so a crash or
  wrong password never leaves a corrupted partial output file
- This is an educational project and has not been independently
  security-audited — do not use it to protect anything genuinely high-stakes
- Never commit real passwords, private keys, or confidential files to this
  repository — use `sample_files/` for demos only

---

## 🎯 Skills Demonstrated

This project was built to showcase practical, interview-ready competency in:

- **Java fundamentals** — OOP, encapsulation, package-by-responsibility design
- **Applied cryptography** — symmetric encryption, authenticated encryption,
  password-based key derivation, salts, IVs
- **Desktop GUI development** — Java Swing, event-driven programming,
  background threading with `SwingWorker`
- **Secure coding practices** — input validation, custom exception handling,
  atomic file I/O, safe password handling
- **Software architecture** — clean separation of concerns across GUI,
  crypto, service, utility, and exception layers
- **Testing discipline** — manual test matrix plus automated smoke testing
  covering both happy paths and failure modes

---

## 🔭 Future Improvements

- [ ] Streaming AES-GCM for very large files instead of loading fully into memory
- [ ] Drag-and-drop file selection
- [ ] Password-strength indicator
- [ ] Packaged executable JAR / native installer
- [ ] JavaFX rewrite with a modern theme
- [ ] Persist the activity log to disk across sessions
- [ ] Optional digital signatures for authenticity beyond confidentiality

---

## 👤 Author

**Khadergouse Savanur**

Built as a portfolio project to demonstrate Java GUI development, applied
cryptography, and secure software engineering practices for roles in
Java Development, Software Engineering, and Application Security.

[GitHub](https://github.com/khadergous12-stack) 

---

## 📄 License

This project is available under the [MIT License](LICENSE) — free to use,
modify, and learn from.
