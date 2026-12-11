package week_01;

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

class CipherFrame extends JFrame {
    private final String algorithm;
    private final JTextArea plaintext = new JTextArea(4, 60);
    private final JTextArea ciphertext = new JTextArea(4, 60);
    private final JTextField key;
    private final JLabel status = new JLabel("Sẵn sàng.");

    CipherFrame(String title, String algorithm, String sampleKey) {
        super(title);
        this.algorithm = algorithm;
        this.key = new JTextField(sampleKey, 24);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));
        JLabel heading = new JLabel(title);
        heading.setFont(heading.getFont().deriveFont(18f).deriveFont(java.awt.Font.BOLD));
        content.add(heading, BorderLayout.NORTH);
        JPanel fields = new JPanel();
        fields.setLayout(new javax.swing.BoxLayout(fields, javax.swing.BoxLayout.Y_AXIS));
        fields.add(new JLabel("Plaintext:")); plaintext.setLineWrap(true); plaintext.setWrapStyleWord(true);
        fields.add(new JScrollPane(plaintext));
        JPanel keyRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        keyRow.add(new JLabel("Key:")); keyRow.add(key); keyRow.add(new JLabel(keyHint(algorithm)));
        fields.add(keyRow);
        fields.add(new JLabel("Ciphertext:")); ciphertext.setLineWrap(true); ciphertext.setWrapStyleWord(true);
        fields.add(new JScrollPane(ciphertext));
        content.add(fields, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout(6, 6));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton encrypt = new JButton("Encrypt"), decrypt = new JButton("Decrypt");
        JButton open = new JButton("Open Ciphertext File"), save = new JButton("Save Ciphertext File");
        encrypt.addActionListener(e -> transform(true)); decrypt.addActionListener(e -> transform(false));
        open.addActionListener(e -> { String path = FileTextIO.openText(this, ciphertext); if (path != null) status.setText("Đã mở tệp: " + path); });
        save.addActionListener(e -> { String path = FileTextIO.saveText(this, ciphertext, algorithm.toLowerCase().replace(' ', '_') + "_ciphertext.txt"); if (path != null) status.setText("Đã lưu tệp: " + path); });
        buttons.add(encrypt); buttons.add(decrypt); buttons.add(open); buttons.add(save);
        bottom.add(buttons, BorderLayout.NORTH); bottom.add(status, BorderLayout.SOUTH);
        content.add(bottom, BorderLayout.SOUTH);
        add(content, BorderLayout.CENTER);
        pack(); setMinimumSize(new java.awt.Dimension(650, 390)); setLocationRelativeTo(null);
    }

    private static String keyHint(String algorithm) {
        return switch (algorithm) {
            case "Caesar" -> "Số nguyên, ví dụ 3";
            case "Rail Fence" -> "Số hàng (rails) >= 2, ví dụ 3";
            case "Playfair", "Vigenere", "Autokey" -> "Khóa chỉ gồm chữ A - Z";
            default -> "Thứ tự cột, ví dụ 2,3,1";
        };
    }
    private void transform(boolean encrypt) {
        String input = encrypt ? plaintext.getText() : ciphertext.getText();
        try {
            String result = encrypt ? CipherTongHop.encrypt(algorithm, input, key.getText())
                    : CipherTongHop.decrypt(algorithm, input, key.getText());
            if (encrypt) ciphertext.setText(result); else plaintext.setText(result);
            status.setText((encrypt ? "Đã mã hóa " : "Đã giải mã ") + algorithm + ".");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dữ liệu không hợp lệ", JOptionPane.ERROR_MESSAGE);
        }
    }
}
