package week_01;

import java.util.Locale;

public final class VigenereCipher {
    private VigenereCipher() { }

    public static String encrypt(String text, String key) { return process(text, key, true); }
    public static String decrypt(String text, String key) { return process(text, key, false); }

    private static String process(String text, String key, boolean encrypt) {
        String k = key.trim().toUpperCase(Locale.ROOT);
        if (!k.matches("[A-Z]+")) throw new IllegalArgumentException("Khóa Vigenere chỉ gồm A - Z.");
        StringBuilder out = new StringBuilder(text.length());
        int keyIndex = 0;
        for (char c : text.toCharArray()) {
            char base = c >= 'A' && c <= 'Z' ? 'A' : c >= 'a' && c <= 'z' ? 'a' : 0;
            if (base == 0) { out.append(c); continue; }
            int shift = k.charAt(keyIndex++ % k.length()) - 'A';
            out.append((char) (base + Math.floorMod(c - base + (encrypt ? shift : -shift), 26)));
        }
        return out.toString();
    }
}
