# AES-256 File Locker

A small desktop tool that encrypts and decrypts files with AES-256. It is written in Java with a Swing GUI and uses only the standard `javax.crypto` library, so there is nothing to install besides a JDK.

I built it as an Operating Systems course project to understand how file encryption works end to end: key generation, IVs, padding, key storage and file formats.

<!-- Add a screenshot: put the image in a "screenshots" folder and uncomment the next line -->
<!-- ![AES-256 File Locker](screenshots/gui.png) -->

## Features

- Encrypt any file with a freshly generated random 256-bit key
- Decrypt it again, with the key file found automatically if it sits next to the encrypted file
- Choose where the key file and the output file are saved
- Operation log in the window, and error messages for a missing file, a bad key or a corrupted file
- Encryption and decryption run in the background, so the window does not freeze on large files

## How it works

| Step | What the code does |
|---|---|
| Key | 32 random bytes from `SecureRandom`, saved as Base64 text in `<name>_key.txt` |
| Cipher | `AES/CBC/PKCS5Padding` with a 256-bit key |
| IV | 16 random bytes generated for every encryption and stored at the start of the output file |
| Output | `<original file>.enc`, laid out as `[16-byte IV][ciphertext]` |
| Decrypt | Reads the IV from the first 16 bytes, loads the key file, and decrypts the rest |

## Project structure

```
src/
├── AES_MainMenu.java      Entry point, opens the window
├── AES_GUI.java           Swing interface (encrypt and decrypt tabs, log)
├── AES_Encryptor.java     File encryption
├── AES_Decryptor.java     File decryption and key lookup
├── AES_KeyGenerator.java  Key generation, Base64 save and load
└── MANIFEST.MF            Main-Class entry for building the jar
```

## Build and run

You need JDK 11 or newer (`Files.readString` and `Files.writeString` are used).

```bash
# compile
javac -d out src/*.java

# run
java -cp out AES_MainMenu
```

To build a runnable jar:

```bash
jar cfm AES_Locker.jar src/MANIFEST.MF -C out .
java -jar AES_Locker.jar
```

## Usage

**Encrypt:** open the *Encryption* tab, choose the file, optionally choose an output path, click *Encrypt File*, then pick where to save the key file.

**Decrypt:** open the *Decryption* tab and choose the `.enc` file. If the matching `_key.txt` is in the same folder it is used automatically. Otherwise you are asked to select it.

## Limitations

This is a learning project, not a replacement for a vetted tool such as GPG or age.

- **No integrity check.** CBC mode only provides confidentiality. A modified `.enc` file is not detected, and a wrong key can occasionally decrypt to garbage instead of failing. AES-GCM would fix this.
- **The key is saved as plain text.** By default it sits next to the encrypted file, which defeats the purpose if both are shared. Move the key file somewhere safe.
- **Whole files are read into memory,** so very large files will not work well.
- No password-based keys (there is no PBKDF2 or Argon2 step).

## Possible next steps

- Switch to AES-GCM for authenticated encryption
- Derive the key from a password with PBKDF2 and a random salt
- Stream the file in chunks instead of loading it fully

## Tech

Java, Swing, `javax.crypto`
