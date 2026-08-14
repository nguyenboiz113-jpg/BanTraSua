package gui;

import model.Mon;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MonPanel extends JPanel {

    private JTextField txtMaMon, txtTenMon, txtDonGia;
    private JComboBox<String> cboLoai;
    private JTextField txtTimKiem;
    private JButton btnThem, btnSua, btnXoa, btnLamMoi, btnTim;

    private JTable table;
    private DefaultTableModel tableModel;

    private final List<Mon> danhSachMon = new ArrayList<>();
    private final NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));

    public MonPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        initFormPanel();
        initTable();
        initEvents();

        loadDuLieuMauBanDau();
    }

    private void initFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Thông tin món uống"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Mã món:"), gbc);
        gbc.gridx = 1;
        txtMaMon = new JTextField(15);
        formPanel.add(txtMaMon, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Tên món:"), gbc);
        gbc.gridx = 3;
        txtTenMon = new JTextField(15);
        formPanel.add(txtTenMon, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Loại:"), gbc);
        gbc.gridx = 1;
        cboLoai = new JComboBox<>(new String[]{"Trà sữa", "Trà trái cây", "Cà phê", "Đá xay"});
        formPanel.add(cboLoai, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Đơn giá:"), gbc);
        gbc.gridx = 3;
        txtDonGia = new JTextField(15);
        formPanel.add(txtDonGia, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnThem = new JButton("Thêm");
        btnSua = new JButton("Sửa");
        btnXoa = new JButton("Xóa");
        btnLamMoi = new JButton("Làm mới");
        buttonPanel.add(btnThem);
        buttonPanel.add(btnSua);
        buttonPanel.add(btnXoa);
        buttonPanel.add(btnLamMoi);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        formPanel.add(buttonPanel, gbc);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Tìm kiếm (mã/tên/loại):"));
        txtTimKiem = new JTextField(20);
        btnTim = new JButton("Tìm");
        searchPanel.add(txtTimKiem);
        searchPanel.add(btnTim);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 4;
        formPanel.add(searchPanel, gbc);

        add(formPanel, BorderLayout.NORTH);
    }

    private void initTable() {
        String[] columns = {"Mã món", "Tên món", "Loại", "Đơn giá"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void initEvents() {
        btnThem.addActionListener(e -> themMon());
        btnSua.addActionListener(e -> suaMon());
        btnXoa.addActionListener(e -> xoaMon());
        btnLamMoi.addActionListener(e -> lamMoiForm());
        btnTim.addActionListener(e -> timKiem());

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtMaMon.setText(tableModel.getValueAt(row, 0).toString());
                    txtTenMon.setText(tableModel.getValueAt(row, 1).toString());
                    cboLoai.setSelectedItem(tableModel.getValueAt(row, 2).toString());
                    // Đơn giá lưu dạng đã format tiền -> lấy lại số gốc từ danh sách
                    String ma = tableModel.getValueAt(row, 0).toString();
                    Mon m = timMonTheoMa(ma);
                    if (m != null) {
                        txtDonGia.setText(String.valueOf((long) m.getDonGia()));
                    }
                }
            }
        });
    }

    // ---------- Validate ----------

    private boolean validateInput(boolean isUpdate) {
        String ma = txtMaMon.getText().trim();
        String ten = txtTenMon.getText().trim();
        String giaStr = txtDonGia.getText().trim();

        if (ma.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Mã món không được để trống!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (ten.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tên món không được để trống!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        double gia;
        try {
            gia = Double.parseDouble(giaStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Đơn giá phải là số!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (gia <= 0) {
            JOptionPane.showMessageDialog(this, "Đơn giá phải là số dương!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!isUpdate && timMonTheoMa(ma) != null) {
            JOptionPane.showMessageDialog(this, "Mã món đã tồn tại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    // ---------- CRUD ----------

    private void themMon() {
        if (!validateInput(false)) return;

        Mon mon = new Mon(
                txtMaMon.getText().trim(),
                txtTenMon.getText().trim(),
                (String) cboLoai.getSelectedItem(),
                Double.parseDouble(txtDonGia.getText().trim())
        );
        danhSachMon.add(mon);
        loadTable();
        lamMoiForm();
        JOptionPane.showMessageDialog(this, "Thêm món thành công!");
    }

    private void suaMon() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn món cần sửa!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validateInput(true)) return;

        String maGoc = tableModel.getValueAt(row, 0).toString();
        Mon mon = timMonTheoMa(maGoc);
        if (mon == null) return;

        String maMoi = txtMaMon.getText().trim();
        // Nếu đổi mã món, kiểm tra trùng với món khác
        if (!maMoi.equals(maGoc) && timMonTheoMa(maMoi) != null) {
            JOptionPane.showMessageDialog(this, "Mã món mới đã tồn tại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        mon.setMaMon(maMoi);
        mon.setTenMon(txtTenMon.getText().trim());
        mon.setLoai((String) cboLoai.getSelectedItem());
        mon.setDonGia(Double.parseDouble(txtDonGia.getText().trim()));

        loadTable();
        lamMoiForm();
        JOptionPane.showMessageDialog(this, "Cập nhật món thành công!");
    }

    private void xoaMon() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn món cần xóa!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn xóa món này?", "Xác nhận",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String ma = tableModel.getValueAt(row, 0).toString();
            danhSachMon.removeIf(m -> m.getMaMon().equals(ma));
            loadTable();
            lamMoiForm();
        }
    }

    private void lamMoiForm() {
        txtMaMon.setText("");
        txtTenMon.setText("");
        txtDonGia.setText("");
        cboLoai.setSelectedIndex(0);
        table.clearSelection();
    }

    private void timKiem() {
        String keyword = txtTimKiem.getText().trim().toLowerCase();
        if (keyword.isEmpty()) {
            loadTable();
            return;
        }
        tableModel.setRowCount(0);
        for (Mon m : danhSachMon) {
            if (m.getMaMon().toLowerCase().contains(keyword)
                    || m.getTenMon().toLowerCase().contains(keyword)
                    || m.getLoai().toLowerCase().contains(keyword)) {
                addRowToTable(m);
            }
        }
    }

    // ---------- Helpers ----------

    private Mon timMonTheoMa(String ma) {
        for (Mon m : danhSachMon) {
            if (m.getMaMon().equalsIgnoreCase(ma)) {
                return m;
            }
        }
        return null;
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        for (Mon m : danhSachMon) {
            addRowToTable(m);
        }
    }

    private void addRowToTable(Mon m) {
        tableModel.addRow(new Object[]{
                m.getMaMon(),
                m.getTenMon(),
                m.getLoai(),
                currencyFormat.format(m.getDonGia())
        });
    }

    private void loadDuLieuMauBanDau() {
        danhSachMon.add(new Mon("TS01", "Trà sữa truyền thống", "Trà sữa", 30000));
        danhSachMon.add(new Mon("TS02", "Trà sữa matcha", "Trà sữa", 35000));
        danhSachMon.add(new Mon("TS03", "Trà sữa socola", "Trà sữa", 35000));
        danhSachMon.add(new Mon("TC01", "Trà chanh", "Trà trái cây", 25000));
        danhSachMon.add(new Mon("TC02", "Trà đào", "Trà trái cây", 30000));
        danhSachMon.add(new Mon("TC03", "Trà vải", "Trà trái cây", 30000));
        danhSachMon.add(new Mon("CF01", "Cà phê sữa", "Cà phê", 25000));
        danhSachMon.add(new Mon("DX01", "Matcha đá xay", "Đá xay", 40000));
        loadTable();
    }

    // Cho HoaDonPanel dùng chung danh sách món
    public List<Mon> getDanhSachMon() {
        return danhSachMon;
    }
}
