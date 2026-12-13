package week_02;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class CipherUtil {
    private static final SecureRandom RANDOM = new SecureRandom();
    private CipherUtil() { }
    public static byte[] utf8(String value) { return value.getBytes(StandardCharsets.UTF_8); }
    public static String text(byte[] bytes) { return new String(bytes, StandardCharsets.UTF_8); }
    public static String b64(byte[] bytes) { return Base64.getEncoder().encodeToString(bytes); }
    public static byte[] fromB64(String value) {
        try { return Base64.getDecoder().decode(value.trim()); }
        catch (IllegalArgumentException ex) { throw new IllegalArgumentException("Dữ liệu không phải Base64 hợp lệ."); }
    }
    public static byte[] randomBytes(int count) {
        byte[] bytes = new byte[count]; RANDOM.nextBytes(bytes); return bytes;
    }
    public static String hex(byte[] data) {
        StringBuilder out = new StringBuilder(data.length * 2);
        for (byte value : data) out.append(String.format("%02X", value & 0xff));
        return out.toString();
    }
    public static byte[] fromHex(String value) {
        String hex = value.trim();
        if ((hex.length() & 1) != 0 || !hex.matches("[0-9A-Fa-f]*"))
            throw new IllegalArgumentException("Chuỗi HEX không hợp lệ (cần ký tự 0-9, A-F và độ dài chẵn).");
        byte[] out = new byte[hex.length() / 2];
        for (int i = 0; i < out.length; i++) out[i] = (byte) Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);
        return out;
    }
    public static void requireKey(String key) {
        if (key == null || key.isEmpty()) throw new IllegalArgumentException("Hãy nhập Key.");
    }
    public static byte[] concat(byte[] a, byte[] b) {
        byte[] out = new byte[a.length + b.length];
        System.arraycopy(a, 0, out, 0, a.length); System.arraycopy(b, 0, out, a.length, b.length);
        return out;
    }
    public static byte[] pbkdf2(char[] password, byte[] salt, int iterations, int bits) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, bits);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (Exception ex) { throw new IllegalStateException("Không tạo được khóa PBKDF2", ex); }
        finally { spec.clearPassword(); }
    }
}
