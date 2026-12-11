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

public final class frm_TanCong extends JFrame {
    private final JTextArea txt_cipher = new JTextArea(2, 50), txt_result = new JTextArea(12, 50);
    private final JTextField txt_known_plain = new JTextField("HELLO", 12), txt_known_cipher = new JTextField("RIJVS", 12);
    private final JLabel lbl_status = new JLabel("Sẵn sàng.");
    public frm_TanCong() {
        super("Phân tích mật mã cổ điển"); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(8, 8)); root.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));
        JLabel title = new JLabel("PHÂN TÍCH (TẤN CÔNG) MẬT MÃ CỔ ĐIỂN"); title.setFont(title.getFont().deriveFont(18f).deriveFont(java.awt.Font.BOLD));
        root.add(title, BorderLayout.NORTH);
        JPanel fields = new JPanel(); fields.setLayout(new javax.swing.BoxLayout(fields, javax.swing.BoxLayout.Y_AXIS));
        fields.add(new JLabel("Ciphertext:")); txt_cipher.setLineWrap(true); txt_cipher.setWrapStyleWord(true); fields.add(new JScrollPane(txt_cipher));
        JPanel first = new JPanel(new FlowLayout(FlowLayout.LEFT)); JButton brute = new JButton("Brute Force Caesar"), frequency = new JButton("Frequency Analysis");
        first.add(brute); first.add(frequency); fields.add(first);
        JPanel known = new JPanel(new FlowLayout(FlowLayout.LEFT)); known.add(new JLabel("Bản rõ đã biết:")); known.add(txt_known_plain);
        known.add(new JLabel("Bản mã:")); known.add(txt_known_cipher); JButton derive = new JButton("Known Plaintext (Vigenere)"); known.add(derive); fields.add(known);
        fields.add(new JLabel("Kết quả:")); txt_result.setLineWrap(false); txt_result.setEditable(false); fields.add(new JScrollPane(txt_result));
        root.add(fields, BorderLayout.CENTER); root.add(lbl_status, BorderLayout.SOUTH);
        brute.addActionListener(e -> runCipher(0)); frequency.addActionListener(e -> runCipher(1)); derive.addActionListener(e -> runCipher(2));
        setContentPane(root); pack(); setMinimumSize(new java.awt.Dimension(650, 450)); setLocationRelativeTo(null);
    }
    private void runCipher(int mode) {
        String cipher = txt_cipher.getText().trim();
        if (mode < 2 && cipher.isEmpty()) { JOptionPane.showMessageDialog(this, "Hãy nhập Ciphertext."); return; }
        try {
            if (mode == 0) { txt_result.setText(AttackDemos.caesarBruteForce(cipher)); lbl_status.setText("Đã thử đủ 26 khóa Caesar."); }
            else if (mode == 1) { txt_result.setText(AttackDemos.frequency(cipher)); lbl_status.setText("Đã thống kê tần suất chữ cái."); }
            else {
                String key = AttackDemos.knownPlaintext(txt_known_plain.getText(), txt_known_cipher.getText());
                txt_result.setText("Khóa Vigenère suy ra từng vị trí: " + key + "\nNếu khóa ngắn hơn bản rõ, khóa sẽ lặp lại (KEY KEY ...).");
                lbl_status.setText("Khóa suy ra: " + key);
            }
            txt_result.setCaretPosition(0);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dữ liệu không hợp lệ", JOptionPane.ERROR_MESSAGE);
        }
    }
}
