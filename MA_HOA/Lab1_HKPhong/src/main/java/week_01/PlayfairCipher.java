package week_01;

import java.util.Locale;

public final class PlayfairCipher {
    private final char[][] matrix;
    public PlayfairCipher(String key) { matrix = makeMatrix(key); }
    public static String encrypt(String text, String key) { return new PlayfairCipher(key).encrypt(text); }
    public static String decrypt(String text, String key) { return new PlayfairCipher(key).decrypt(text); }
    public String encrypt(String text) { return transform(makePairs(normalize(text)), true); }
    public String decrypt(String text) {
        String clean = normalize(text);
        if ((clean.length() & 1) != 0) throw new IllegalArgumentException("Bản mã Playfair phải có số ký tự chẵn.");
        return transform(clean, false);
    }

    public static String getKeyMatrix(String key) {
        StringBuilder out = new StringBuilder();
        for (char[] row : makeMatrix(key)) out.append(row[0]).append(' ').append(row[1]).append(' ')
                .append(row[2]).append(' ').append(row[3]).append(' ').append(row[4]).append('\n');
        return out.toString();
    }

    private static char[][] makeMatrix(String key) {
        String upper = key.trim().toUpperCase(Locale.ROOT);
        if (!upper.matches("[A-Z]+")) throw new IllegalArgumentException("Khóa Playfair chỉ gồm A - Z.");
        boolean[] used = new boolean[26];
        StringBuilder alphabet = new StringBuilder();
        for (char c : (upper + "ABCDEFGHIKLMNOPQRSTUVWXYZ").toCharArray()) {
            if (c == 'J') c = 'I';
            if (!used[c - 'A']) { used[c - 'A'] = true; alphabet.append(c); }
        }
        char[][] result = new char[5][5];
        for (int i = 0; i < 25; i++) result[i / 5][i % 5] = alphabet.charAt(i);
        return result;
    }

    private static String normalize(String text) {
        StringBuilder clean = new StringBuilder();
        for (char c : text.toUpperCase(Locale.ROOT).toCharArray())
            if (c >= 'A' && c <= 'Z') clean.append(c == 'J' ? 'I' : c);
        if (clean.length() == 0) throw new IllegalArgumentException("Văn bản Playfair cần chữ A - Z.");
        return clean.toString();
    }

    private static String makePairs(String input) {
        StringBuilder pairs = new StringBuilder();
        int i = 0;
        while (i < input.length()) {
            char a = input.charAt(i++);
            char b;
            if (i >= input.length() || a == input.charAt(i)) b = a == 'X' ? 'Q' : 'X';
            else b = input.charAt(i++);
            pairs.append(a).append(b);
        }
        return pairs.toString();
    }

    private int[] locate(char c) {
        for (int r = 0; r < 5; r++) for (int col = 0; col < 5; col++)
            if (matrix[r][col] == c) return new int[]{r, col};
        throw new IllegalArgumentException("Ký tự không có trong ma trận Playfair: " + c);
    }

    private String transform(String input, boolean encrypt) {
        StringBuilder out = new StringBuilder(input.length());
        int step = encrypt ? 1 : 4;
        for (int i = 0; i < input.length(); i += 2) {
            int[] a = locate(input.charAt(i)), b = locate(input.charAt(i + 1));
            if (a[0] == b[0]) {
                out.append(matrix[a[0]][(a[1] + step) % 5]).append(matrix[b[0]][(b[1] + step) % 5]);
            } else if (a[1] == b[1]) {
                out.append(matrix[(a[0] + step) % 5][a[1]]).append(matrix[(b[0] + step) % 5][b[1]]);
            } else {
                out.append(matrix[a[0]][b[1]]).append(matrix[b[0]][a[1]]);
            }
        }
        return out.toString();
    }
}

