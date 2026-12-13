package week_02;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public final class frm_AES_CTR extends JFrame {
    private final JTextArea txt_plaintext = new JTextArea(4, 58), txt_ciphertext = new JTextArea(4, 58);
    private final JTextField txt_key = new JTextField(38), txt_nonce = new JTextField(38);
    private final JLabel lbl_status = new JLabel("Sẵn sàng.");
    public frm_AES_CTR() {
        super("AES - CTR Cipher"); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(8, 8)); root.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));
        JLabel title = new JLabel("BÀI NÂNG CAO 01 - AES-256 CHẾ ĐỘ CTR"); title.setFont(title.getFont().deriveFont(18f).deriveFont(java.awt.Font.BOLD)); root.add(title, BorderLayout.NORTH);
        JPanel fields = new JPanel(); fields.setLayout(new javax.swing.BoxLayout(fields, javax.swing.BoxLayout.Y_AXIS));
        fields.add(new JLabel("Plaintext:")); txt_plaintext.setLineWrap(true); txt_plaintext.setWrapStyleWord(true); fields.add(new JScrollPane(txt_plaintext));
        JPanel key = new JPanel(new FlowLayout(FlowLayout.LEFT)); key.add(new JLabel("Key (Base64):")); key.add(txt_key); JButton genKey = new JButton("Generate Key"); key.add(genKey); fields.add(key);
        JPanel nonce = new JPanel(new FlowLayout(FlowLayout.LEFT)); nonce.add(new JLabel("Nonce (Base64):")); nonce.add(txt_nonce); JButton genNonce = new JButton("Generate Nonce"); nonce.add(genNonce); fields.add(nonce);
        fields.add(new JLabel("Ciphertext:")); txt_ciphertext.setLineWrap(true); txt_ciphertext.setWrapStyleWord(true); fields.add(new JScrollPane(txt_ciphertext)); root.add(fields, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout(6, 6)); JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton encrypt = new JButton("Encrypt"), decrypt = new JButton("Decrypt"), save = new JButton("Save File"), open = new JButton("Open File");
        genKey.addActionListener(e -> { txt_key.setText(AESCTRCipher.newKey()); lbl_status.setText("Đã tạo khóa ngẫu nhiên 256 bit."); });
        genNonce.addActionListener(e -> { txt_nonce.setText(AESCTRCipher.newNonce()); lbl_status.setText("Đã tạo nonce 96 bit. Mỗi lần mã hóa hãy tạo nonce mới."); });
        encrypt.addActionListener(e -> transform(true)); decrypt.addActionListener(e -> transform(false)); save.addActionListener(e -> saveFile()); open.addActionListener(e -> openFile());
        buttons.add(encrypt); buttons.add(decrypt); buttons.add(save); buttons.add(open); bottom.add(buttons, BorderLayout.NORTH); bottom.add(lbl_status, BorderLayout.SOUTH);
        root.add(bottom, BorderLayout.SOUTH); setContentPane(root); pack(); setMinimumSize(new java.awt.Dimension(680, 430)); setLocationRelativeTo(null);
    }
    private void transform(boolean encrypt) {
        String input = encrypt ? txt_plaintext.getText() : txt_ciphertext.getText();
        if (input.isEmpty()) { JOptionPane.showMessageDialog(this, encrypt ? "Hãy nhập Plaintext trước khi mã hóa." : "Hãy nhập Ciphertext trước khi giải mã."); return; }
        try {
            String output = encrypt ? AESCTRCipher.encrypt(input, txt_key.getText(), txt_nonce.getText()) : AESCTRCipher.decrypt(input, txt_key.getText(), txt_nonce.getText());
            if (encrypt) txt_ciphertext.setText(output); else txt_plaintext.setText(output);
            lbl_status.setText("<html>Đã " + (encrypt ? "mã hóa" : "giải mã") + " AES-CTR. " + HistoryDao.tryInsert("AES-CTR", encrypt ? "ENCRYPT" : "DECRYPT", null, input.length(), output.length()) + "</html>");
        } catch (IllegalArgumentException ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Dữ liệu không hợp lệ", JOptionPane.ERROR_MESSAGE); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, "Thao tác thất bại: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
    }
    private void saveFile() {
        if (txt_ciphertext.getText().isBlank()) { JOptionPane.showMessageDialog(this, "Chưa có bản mã để lưu."); return; }
        String path = FileTextIO.saveString(this, AESCTRCipher.toFile(txt_nonce.getText(), txt_ciphertext.getText()), "aes_ctr_ciphertext.txt");
        if (path != null) lbl_status.setText("Đã lưu nonce + bản mã (không lưu Key) vào: " + path);
    }
    private void openFile() {
        String content = FileTextIO.openString(this); if (content == null) return;
        try { String[] parts = AESCTRCipher.fromFile(content); txt_nonce.setText(parts[0]); txt_ciphertext.setText(parts[1]); lbl_status.setText("Đã mở tệp. Nhập đúng Key rồi bấm Decrypt."); }
        catch (IllegalArgumentException ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Tệp không hợp lệ", JOptionPane.ERROR_MESSAGE); }
    }
}
