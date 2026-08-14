package model;

import java.util.ArrayList;
import java.util.List;

public class HoaDon {
    private String maHoaDon;
    private String tenKhachHang;
    private String soDienThoai;
    private String ban;
    private List<ChiTietHoaDon> chiTiet = new ArrayList<>();

    public String getMaHoaDon() {
        return maHoaDon;
    }

    public void setMaHoaDon(String maHoaDon) {
        this.maHoaDon = maHoaDon;
    }

    public String getTenKhachHang() {
        return tenKhachHang;
    }

    public void setTenKhachHang(String tenKhachHang) {
        this.tenKhachHang = tenKhachHang;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getBan() {
        return ban;
    }

    public void setBan(String ban) {
        this.ban = ban;
    }

    public List<ChiTietHoaDon> getChiTiet() {
        return chiTiet;
    }

    public void themChiTiet(ChiTietHoaDon ct) {
        chiTiet.add(ct);
    }

    public void xoaChiTiet(int index) {
        if (index >= 0 && index < chiTiet.size()) {
            chiTiet.remove(index);
        }
    }

    public void xoaHetChiTiet() {
        chiTiet.clear();
    }

    public double tinhTamTinh() {
        double tong = 0;
        for (ChiTietHoaDon ct : chiTiet) {
            tong += ct.tinhThanhTien();
        }
        return tong;
    }

    // Trả về % giảm giá (0.0 - 0.15) dựa theo mốc tạm tính
    public double tinhPhanTramGiam() {
        double tamTinh = tinhTamTinh();
        if (tamTinh >= 500_000) {
            return 0.15;
        } else if (tamTinh >= 200_000) {
            return 0.10;
        } else if (tamTinh >= 100_000) {
            return 0.05;
        } else {
            return 0.0;
        }
    }

    public double tinhGiamGia() {
        return tinhTamTinh() * tinhPhanTramGiam();
    }

    public double tinhTongTien() {
        return tinhTamTinh() - tinhGiamGia();
    }
}
