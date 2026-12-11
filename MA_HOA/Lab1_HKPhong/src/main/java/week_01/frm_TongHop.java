package week_01;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public final class frm_TongHop extends JFrame {
    private final JComboBox<String> cbo_algorithm = new JComboBox<>(CipherTongHop.ALGORITHMS);
    private final JLabel lbl_hint = new JLabel("Khóa mẫu: 3");
    private final JTextArea txt_plaintext = new JTextArea(4, 60);
    private final JTextArea txt_ciphertext = new JTextArea(4, 60);
    private final JTextField txt_key = new JTextField("3", 24);
    private final JLabel lbl_status = new JLabel("Sẵn sàng.");

    public frm_TongHop() {
        super("Chương trình tổng hợp - 6 thuật toán cổ điển");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 10, 16));
        JLabel title = new JLabel("CHƯƠNG TRÌNH TỔNG HỢP 6 THUẬT TOÁN CỔ ĐIỂN");
        title.setFont(title.getFont().deriveFont(18f).deriveFont(java.awt.Font.BOLD));
        root.add(title, BorderLayout.NORTH);
        JPanel fields = new JPanel(); fields.setLayout(new javax.swing.BoxLayout(fields, javax.swing.BoxLayout.Y_AXIS));
        JPanel algorithmRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        algorithmRow.add(new JLabel("Thuật toán:")); algorithmRow.add(cbo_algorithm); algorithmRow.add(lbl_hint);
        fields.add(algorithmRow);
        fields.add(new JLabel("Plaintext:")); txt_plaintext.setLineWrap(true); txt_plaintext.setWrapStyleWord(true);
        fields.add(new JScrollPane(txt_plaintext));
        JPanel keyRow = new JPanel(new FlowLayout(FlowLayout.LEFT)); keyRow.add(new JLabel("Key:")); keyRow.add(txt_key);
        fields.add(keyRow);
        fields.add(new JLabel("Ciphertext:")); txt_ciphertext.setLineWrap(true); txt_ciphertext.setWrapStyleWord(true);
        fields.add(new JScrollPane(txt_ciphertext));
        root.add(fields, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(6, 6));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton encrypt = new JButton("Encrypt"), decrypt = new JButton("Decrypt");
        JButton open = new JButton("Open File"), save = new JButton("Save File");
        JButton sql = new JButton("Kết nối SQL Server"), history = new JButton("Xem lịch sử");
        encrypt.addActionListener(e -> transform(true)); decrypt.addActionListener(e -> transform(false));
        open.addActionListener(e -> { String path = FileTextIO.openText(this, txt_ciphertext); if (path != null) lbl_status.setText("Đã mở tệp: " + path); });
        save.addActionListener(e -> { String path = FileTextIO.saveText(this, txt_ciphertext, "ciphertext.txt"); if (path != null) lbl_status.setText("Đã lưu tệp: " + path); });
        sql.addActionListener(e -> new frm_KetNoiSQL().setVisible(true));
        history.addActionListener(e -> new frm_LichSu().setVisible(true));
        buttons.add(encrypt); buttons.add(decrypt); buttons.add(open); buttons.add(save); buttons.add(sql); buttons.add(history);
        bottom.add(buttons, BorderLayout.NORTH); bottom.add(lbl_status, BorderLayout.SOUTH);
        root.add(bottom, BorderLayout.SOUTH); add(root, BorderLayout.CENTER);
        cbo_algorithm.addActionListener(e -> updateSampleKey());
        pack(); setMinimumSize(new java.awt.Dimension(690, 440)); setLocationRelativeTo(null);
    }

    private void updateSampleKey() {
        String algorithm = (String) cbo_algorithm.getSelectedItem();
        String sample = CipherTongHop.sampleKey(algorithm);
        txt_key.setText(sample); lbl_hint.setText("Khóa mẫu: " + sample);
    }
    private void transform(boolean encrypt) {
        String algorithm = (String) cbo_algorithm.getSelectedItem();
        String input = encrypt ? txt_plaintext.getText() : txt_ciphertext.getText();
        try {
            String result = encrypt ? CipherTongHop.encrypt(algorithm, input, txt_key.getText())
                    : CipherTongHop.decrypt(algorithm, input, txt_key.getText());
            if (encrypt) txt_ciphertext.setText(result); else txt_plaintext.setText(result);
            String saved = HistoryDao.tryInsert(algorithm, encrypt ? "ENCRYPT" : "DECRYPT", input, result);
            lbl_status.setText((encrypt ? "Đã mã hóa " : "Đã giải mã ") + algorithm + ". " + saved);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dữ liệu không hợp lệ", JOptionPane.ERROR_MESSAGE);
        }
    }
}
