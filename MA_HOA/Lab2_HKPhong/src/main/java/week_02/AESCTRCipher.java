package week_02;

import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class AESCTRCipher {
    private AESCTRCipher() { }
    public static String newKey() { return CipherUtil.b64(CipherUtil.randomBytes(32)); }
    public static String newNonce() { return CipherUtil.b64(CipherUtil.randomBytes(12)); }
    private static byte[] crypt(int mode, byte[] input, String keyB64, String nonceB64) throws Exception {
        byte[] key = CipherUtil.fromB64(keyB64), nonce = CipherUtil.fromB64(nonceB64);
        if (key.length != 32 || nonce.length != 12)
            throw new IllegalArgumentException("Cần Key 32 byte và Nonce 12 byte (Base64). Bấm Generate Key / Generate Nonce.");
        byte[] counterBlock = Arrays.copyOf(nonce, 16); counterBlock[15] = 1;
        Cipher cipher = Cipher.getInstance("AES/CTR/NoPadding");
        cipher.init(mode, new SecretKeySpec(key, "AES"), new IvParameterSpec(counterBlock));
        return cipher.doFinal(input);
    }
    public static String encrypt(String plaintext, String key, String nonce) throws Exception {
        return CipherUtil.b64(crypt(Cipher.ENCRYPT_MODE, CipherUtil.utf8(plaintext), key, nonce));
    }
    public static String decrypt(String ciphertext, String key, String nonce) throws Exception {
        return CipherUtil.text(crypt(Cipher.DECRYPT_MODE, CipherUtil.fromB64(ciphertext), key, nonce));
    }
    public static String toFile(String nonce, String ciphertext) { return "NONCE=" + nonce.trim() + "\n" + ciphertext.trim() + "\n"; }
    public static String[] fromFile(String content) {
        String[] lines = content.trim().split("\\R", 2);
        if (lines.length < 2 || !lines[0].startsWith("NONCE="))
            throw new IllegalArgumentException("Tệp sai định dạng: dòng 1 phải là NONCE=..., dòng 2 là bản mã.");
        return new String[]{lines[0].substring(6).trim(), lines[1].trim()};
    }
}
