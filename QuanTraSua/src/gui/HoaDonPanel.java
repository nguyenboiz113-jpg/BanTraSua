package gui;

import model.ChiTietHoaDon;
import model.HoaDon;
import model.Mon;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class HoaDonPanel extends JPanel {

    // Thông tin hóa đơn
    private JTextField txtMaHD, txtNgay, txtTenKH, txtSDT;
    private JComboBox<String> cboBan;

    // Chọn món
    private JComboBox<Mon> cboMon;
    private JRadioButton rdoM, rdoL;
    private ButtonGroup groupSize;
    private JComboBox<String> cboDuong, cboDa;
    private JCheckBox chkTranChau, chkPudding, chkThach, chkKemCheese;
    private JSpinner spnSoLuong;
    private JButton btnThemVaoHD;

    // Bảng chi tiết
    private JTable tableHD;
    private DefaultTableModel modelHD;

    // Tổng kết
    private JLabel lblTamTinh, lblGiamGia, lblTongTien;
    private JButton btnThanhToan, btnXoaMon, btnHuyHD;

    private JPanel chonMonPanel; // panel chọn món, ghép chung với bảng trong centerPanel

    private final HoaDon hoaDon = new HoaDon();
    private final List<Mon> danhSachMon;
    private final NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));

    private static final double PHU_THU_SIZE_L = 5000;
    private static final double GIA_TRAN_CHAU = 5000;
    private static final double GIA_PUDDING = 7000;
    private static final double GIA_THACH = 5000;
    private static final double GIA_KEM_CHEESE = 10000;

    private int soHoaDon = 1;

    public HoaDonPanel(List<Mon> danhSachMon) {
        this.danhSachMon = danhSachMon;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        initThongTinPanel();
        initChonMonPanel();
        initTablePanel();
        initTongKetPanel();
        initEvents();

        taoMaHoaDonMoi();
    }

    // ---------- UI ----------

    private void initThongTinPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Thông tin hóa đơn"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Mã hóa đơn:"), gbc);
        gbc.gridx = 1;
        txtMaHD = new JTextField(10);
        txtMaHD.setEditable(false);
        panel.add(txtMaHD, gbc);

        gbc.gridx = 2;
        panel.add(new JLabel("Ngày:"), gbc);
        gbc.gridx = 3;
        txtNgay = new JTextField(10);
        txtNgay.setEditable(false);
        txtNgay.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        panel.add(txtNgay, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Khách hàng:"), gbc);
        gbc.gridx = 1;
        txtTenKH = new JTextField(15);
        panel.add(txtTenKH, gbc);

        gbc.gridx = 2;
        panel.add(new JLabel("SĐT:"), gbc);
        gbc.gridx = 3;
        txtSDT = new JTextField(15);
        panel.add(txtSDT, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Bàn:"), gbc);
        gbc.gridx = 1;
        String[] danhSachBan = new String[10];
        for (int i = 0; i < 10; i++) danhSachBan[i] = String.format("%02d", i + 1);
        cboBan = new JComboBox<>(danhSachBan);
        panel.add(cboBan, gbc);

        add(panel, BorderLayout.NORTH);
    }

    private void initChonMonPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        chonMonPanel = panel;
        panel.setBorder(BorderFactory.createTitledBorder("Chọn món"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Chọn món:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3;
        cboMon = new JComboBox<>();
        refreshComboMon();
        panel.add(cboMon, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Size:"), gbc);
        gbc.gridx = 1;
        JPanel sizePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        rdoM = new JRadioButton("M", true);
        rdoL = new JRadioButton("L (+5.000)");
        groupSize = new ButtonGroup();
        groupSize.add(rdoM);
        groupSize.add(rdoL);
        sizePanel.add(rdoM);
        sizePanel.add(rdoL);
        panel.add(sizePanel, gbc);

        gbc.gridx = 2;
        panel.add(new JLabel("Số lượng:"), gbc);
        gbc.gridx = 3;
        spnSoLuong = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
        panel.add(spnSoLuong, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Đường:"), gbc);
        gbc.gridx = 1;
        cboDuong = new JComboBox<>(new String[]{"100%", "70%", "50%", "30%", "0%"});
        panel.add(cboDuong, gbc);

        gbc.gridx = 2;
        panel.add(new JLabel("Đá:"), gbc);
        gbc.gridx = 3;
        cboDa = new JComboBox<>(new String[]{"100%", "70%", "50%", "30%", "0%"});
        panel.add(cboDa, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Topping:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3;
        JPanel toppingPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        chkTranChau = new JCheckBox("Trân châu (+5.000)");
        chkPudding = new JCheckBox("Pudding (+7.000)");
        chkThach = new JCheckBox("Thạch trái cây (+5.000)");
        chkKemCheese = new JCheckBox("Kem cheese (+10.000)");
        toppingPanel.add(chkTranChau);
        toppingPanel.add(chkPudding);
        toppingPanel.add(chkThach);
        toppingPanel.add(chkKemCheese);
        panel.add(toppingPanel, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 4;
        btnThemVaoHD = new JButton("Thêm vào hóa đơn");
        panel.add(btnThemVaoHD, gbc);

        // Chưa add vào layout tổng ở đây — sẽ được ghép chung với bảng trong initTablePanel()
    }

    private void initTablePanel() {
        String[] columns = {"Món", "SL", "Đơn giá", "Thành tiền"};
        modelHD = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableHD = new JTable(modelHD);
        tableHD.setRowHeight(24);
        JScrollPane scrollPane = new JScrollPane(tableHD);
        scrollPane.setPreferredSize(new Dimension(100, 180));
        scrollPane.setBorder(BorderFactory.createTitledBorder("Chi tiết hóa đơn"));

        // Ghép panel "Chọn món" (NORTH) và bảng chi tiết (CENTER) vào 1 khối duy nhất
        JPanel centerHolder = new JPanel(new BorderLayout());
        centerHolder.add(chonMonPanel, BorderLayout.NORTH);
        centerHolder.add(scrollPane, BorderLayout.CENTER);

        add(centerHolder, BorderLayout.CENTER);
    }

    private void initTongKetPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel infoPanel = new JPanel(new GridLayout(3, 1));
        lblTamTinh = new JLabel("Tạm tính: 0");
        lblGiamGia = new JLabel("Giảm giá: 0");
        lblTongTien = new JLabel("Tổng tiền: 0");
        lblTongTien.setFont(lblTongTien.getFont().deriveFont(Font.BOLD, 14f));
        infoPanel.add(lblTamTinh);
        infoPanel.add(lblGiamGia);
        infoPanel.add(lblTongTien);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnThanhToan = new JButton("Thanh toán");
        btnXoaMon = new JButton("Xóa món");
        btnHuyHD = new JButton("Hủy hóa đơn");
        buttonPanel.add(btnThanhToan);
        buttonPanel.add(btnXoaMon);
        buttonPanel.add(btnHuyHD);

        panel.add(infoPanel, BorderLayout.WEST);
        panel.add(buttonPanel, BorderLayout.EAST);

        add(panel, BorderLayout.SOUTH);
    }

    private void initEvents() {
        btnThemVaoHD.addActionListener(e -> themMonVaoHoaDon());
        btnXoaMon.addActionListener(e -> xoaMonKhoiHoaDon());
        btnThanhToan.addActionListener(e -> thanhToan());
        btnHuyHD.addActionListener(e -> huyHoaDon());
    }

    // ---------- Logic ----------

    private void refreshComboMon() {
        cboMon.removeAllItems();
        for (Mon m : danhSachMon) {
            cboMon.addItem(m);
        }
    }

    private double tinhPhuThuSize() {
        return rdoL.isSelected() ? PHU_THU_SIZE_L : 0;
    }

    private double tinhTienToppingMotPhan() {
        double tien = 0;
        if (chkTranChau.isSelected()) tien += GIA_TRAN_CHAU;
        if (chkPudding.isSelected()) tien += GIA_PUDDING;
        if (chkThach.isSelected()) tien += GIA_THACH;
        if (chkKemCheese.isSelected()) tien += GIA_KEM_CHEESE;
        return tien;
    }

    private String moTaTopping() {
        StringBuilder sb = new StringBuilder();
        if (chkTranChau.isSelected()) sb.append("Trân châu, ");
        if (chkPudding.isSelected()) sb.append("Pudding, ");
        if (chkThach.isSelected()) sb.append("Thạch, ");
        if (chkKemCheese.isSelected()) sb.append("Kem cheese, ");
        if (sb.length() > 0) sb.setLength(sb.length() - 2);
        return sb.toString();
    }

    private void themMonVaoHoaDon() {
        if (danhSachMon.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Chưa có món nào! Vui lòng thêm món trước.", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Mon mon = (Mon) cboMon.getSelectedItem();
        if (mon == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn món!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int soLuong = (Integer) spnSoLuong.getValue();
        if (soLuong <= 0) {
            JOptionPane.showMessageDialog(this, "Số lượng phải lớn hơn 0!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String size = rdoL.isSelected() ? "L" : "M";
        double phuThuSize = tinhPhuThuSize();
        double tienTopping = tinhTienToppingMotPhan();
        String toppingText = moTaTopping();

        ChiTietHoaDon ct = new ChiTietHoaDon(mon, soLuong, size, phuThuSize, tienTopping, toppingText);
        hoaDon.themChiTiet(ct);

        modelHD.addRow(new Object[]{
                ct.getTenHienThi(),
                ct.getSoLuong(),
                currencyFormat.format(mon.getDonGia()),
                currencyFormat.format(ct.tinhThanhTien())
        });

        capNhatTongKet();
        resetChonMonForm();
    }

    private void xoaMonKhoiHoaDon() {
        int row = tableHD.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn dòng cần xóa!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        hoaDon.xoaChiTiet(row);
        modelHD.removeRow(row);
        capNhatTongKet();
    }

    private void capNhatTongKet() {
        double tamTinh = hoaDon.tinhTamTinh();
        double giamGia = hoaDon.tinhGiamGia();
        double tongTien = hoaDon.tinhTongTien();

        lblTamTinh.setText("Tạm tính: " + currencyFormat.format(tamTinh));
        lblGiamGia.setText("Giảm giá (" + (int) (hoaDon.tinhPhanTramGiam() * 100) + "%): " + currencyFormat.format(giamGia));
        lblTongTien.setText("Tổng tiền: " + currencyFormat.format(tongTien));
    }

    private boolean validateThanhToan() {
        if (txtTenKH.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên khách hàng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (cboBan.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn bàn!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (hoaDon.getChiTiet().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hóa đơn chưa có món nào!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private void thanhToan() {
        if (!validateThanhToan()) return;

        hoaDon.setMaHoaDon(txtMaHD.getText());
        hoaDon.setTenKhachHang(txtTenKH.getText().trim());
        hoaDon.setSoDienThoai(txtSDT.getText().trim());
        hoaDon.setBan((String) cboBan.getSelectedItem());

        StringBuilder sb = new StringBuilder();
        sb.append("===============================\n");
        sb.append("      HÓA ĐƠN TRÀ SỮA\n");
        sb.append("===============================\n");
        sb.append("Mã hóa đơn: ").append(hoaDon.getMaHoaDon()).append("\n");
        sb.append("Khách hàng: ").append(hoaDon.getTenKhachHang()).append("\n");
        sb.append("Bàn: ").append(hoaDon.getBan()).append("\n");
        sb.append("-------------------------------\n");
        for (ChiTietHoaDon ct : hoaDon.getChiTiet()) {
            sb.append(String.format("%-20s x%-3d %12s%n",
                    ct.getTenHienThi(), ct.getSoLuong(), currencyFormat.format(ct.tinhThanhTien())));
        }
        sb.append("-------------------------------\n");
        sb.append("Tạm tính: ").append(currencyFormat.format(hoaDon.tinhTamTinh())).append("\n");
        sb.append("Giảm giá: ").append(currencyFormat.format(hoaDon.tinhGiamGia())).append("\n");
        sb.append("-------------------------------\n");
        sb.append("TỔNG TIỀN: ").append(currencyFormat.format(hoaDon.tinhTongTien())).append("\n");
        sb.append("===============================\n");
        sb.append("     CẢM ƠN QUÝ KHÁCH!\n");
        sb.append("===============================");

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JOptionPane.showMessageDialog(this, new JScrollPane(textArea), "Hóa đơn thanh toán", JOptionPane.INFORMATION_MESSAGE);

        huyHoaDon();
    }

    private void huyHoaDon() {
        hoaDon.xoaHetChiTiet();
        modelHD.setRowCount(0);
        txtTenKH.setText("");
        txtSDT.setText("");
        cboBan.setSelectedIndex(0);
        resetChonMonForm();
        capNhatTongKet();
        taoMaHoaDonMoi();
    }

    private void resetChonMonForm() {
        rdoM.setSelected(true);
        cboDuong.setSelectedIndex(0);
        cboDa.setSelectedIndex(0);
        chkTranChau.setSelected(false);
        chkPudding.setSelected(false);
        chkThach.setSelected(false);
        chkKemCheese.setSelected(false);
        spnSoLuong.setValue(1);
    }

    private void taoMaHoaDonMoi() {
        txtMaHD.setText(String.format("HD%03d", soHoaDon++));
    }

    // Gọi lại khi MonPanel thay đổi danh sách món (nếu cần refresh combo)
    public void refreshDanhSachMon() {
        refreshComboMon();
    }
}
