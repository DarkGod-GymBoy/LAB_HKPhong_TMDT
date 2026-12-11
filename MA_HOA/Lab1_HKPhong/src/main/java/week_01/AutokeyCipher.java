package week_01;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class AutokeyCipher {
    private AutokeyCipher() { }
    public static String encrypt(String text, String key) { return process(text, key, true); }
    public static String decrypt(String text, String key) { return process(text, key, false); }

    private static String process(String text, String key, boolean encrypt) {
        String k = key.trim().toUpperCase(Locale.ROOT);
        if (!k.matches("[A-Z]+")) throw new IllegalArgumentException("Khóa Autokey chỉ gồm A - Z.");
        List<Integer> plainOffsets = new ArrayList<>();
        StringBuilder out = new StringBuilder(text.length());
        int letterIndex = 0;
        for (char c : text.toCharArray()) {
            char base = c >= 'A' && c <= 'Z' ? 'A' : c >= 'a' && c <= 'z' ? 'a' : 0;
            if (base == 0) { out.append(c); continue; }
            int shift = letterIndex < k.length() ? k.charAt(letterIndex) - 'A'
                    : plainOffsets.get(letterIndex - k.length());
            char transformed = (char) (base + Math.floorMod(c - base + (encrypt ? shift : -shift), 26));
            out.append(transformed);
            plainOffsets.add((encrypt ? c : transformed) - base);
            letterIndex++;
        }
        return out.toString();
    }
}
