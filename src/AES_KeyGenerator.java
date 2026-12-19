
import java.security.SecureRandom;
import java.util.Base64;
import java.nio.file.*;
import java.io.IOException;

public class AES_KeyGenerator {
    public static byte[] generate256BitKey() {
        byte[] key = new byte[32];
        new SecureRandom().nextBytes(key);
        return key;
    }

    public static String toBase64(byte[] key) {
        return Base64.getEncoder().encodeToString(key);
    }

    public static byte[] fromBase64(String s) {
        return Base64.getDecoder().decode(s.trim());
    }

    public static Path defaultKeyPathFor(Path inputFile) {
        String name = inputFile.getFileName().toString();
        int dot = name.lastIndexOf('.');
        String base = (dot > 0) ? name.substring(0, dot) : name;
        return inputFile.getParent().resolve(base + "_key.txt");
    }

    public static void saveKeyAsText(Path path, byte[] key) throws IOException {
        String b64 = toBase64(key);
        Files.writeString(path, b64);
    }

    public static byte[] loadKeyFromText(Path path) throws IOException {
        String b64 = Files.readString(path);
        return fromBase64(b64);
    }
}
