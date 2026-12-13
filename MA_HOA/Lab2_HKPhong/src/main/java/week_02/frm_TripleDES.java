package week_02;
public final class frm_TripleDES extends SymmetricCipherFrame {
    public frm_TripleDES() { super("TripleDES Cipher", "TripleDES", "123456789012345678901234", TripleDESCipher::encrypt, TripleDESCipher::decrypt, "Đúng 24 ký tự (24 byte)"); }
}
