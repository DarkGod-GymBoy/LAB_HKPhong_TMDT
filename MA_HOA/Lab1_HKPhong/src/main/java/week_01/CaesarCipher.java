package week_01;

public final class CaesarCipher {
    private CaesarCipher() { }

    public static String encrypt(String text, int key) {
        return transform(text, key);
    }

    public static String decrypt(String text, int key) {
        return transform(text, -key);
    }

    private static String transform(String text, int key) {
        StringBuilder out = new StringBuilder(text.length());
        int shift = Math.floorMod(key, 26);
        for (char c : text.toCharArray()) {
            char base = c >= 'A' && c <= 'Z' ? 'A' : c >= 'a' && c <= 'z' ? 'a' : 0;
            out.append(base == 0 ? c : (char) (base + Math.floorMod(c - base + shift, 26)));
        }
        return out.toString();
    }
}
