package DomainModels;

import java.math.BigDecimal;

public class KhachHang {

    private int id;
    private String maKhachHang;
    private String soDienThoai;
    private String hoTen;
    private boolean trangThai;
    private int diemTichLuy;
    private BigDecimal tongChiTieu = BigDecimal.ZERO;
    private int idHangThanhVien;
    private String tenHangThanhVien;
    private BigDecimal heSoGiamGia = BigDecimal.ZERO;

    public KhachHang() {
    }

    public KhachHang(String maKhachHang, String soDienThoai, String hoTen, boolean trangThai) {
        this.maKhachHang = maKhachHang;
        this.soDienThoai = soDienThoai;
        this.hoTen = hoTen;
        this.trangThai = trangThai;
    }

    public KhachHang(int id, String maKhachHang, String soDienThoai, String hoTen, boolean trangThai) {
        this.id = id;
        this.maKhachHang = maKhachHang;
        this.soDienThoai = soDienThoai;
        this.hoTen = hoTen;
        this.trangThai = trangThai;
    }

    public boolean isTrangThai() {
        return trangThai;
    }

    public void setTrangThai(boolean trangThai) {
        this.trangThai = trangThai;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMaKhachHang() {
        return maKhachHang;
    }

    public void setMaKhachHang(String maKhachHang) {
        this.maKhachHang = maKhachHang;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public int getDiemTichLuy() {
        return diemTichLuy;
    }

    public void setDiemTichLuy(int diemTichLuy) {
        this.diemTichLuy = diemTichLuy;
    }

    public BigDecimal getTongChiTieu() {
        return tongChiTieu;
    }

    public void setTongChiTieu(BigDecimal tongChiTieu) {
        this.tongChiTieu = tongChiTieu == null ? BigDecimal.ZERO : tongChiTieu;
    }

    public int getIdHangThanhVien() {
        return idHangThanhVien;
    }

    public void setIdHangThanhVien(int idHangThanhVien) {
        this.idHangThanhVien = idHangThanhVien;
    }

    public String getTenHangThanhVien() {
        return tenHangThanhVien;
    }

    public void setTenHangThanhVien(String tenHangThanhVien) {
        this.tenHangThanhVien = tenHangThanhVien;
    }

    public BigDecimal getHeSoGiamGia() {
        return heSoGiamGia;
    }

    public void setHeSoGiamGia(BigDecimal heSoGiamGia) {
        this.heSoGiamGia = heSoGiamGia == null ? BigDecimal.ZERO : heSoGiamGia;
    }
}
