package week_02;
public final class frm_RC4 extends SymmetricCipherFrame {
    public frm_RC4() { super("RC4 Cipher", "RC4", "Key", RC4Cipher::encrypt, RC4Cipher::decrypt, "1 - 256 byte; bản mã HEX"); }
}
