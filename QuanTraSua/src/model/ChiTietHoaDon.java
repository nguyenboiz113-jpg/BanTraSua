package model;

public class ChiTietHoaDon {
    private Mon mon;
    private int soLuong;
    private String size;         // "M" hoặc "L"
    private double phuThuSize;   // 0 hoặc 5000
    private double tienTopping;  // tổng tiền topping đã chọn (cho 1 phần)
    private String toppingText;  // mô tả topping để hiển thị (vd: "Trân châu, Pudding")

    public ChiTietHoaDon(Mon mon, int soLuong, String size,
                          double phuThuSize, double tienTopping, String toppingText) {
        this.mon = mon;
        this.soLuong = soLuong;
        this.size = size;
        this.phuThuSize = phuThuSize;
        this.tienTopping = tienTopping;
        this.toppingText = toppingText;
    }

    // Thành tiền = SL * (Đơn giá + phụ thu size) + tiền topping (topping tính theo phần, nhân theo SL)
    public double tinhThanhTien() {
        double donGia = mon.getDonGia();
        return soLuong * (donGia + phuThuSize + tienTopping);
    }

    public Mon getMon() {
        return mon;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public String getSize() {
        return size;
    }

    public double getPhuThuSize() {
        return phuThuSize;
    }

    public double getTienTopping() {
        return tienTopping;
    }

    public String getToppingText() {
        return toppingText;
    }

    // Tên hiển thị trên bảng: "Trà sữa matcha (L, Trân châu)"
    public String getTenHienThi() {
        StringBuilder sb = new StringBuilder(mon.getTenMon());
        sb.append(" (").append(size);
        if (toppingText != null && !toppingText.isEmpty()) {
            sb.append(", ").append(toppingText);
        }
        sb.append(")");
        return sb.toString();
    }
}
