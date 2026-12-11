package week_01;

import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

public final class frm_LichSu extends JFrame {
    private final JTable tbl_history = new JTable(HistoryDao.emptyModel());
    private final JLabel lbl_status = new JLabel("Đang tải...");
    public frm_LichSu() {
        super("Lịch sử thao tác (SQL Server)"); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        JLabel title = new JLabel("LỊCH SỬ THAO TÁC - BẢNG DBO.HISTORY");
        title.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 4, 12));
        title.setFont(title.getFont().deriveFont(18f).deriveFont(java.awt.Font.BOLD)); add(title, BorderLayout.NORTH);
        add(new JScrollPane(tbl_history), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout()); JButton refresh = new JButton("Tải lại");
        refresh.addActionListener(e -> loadData()); bottom.add(refresh, BorderLayout.WEST); bottom.add(lbl_status, BorderLayout.CENTER);
        bottom.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 12, 10, 12)); add(bottom, BorderLayout.SOUTH);
        setSize(900, 400); setLocationRelativeTo(null); loadData();
    }
    private void loadData() {
        try {
            tbl_history.setModel(HistoryDao.loadLatest(50));
            lbl_status.setText("Đã tải " + tbl_history.getRowCount() + " dòng mới nhất từ dbo.history.");
        } catch (java.sql.SQLException ex) {
            lbl_status.setText("Không đọc được lịch sử: " + ex.getMessage());
        }
    }
}
