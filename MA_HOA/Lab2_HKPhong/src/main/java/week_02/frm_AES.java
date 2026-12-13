package week_02;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public final class frm_AES extends JFrame {
    private final JTextField txt_username = new JTextField("sinhvien01", 16);
    private final JPasswordField txt_password = new JPasswordField(16);
    private final JTextField txt_ticket = new JTextField(36), txt_key = new JTextField(24);
    private final JTextArea txt_plaintext = new JTextArea(3, 58), txt_ciphertext = new JTextArea(3, 58);
    private final JLabel lbl_status = new JLabel("Sẵn sàng.");
    private String currentUser;

    public frm_AES() {
        super("AES Cipher - Register / Login"); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(8, 8)); root.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));
        JLabel title = new JLabel("AES-GCM - ĐĂNG KÝ / ĐĂNG NHẬP (SQL SERVER)"); title.setFont(title.getFont().deriveFont(18f).deriveFont(java.awt.Font.BOLD)); root.add(title, BorderLayout.NORTH);
        JPanel fields = new JPanel(); fields.setLayout(new javax.swing.BoxLayout(fields, javax.swing.BoxLayout.Y_AXIS));
        JPanel username = new JPanel(new FlowLayout(FlowLayout.LEFT)); username.add(new JLabel("Username:")); username.add(txt_username);
        username.add(new JLabel("Password:")); username.add(txt_password); username.add(new JLabel("(ít nhất 8 ký tự)")); fields.add(username);
        JPanel auth = new JPanel(new FlowLayout(FlowLayout.LEFT)); JButton sql = new JButton("Kết nối SQL Server"), register = new JButton("Register"), login = new JButton("Login");
        auth.add(sql); auth.add(register); auth.add(login); fields.add(auth);
        JPanel ticket = new JPanel(new FlowLayout(FlowLayout.LEFT)); txt_ticket.setEditable(false); ticket.add(new JLabel("Ticket:")); ticket.add(txt_ticket); fields.add(ticket);
        fields.add(new JLabel("Plaintext:")); txt_plaintext.setLineWrap(true); txt_plaintext.setWrapStyleWord(true); fields.add(new JScrollPane(txt_plaintext));
        JPanel aesKey = new JPanel(new FlowLayout(FlowLayout.LEFT)); aesKey.add(new JLabel("Key AES:")); aesKey.add(txt_key); aesKey.add(new JLabel("Mật khẩu để tạo khóa AES-256")); fields.add(aesKey);
        fields.add(new JLabel("Ciphertext:")); txt_ciphertext.setLineWrap(true); txt_ciphertext.setWrapStyleWord(true); fields.add(new JScrollPane(txt_ciphertext));
        root.add(fields, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout(6, 6)); JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton encrypt = new JButton("Encrypt"), decrypt = new JButton("Decrypt"), save = new JButton("Save File"), open = new JButton("Open File");
        actions.add(encrypt); actions.add(decrypt); actions.add(save); actions.add(open); bottom.add(actions, BorderLayout.NORTH); bottom.add(lbl_status, BorderLayout.SOUTH); root.add(bottom, BorderLayout.SOUTH);
        sql.addActionListener(e -> new frm_KetNoiSQL().setVisible(true));
        register.addActionListener(e -> register()); login.addActionListener(e -> login()); encrypt.addActionListener(e -> transform(true)); decrypt.addActionListener(e -> transform(false));
        save.addActionListener(e -> { String path = FileTextIO.saveText(this, txt_ciphertext, "aes_ciphertext.txt"); if (path != null) lbl_status.setText("Đã lưu tệp: " + path); });
        open.addActionListener(e -> { String path = FileTextIO.openText(this, txt_ciphertext); if (path != null) lbl_status.setText("Đã mở tệp: " + path); });
        setContentPane(root); pack(); setMinimumSize(new java.awt.Dimension(700, 500)); setLocationRelativeTo(null);
    }
    private void register() {
        char[] password = txt_password.getPassword(); String user = txt_username.getText().trim();
        try {
            UserDao.register(user, password); HistoryDao.tryInsert("AES", "REGISTER", user, 0, 0);
            lbl_status.setText("Register thành công: " + user + ". Bấm Login để đăng nhập.");
        } catch (IllegalArgumentException ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Dữ liệu không hợp lệ", JOptionPane.ERROR_MESSAGE); }
        catch (java.sql.SQLException ex) { JOptionPane.showMessageDialog(this, "Lỗi SQL Server: " + ex.getMessage(), "Lỗi SQL Server", JOptionPane.ERROR_MESSAGE); }
        finally { Arrays.fill(password, '\0'); }
    }
    private void login() {
        char[] password = txt_password.getPassword(); String user = txt_username.getText().trim();
        try {
            if (UserDao.login(user, password)) {
                currentUser = user; txt_ticket.setText(UserDao.newTicket()); HistoryDao.tryInsert("AES", "LOGIN", user, 0, 0);
                lbl_status.setText("Login thành công: " + user + ". Có thể dùng Encrypt/Decrypt.");
            } else {
                currentUser = null; txt_ticket.setText("");
                JOptionPane.showMessageDialog(this, "Sai username hoặc mật khẩu.", "Login thất bại", JOptionPane.ERROR_MESSAGE);
            }
        } catch (java.sql.SQLException ex) { JOptionPane.showMessageDialog(this, "Lỗi SQL Server: " + ex.getMessage(), "Lỗi SQL Server", JOptionPane.ERROR_MESSAGE); }
        finally { Arrays.fill(password, '\0'); }
    }
    private void transform(boolean encrypt) {
        if (currentUser == null) { JOptionPane.showMessageDialog(this, "Hãy Login trước khi dùng AES."); return; }
        String input = encrypt ? txt_plaintext.getText() : txt_ciphertext.getText();
        if (input.isEmpty()) { JOptionPane.showMessageDialog(this, encrypt ? "Hãy nhập Plaintext trước khi mã hóa." : "Hãy nhập Ciphertext trước khi giải mã."); return; }
        try {
            String output = encrypt ? AESCipher.encrypt(input, txt_key.getText()) : AESCipher.decrypt(input, txt_key.getText());
            if (encrypt) txt_ciphertext.setText(output); else txt_plaintext.setText(output);
            lbl_status.setText("<html>Đã " + (encrypt ? "mã hóa" : "giải mã") + " AES. " + HistoryDao.tryInsert("AES", encrypt ? "ENCRYPT" : "DECRYPT", currentUser, input.length(), output.length()) + "</html>");
        } catch (IllegalArgumentException ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Dữ liệu không hợp lệ", JOptionPane.ERROR_MESSAGE); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, "Giải mã thất bại: sai Key hoặc bản mã bị sửa.\n" + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
    }
}
