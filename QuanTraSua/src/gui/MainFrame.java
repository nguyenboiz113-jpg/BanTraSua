package gui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private JTabbedPane tabbedPane;
    private MonPanel monPanel;
    private HoaDonPanel hoaDonPanel;

    public MainFrame() {
        setTitle("QUẢN LÝ QUÁN TRÀ SỮA");
        setSize(950, 700);
        setMinimumSize(new Dimension(850, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initMenuBar();
        initContent();
    }

    private void initMenuBar() {
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel title = new JLabel("QUẢN LÝ QUÁN TRÀ SỮA", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        topPanel.add(title, BorderLayout.CENTER);

        JButton btnThoat = new JButton("Thoát");
        btnThoat.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Bạn có chắc muốn thoát chương trình?", "Xác nhận",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
        JPanel exitPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        exitPanel.add(btnThoat);
        topPanel.add(exitPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);
    }

    private void initContent() {
        monPanel = new MonPanel();
        hoaDonPanel = new HoaDonPanel(monPanel.getDanhSachMon());

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Quản lý món", monPanel);
        tabbedPane.addTab("Lập hóa đơn", hoaDonPanel);

        // Khi chuyển sang tab hóa đơn, cập nhật lại combobox món (phòng trường hợp vừa thêm/sửa/xóa món)
        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedComponent() == hoaDonPanel) {
                hoaDonPanel.refreshDanhSachMon();
            }
        });

        add(tabbedPane, BorderLayout.CENTER);
    }
}
