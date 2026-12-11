package week_01;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public final class frm_KetNoiSQL extends JFrame {
    private final JTextField txt_server = new JTextField("LAPTOP-PV3DT046\\DATT", 22);
    private final JTextField txt_port = new JTextField("14333", 10);
    private final JTextField txt_database = new JTextField("LAB1_MaHoaCoDien", 22);
    private final JTextField txt_user = new JTextField("lab1_user", 22);
    private final JPasswordField txt_password = new JPasswordField(22);
    private final JLabel lbl_status = new JLabel("Chưa kết nối.");

    public frm_KetNoiSQL() {
        super("Kết nối Microsoft SQL Server"); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(8, 8)); root.setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));
        JLabel title = new JLabel("KẾT NỐI MICROSOFT SQL SERVER"); title.setFont(title.getFont().deriveFont(18f).deriveFont(java.awt.Font.BOLD));
        root.add(title, BorderLayout.NORTH);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Server:")); form.add(txt_server); form.add(new JLabel("Port:")); form.add(txt_port);
        form.add(new JLabel("Database:")); form.add(txt_database); form.add(new JLabel("User:")); form.add(txt_user);
        form.add(new JLabel("Password:")); form.add(txt_password); root.add(form, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout(8, 8)); JPanel buttons = new JPanel();
        JButton test = new JButton("Test Connection"), history = new JButton("Xem lịch sử");
        test.addActionListener(e -> testConnection()); history.addActionListener(e -> new frm_LichSu().setVisible(true));
        buttons.add(test); buttons.add(history); bottom.add(buttons, BorderLayout.NORTH); bottom.add(lbl_status, BorderLayout.SOUTH);
        root.add(bottom, BorderLayout.SOUTH); setContentPane(root); pack(); setLocationRelativeTo(null);
    }
    private void testConnection() {
        try {
            int port = Integer.parseInt(txt_port.getText().trim());
            DbConfig.set(txt_server.getText().trim(), port, txt_database.getText().trim(), txt_user.getText().trim(), txt_password.getPassword());
            lbl_status.setText("<html>" + DbConfig.test() + "</html>");
        } catch (Exception ex) {
            DbConfig.clear(); lbl_status.setText("<html>Kết nối thất bại: " + ex.getMessage() + "</html>");
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không kết nối được SQL Server", JOptionPane.ERROR_MESSAGE);
        }
    }
}
