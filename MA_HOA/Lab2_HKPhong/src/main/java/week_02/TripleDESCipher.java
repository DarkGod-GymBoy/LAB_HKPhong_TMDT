package week_02;

import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class TripleDESCipher {
    private static final String TRANSFORMATION = "DESede/CBC/PKCS5Padding";
    private TripleDESCipher() { }
    private static SecretKeySpec key(String value) {
        CipherUtil.requireKey(value); byte[] bytes = CipherUtil.utf8(value);
        if (bytes.length != 24) throw new IllegalArgumentException("Khóa DESede phải đúng 24 byte (gõ 24 ký tự không dấu). Hiện có " + bytes.length + " byte.");
        return new SecretKeySpec(bytes, "DESede");
    }
    public static String encrypt(String plaintext, String key) throws Exception {
        byte[] iv = CipherUtil.randomBytes(8); Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, key(key), new IvParameterSpec(iv));
        return CipherUtil.b64(CipherUtil.concat(iv, cipher.doFinal(CipherUtil.utf8(plaintext))));
    }
    public static String decrypt(String ciphertext, String key) throws Exception {
        byte[] all = CipherUtil.fromB64(ciphertext);
        if (all.length < 16) throw new IllegalArgumentException("Bản mã quá ngắn hoặc bị hỏng.");
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, key(key), new IvParameterSpec(Arrays.copyOfRange(all, 0, 8)));
        return CipherUtil.text(cipher.doFinal(Arrays.copyOfRange(all, 8, all.length)));
    }
}
