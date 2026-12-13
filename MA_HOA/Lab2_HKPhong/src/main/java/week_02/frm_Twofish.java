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

public final class frm_Twofish extends JFrame {
    private final JTextArea txt_plaintext = new JTextArea(4, 58), txt_ciphertext = new JTextArea(4, 58);
    private final JTextField txt_key = new JTextField("Twofish@Lab2", 24), txt_iv = new JTextField(32);
    private final JLabel lbl_status = new JLabel("Sẵn sàng.");
    public frm_Twofish() {
        super("Twofish Cipher"); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(8, 8)); root.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));
        JLabel title = new JLabel("MẬT MÃ TWOFISH (CBC)"); title.setFont(title.getFont().deriveFont(18f).deriveFont(java.awt.Font.BOLD)); root.add(title, BorderLayout.NORTH);
        JPanel fields = new JPanel(); fields.setLayout(new javax.swing.BoxLayout(fields, javax.swing.BoxLayout.Y_AXIS));
        fields.add(new JLabel("Plaintext:")); txt_plaintext.setLineWrap(true); txt_plaintext.setWrapStyleWord(true); fields.add(new JScrollPane(txt_plaintext));
        JPanel key = new JPanel(new FlowLayout(FlowLayout.LEFT)); key.add(new JLabel("Key:")); key.add(txt_key); key.add(new JLabel("Mật khẩu bất kỳ (khóa = SHA-256)")); fields.add(key);
        JPanel iv = new JPanel(new FlowLayout(FlowLayout.LEFT)); iv.add(new JLabel("IV (HEX):")); iv.add(txt_iv); JButton genIv = new JButton("Generate IV"); iv.add(genIv); fields.add(iv);
        fields.add(new JLabel("Ciphertext:")); txt_ciphertext.setLineWrap(true); txt_ciphertext.setWrapStyleWord(true); fields.add(new JScrollPane(txt_ciphertext)); root.add(fields, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout(6, 6)); JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton encrypt = new JButton("Encrypt"), decrypt = new JButton("Decrypt"), save = new JButton("Save File"), open = new JButton("Open File");
        genIv.addActionListener(e -> { txt_iv.setText(TwofishCipher.newIv()); lbl_status.setText("Đã tạo IV ngẫu nhiên 16 byte. Giữ nguyên IV để giải mã."); });
        encrypt.addActionListener(e -> transform(true)); decrypt.addActionListener(e -> transform(false));
        save.addActionListener(e -> saveFile()); open.addActionListener(e -> openFile());
        buttons.add(encrypt); buttons.add(decrypt); buttons.add(save); buttons.add(open); bottom.add(buttons, BorderLayout.NORTH); bottom.add(lbl_status, BorderLayout.SOUTH);
        root.add(bottom, BorderLayout.SOUTH); setContentPane(root); pack(); setMinimumSize(new java.awt.Dimension(650, 420)); setLocationRelativeTo(null);
    }
    private void transform(boolean encrypt) {
        String input = encrypt ? txt_plaintext.getText() : txt_ciphertext.getText();
        if (input.isEmpty()) { JOptionPane.showMessageDialog(this, encrypt ? "Hãy nhập Plaintext trước khi mã hóa." : "Hãy nhập Ciphertext trước khi giải mã."); return; }
        try {
            String output = encrypt ? TwofishCipher.encrypt(input, txt_key.getText(), txt_iv.getText()) : TwofishCipher.decrypt(input, txt_key.getText(), txt_iv.getText());
            if (encrypt) txt_ciphertext.setText(output); else txt_plaintext.setText(output);
            lbl_status.setText("<html>Đã " + (encrypt ? "mã hóa" : "giải mã") + " Twofish. " + HistoryDao.tryInsert("Twofish", encrypt ? "ENCRYPT" : "DECRYPT", null, input.length(), output.length()) + "</html>");
        } catch (IllegalArgumentException ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Dữ liệu không hợp lệ", JOptionPane.ERROR_MESSAGE); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, (encrypt ? "Mã hóa thất bại" : "Giải mã thất bại: sai Key hoặc IV.") + "\n" + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
    }
    private void saveFile() {
        if (txt_ciphertext.getText().isBlank()) { JOptionPane.showMessageDialog(this, "Chưa có bản mã để lưu."); return; }
        String path = FileTextIO.saveString(this, TwofishCipher.toFile(txt_iv.getText(), txt_ciphertext.getText()), "twofish_ciphertext.txt");
        if (path != null) lbl_status.setText("Đã lưu IV + bản mã vào: " + path);
    }
    private void openFile() {
        String content = FileTextIO.openString(this); if (content == null) return;
        try { String[] parts = TwofishCipher.fromFile(content); txt_iv.setText(parts[0]); txt_ciphertext.setText(parts[1]); lbl_status.setText("Đã mở tệp, khôi phục IV và bản mã. Nhập đúng Key rồi bấm Decrypt."); }
        catch (IllegalArgumentException ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Tệp không hợp lệ", JOptionPane.ERROR_MESSAGE); }
    }
}
