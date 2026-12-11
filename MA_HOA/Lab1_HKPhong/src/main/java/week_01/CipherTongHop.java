package week_01;

public final class CipherTongHop {
    public static final String[] ALGORITHMS = {"Caesar", "Vigenere", "Rail Fence", "Playfair", "Transposition", "Autokey"};
    private CipherTongHop() { }

    public static String sampleKey(String algorithm) {
        return switch (algorithm) {
            case "Caesar", "Rail Fence" -> "3";
            case "Playfair" -> "KEYWORD";
            case "Transposition" -> "2,3,1";
            default -> "KEY";
        };
    }
    public static String encrypt(String algorithm, String text, String key) { return run(algorithm, text, key.trim(), true); }
    public static String decrypt(String algorithm, String text, String key) { return run(algorithm, text, key.trim(), false); }

    private static String run(String algorithm, String text, String key, boolean encrypt) {
        if (text.isEmpty()) throw new IllegalArgumentException("Chưa nhập dữ liệu.");
        return switch (algorithm) {
            case "Caesar" -> {
                int value = parseInt(key, "Khóa Caesar phải là số nguyên, ví dụ 3.");
                yield encrypt ? CaesarCipher.encrypt(text, value) : CaesarCipher.decrypt(text, value);
            }
            case "Vigenere" -> encrypt ? VigenereCipher.encrypt(text, key) : VigenereCipher.decrypt(text, key);
            case "Rail Fence" -> {
                int value = parseInt(key, "Số hàng Rail Fence phải là số nguyên, ví dụ 3.");
                yield encrypt ? RailFenceCipher.encrypt(text, value) : RailFenceCipher.decrypt(text, value);
            }
            case "Playfair" -> encrypt ? PlayfairCipher.encrypt(text, key) : PlayfairCipher.decrypt(text, key);
            case "Transposition" -> encrypt ? TranspositionCipher.encrypt(text, TranspositionCipher.parseKey(key))
                    : TranspositionCipher.decrypt(text, TranspositionCipher.parseKey(key));
            case "Autokey" -> encrypt ? AutokeyCipher.encrypt(text, key) : AutokeyCipher.decrypt(text, key);
            default -> throw new IllegalArgumentException("Thuật toán không hỗ trợ: " + algorithm);
        };
    }
    private static int parseInt(String key, String message) {
        try { return Integer.parseInt(key); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException(message); }
    }
}
