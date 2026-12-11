package week_01;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

public final class frm_Menu extends JFrame {
    public frm_Menu() {
        super("LAB 1 - Mã hóa đối xứng cổ điển"); setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(10, 10)); root.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 20, 24));
        JLabel title = new JLabel("LAB 1 - MÃ HÓA ĐỐI XỨNG CỔ ĐIỂN", JLabel.CENTER);
        title.setFont(title.getFont().deriveFont(20f).deriveFont(java.awt.Font.BOLD)); root.add(title, BorderLayout.NORTH);
        JPanel buttons = new JPanel(new GridLayout(0, 2, 12, 10));
        add(buttons, "1.1 Caesar", frm_Caesar::new); add(buttons, "1.2 Vigenère", frm_Vigenere::new);
        add(buttons, "1.3 Rail Fence", frm_RailFence::new); add(buttons, "1.4 Playfair", frm_Playfair::new);
        add(buttons, "1.5 Transposition", frm_Transposition::new); add(buttons, "1.6 Autokey", frm_Autokey::new);
        add(buttons, "Nâng cao 01 - Tổng hợp", frm_TongHop::new); add(buttons, "Nâng cao 02 - Tấn công", frm_TanCong::new);
        add(buttons, "Kết nối SQL Server", frm_KetNoiSQL::new);
        root.add(buttons, BorderLayout.CENTER);
        root.add(new JLabel("Mỗi form mở ra là một cửa sổ riêng; đóng form con không làm tắt chương trình.", JLabel.CENTER), BorderLayout.SOUTH);
        setContentPane(root); pack(); setMinimumSize(new java.awt.Dimension(660, 370)); setLocationRelativeTo(null);
    }
    private static void add(JPanel panel, String label, java.util.function.Supplier<JFrame> factory) {
        JButton button = new JButton(label); button.addActionListener(e -> factory.get().setVisible(true)); panel.add(button);
    }
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> new frm_Menu().setVisible(true));
    }
}
