
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.file.*;
import java.io.IOException;

public class AES_Decryptor {

    // Decrypts file using provided 32-byte key.
    // Returns the path to the decrypted output file.
    public static Path decryptFile(String encryptedPath, String outputPathOrNull, byte[] keyBytes) throws Exception {
        if (keyBytes == null || keyBytes.length != 32) {
            throw new IllegalArgumentException("Key must be 32 bytes (256-bit).");
        }
        Path in = Paths.get(encryptedPath);
        byte[] all = Files.readAllBytes(in);
        if (all.length < 17) throw new IllegalArgumentException("Invalid encrypted file.");

        byte[] iv = new byte[16];
        System.arraycopy(all, 0, iv, 0, 16);
        byte[] cipherText = new byte[all.length - 16];
        System.arraycopy(all, 16, cipherText, 0, cipherText.length);

        SecretKeySpec key = new SecretKeySpec(keyBytes, "AES");
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(iv));
        byte[] plain = cipher.doFinal(cipherText);

        Path out;
        if (outputPathOrNull == null || outputPathOrNull.isEmpty()) {
            String name = encryptedPath;
            if (name.endsWith(".enc")) name = name.substring(0, name.length() - 4);
            else name = name + ".dec";
            out = Paths.get(name);
        } else {
            out = Paths.get(outputPathOrNull);
        }

        Files.write(out, plain, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        return out;
    }

    // Helper to try loading the key file saved next to the encrypted file.
    // The encryptor saves keys as "<original name without extension>_key.txt",
    // so we rebuild the original file name first and use the same naming rule.
    public static byte[] tryLoadSiblingKey(Path encryptedFile) throws IOException {
        String name = encryptedFile.getFileName().toString();
        String original = name.endsWith(".enc") ? name.substring(0, name.length() - 4) : name;
        Path parent = encryptedFile.toAbsolutePath().getParent();
        Path candidate = AES_KeyGenerator.defaultKeyPathFor(parent.resolve(original));
        if (Files.exists(candidate)) {
            return AES_KeyGenerator.loadKeyFromText(candidate);
        }
        return null;
    }
}
