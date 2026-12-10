package DomainModels;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class HoaDon {

    private int id;
    private String maHoaDon;
    private LocalDateTime ngayTao;
    private LocalDateTime ngayThanhToan;
    private NhanVien nhanVien;
    private KhachHang khachHang;
    private BigDecimal tongTien;
    private BigDecimal tienThanhToan;
    private String phuongThucTT;
    private String trangThai;
    private Integer idKhuyenMai;
    private String maKhuyenMai;
    private BigDecimal tongTienGiam = BigDecimal.ZERO;

    public HoaDon() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getMaHoaDon() { return maHoaDon; }
    public void setMaHoaDon(String maHoaDon) { this.maHoaDon = maHoaDon; }
    public LocalDateTime getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDateTime ngayTao) { this.ngayTao = ngayTao; }
    public LocalDateTime getNgayThanhToan() { return ngayThanhToan; }
    public void setNgayThanhToan(LocalDateTime ngayThanhToan) { this.ngayThanhToan = ngayThanhToan; }
    public NhanVien getNhanVien() { return nhanVien; }
    public void setNhanVien(NhanVien nhanVien) { this.nhanVien = nhanVien; }
    public KhachHang getKhachHang() { return khachHang; }
    public void setKhachHang(KhachHang khachHang) { this.khachHang = khachHang; }
    public BigDecimal getTongTien() { return tongTien; }
    public void setTongTien(BigDecimal tongTien) { this.tongTien = tongTien; }
    public BigDecimal getTienThanhToan() { return tienThanhToan; }
    public void setTienThanhToan(BigDecimal tienThanhToan) { this.tienThanhToan = tienThanhToan; }
    public String getPhuongThucTT() { return phuongThucTT; }
    public void setPhuongThucTT(String phuongThucTT) { this.phuongThucTT = phuongThucTT; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public Integer getIdKhuyenMai() { return idKhuyenMai; }
    public void setIdKhuyenMai(Integer idKhuyenMai) { this.idKhuyenMai = idKhuyenMai; }
    public String getMaKhuyenMai() { return maKhuyenMai; }
    public void setMaKhuyenMai(String maKhuyenMai) { this.maKhuyenMai = maKhuyenMai; }
    public BigDecimal getTongTienGiam() { return tongTienGiam; }
    public void setTongTienGiam(BigDecimal tongTienGiam) {
        this.tongTienGiam = tongTienGiam == null ? BigDecimal.ZERO : tongTienGiam;
    }
}
