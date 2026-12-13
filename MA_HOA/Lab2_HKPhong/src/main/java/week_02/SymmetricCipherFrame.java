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

class SymmetricCipherFrame extends JFrame {
    interface Codec { String apply(String value, String key) throws Exception; }
    private final String algorithm;
    private final Codec encryptor, decryptor;
    private final JTextArea txt_plaintext = new JTextArea(4, 58), txt_ciphertext = new JTextArea(4, 58);
    private final JTextField txt_key;
    private final JLabel lbl_status = new JLabel("Sẵn sàng.");

    SymmetricCipherFrame(String title, String algorithm, String defaultKey, Codec encryptor, Codec decryptor, String hint) {
        super(title); this.algorithm = algorithm; this.encryptor = encryptor; this.decryptor = decryptor;
        txt_key = new JTextField(defaultKey, 28); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(8, 8)); root.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));
        JLabel titleLabel = new JLabel(title.toUpperCase()); titleLabel.setFont(titleLabel.getFont().deriveFont(18f).deriveFont(java.awt.Font.BOLD));
        root.add(titleLabel, BorderLayout.NORTH);
        JPanel fields = new JPanel(); fields.setLayout(new javax.swing.BoxLayout(fields, javax.swing.BoxLayout.Y_AXIS));
        fields.add(new JLabel("Plaintext:")); txt_plaintext.setLineWrap(true); txt_plaintext.setWrapStyleWord(true); fields.add(new JScrollPane(txt_plaintext));
        JPanel keyRow = new JPanel(new FlowLayout(FlowLayout.LEFT)); keyRow.add(new JLabel("Key:")); keyRow.add(txt_key); keyRow.add(new JLabel(hint)); fields.add(keyRow);
        fields.add(new JLabel("Ciphertext:")); txt_ciphertext.setLineWrap(true); txt_ciphertext.setWrapStyleWord(true); fields.add(new JScrollPane(txt_ciphertext));
        root.add(fields, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout(6, 6)); JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton encrypt = new JButton("Encrypt"), decrypt = new JButton("Decrypt"), save = new JButton("Save File"), open = new JButton("Open File");
        encrypt.addActionListener(e -> transform(true)); decrypt.addActionListener(e -> transform(false));
        save.addActionListener(e -> { String path = FileTextIO.saveText(this, txt_ciphertext, algorithm.toLowerCase() + "_ciphertext.txt"); if (path != null) lbl_status.setText("Đã lưu tệp: " + path); });
        open.addActionListener(e -> { String path = FileTextIO.openText(this, txt_ciphertext); if (path != null) lbl_status.setText("Đã mở tệp: " + path); });
        buttons.add(encrypt); buttons.add(decrypt); buttons.add(save); buttons.add(open);
        bottom.add(buttons, BorderLayout.NORTH); bottom.add(lbl_status, BorderLayout.SOUTH); root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root); pack(); setMinimumSize(new java.awt.Dimension(650, 390)); setLocationRelativeTo(null);
    }
    private void transform(boolean encrypt) {
        String input = encrypt ? txt_plaintext.getText() : txt_ciphertext.getText();
        if (input.isEmpty()) { JOptionPane.showMessageDialog(this, encrypt ? "Hãy nhập Plaintext trước khi mã hóa." : "Hãy nhập Ciphertext trước khi giải mã."); return; }
        try {
            String result = (encrypt ? encryptor : decryptor).apply(input, txt_key.getText());
            if (encrypt) txt_ciphertext.setText(result); else txt_plaintext.setText(result);
            String history = HistoryDao.tryInsert(algorithm, encrypt ? "ENCRYPT" : "DECRYPT", null, input.length(), result.length());
            lbl_status.setText("<html>Đã " + (encrypt ? "mã hóa " : "giải mã ") + algorithm + ". " + history + "</html>");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dữ liệu không hợp lệ", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, (encrypt ? "Mã hóa" : "Giải mã thất bại: sai Key hoặc bản mã bị sửa.") + "\n" + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}
