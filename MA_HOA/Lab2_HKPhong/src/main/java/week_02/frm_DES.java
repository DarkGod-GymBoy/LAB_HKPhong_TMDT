package week_02;
public final class frm_DES extends SymmetricCipherFrame {
    public frm_DES() { super("DES Cipher", "DES", "12345678", DESCipher::encrypt, DESCipher::decrypt, "Đúng 8 ký tự không dấu (8 byte)"); }
}
