package week_02;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

public final class frm_Menu extends JFrame {
    public frm_Menu() {
        super("LAB 2 - Mã hóa đối xứng hiện đại"); setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(10, 10)); root.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 20, 24));
        JLabel title = new JLabel("LAB 2 - MÃ HÓA ĐỐI XỨNG HIỆN ĐẠI", JLabel.CENTER); title.setFont(title.getFont().deriveFont(20f).deriveFont(java.awt.Font.BOLD)); root.add(title, BorderLayout.NORTH);
        JPanel buttons = new JPanel(new GridLayout(0, 2, 12, 10));
        add(buttons, "2.1 DES", frm_DES::new); add(buttons, "2.2 TripleDES", frm_TripleDES::new);
        add(buttons, "2.3 AES + Login", frm_AES::new); add(buttons, "2.4 RC4", frm_RC4::new);
        add(buttons, "2.5 Twofish", frm_Twofish::new); add(buttons, "2.6 Nâng cao - AES - CTR", frm_AES_CTR::new);
        add(buttons, "Kết nối SQL Server", frm_KetNoiSQL::new); add(buttons, "Xem lịch sử", frm_LichSu::new);
        root.add(buttons, BorderLayout.CENTER);
        JPanel foot = new JPanel(new BorderLayout(8, 4));
        JLabel note = new JLabel("Bài nâng cao 02 (AES-CBC) chạy bằng Python: aes_cbc_gui.py");
        JButton runPython = new JButton("Chạy AES-CBC Python"); runPython.addActionListener(e -> runPython());
        foot.add(note, BorderLayout.CENTER); foot.add(runPython, BorderLayout.EAST); root.add(foot, BorderLayout.SOUTH);
        setContentPane(root); pack(); setMinimumSize(new java.awt.Dimension(680, 390)); setLocationRelativeTo(null);
    }
    private static void add(JPanel panel, String text, java.util.function.Supplier<JFrame> factory) {
        JButton button = new JButton(text); button.addActionListener(e -> factory.get().setVisible(true)); panel.add(button);
    }
    private void runPython() {
        try {
            java.nio.file.Path script = java.nio.file.Path.of("aes_cbc_gui.py").toAbsolutePath();
            if (!java.nio.file.Files.exists(script)) { JOptionPane.showMessageDialog(this, "Không tìm thấy " + script); return; }
            new ProcessBuilder("py", script.toString()).directory(script.getParent().toFile()).start();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Không chạy được Python: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
    }
    public static void main(String[] args) { javax.swing.SwingUtilities.invokeLater(() -> new frm_Menu().setVisible(true)); }
}
