    
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.OutputStream;
import java.nio.file.*;
import java.security.SecureRandom;

public class AES_Encryptor {

    // Encrypts input file with provided 32-byte key.
    // Returns the path to the encrypted output file.
    public static Path encryptFile(String inputPath, String outputPathOrNull, byte[] keyBytes) throws Exception {
        if (keyBytes == null || keyBytes.length != 32) {
            throw new IllegalArgumentException("Key must be 32 bytes (256-bit).");
        }
        Path in = Paths.get(inputPath);
        byte[] plain = Files.readAllBytes(in);

        // IV
        byte[] iv = new byte[16];
        new SecureRandom().nextBytes(iv);
        IvParameterSpec ivSpec = new IvParameterSpec(iv);

        SecretKeySpec key = new SecretKeySpec(keyBytes, "AES");
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, key, ivSpec);
        byte[] cipherText = cipher.doFinal(plain);

        Path out;
        if (outputPathOrNull == null || outputPathOrNull.isEmpty()) {
            out = Paths.get(inputPath + ".enc");
        } else {
            out = Paths.get(outputPathOrNull);
        }

        try (OutputStream os = Files.newOutputStream(out, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            os.write(iv);
            os.write(cipherText);
        }
        return out;
    }
}
