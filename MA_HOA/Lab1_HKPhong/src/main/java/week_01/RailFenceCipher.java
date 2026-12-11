package week_01;

public final class RailFenceCipher {
    private RailFenceCipher() { }
    public static String encrypt(String text, int rails) { return process(text, rails, true); }
    public static String decrypt(String text, int rails) { return process(text, rails, false); }

    private static String process(String text, int rails, boolean encrypt) {
        if (rails < 2 || rails > 1000) throw new IllegalArgumentException("Số hàng phải từ 2 đến 1000.");
        int[] chars = text.codePoints().toArray();
        int length = chars.length;
        if (length <= 1 || rails >= length) return text;
        int[] rowAt = new int[length];
        int row = 0, direction = 1;
        for (int i = 0; i < length; i++) {
            rowAt[i] = row;
            if (row == 0) direction = 1;
            else if (row == rails - 1) direction = -1;
            row += direction;
        }
        int[] result = new int[length];
        int offset = 0;
        if (encrypt) {
            for (int r = 0; r < rails; r++)
                for (int i = 0; i < length; i++) if (rowAt[i] == r) result[offset++] = chars[i];
        } else {
            int[] sourceIndex = new int[length];
            for (int r = 0; r < rails; r++)
                for (int i = 0; i < length; i++) if (rowAt[i] == r) sourceIndex[i] = offset++;
            for (int i = 0; i < length; i++) result[i] = chars[sourceIndex[i]];
        }
        return new String(result, 0, result.length);
    }
}
