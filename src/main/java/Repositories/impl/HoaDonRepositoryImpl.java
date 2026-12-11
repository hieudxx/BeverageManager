package Repositories.impl;

import DomainModels.HoaDon;
import DomainModels.KhachHang;
import DomainModels.NhanVien;
import Repositories.HoaDonRepository;
import Utilities.DBConnect;
import Utilities.JDBC_Helper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class HoaDonRepositoryImpl implements HoaDonRepository {

    private HoaDon mapHoaDon(ResultSet rs) throws SQLException {
        HoaDon hd = new HoaDon();
        hd.setId(rs.getInt("id"));
        hd.setMaHoaDon(rs.getString("ma_hoa_don"));
        hd.setNgayTao(rs.getObject("ngay_tao", LocalDateTime.class));
        hd.setNgayThanhToan(rs.getObject("ngay_thanh_toan", LocalDateTime.class));
        hd.setTrangThai(rs.getString("TrangThaiHD"));
        hd.setTongTien(rs.getBigDecimal("tong_tien"));
        hd.setTienThanhToan(rs.getBigDecimal("tien_thanh_toan"));
        hd.setPhuongThucTT(rs.getString("phuong_thuc_tt"));
        try { hd.setIdKhuyenMai(rs.getInt("id_khuyen_mai")); if (rs.wasNull()) hd.setIdKhuyenMai(null); } catch (SQLException ignored) { }
        try { hd.setTongTienGiam(rs.getBigDecimal("tong_tien_giam")); } catch (SQLException ignored) { }
        try { hd.setMaKhuyenMai(rs.getString("ma_khuyen_mai")); } catch (SQLException ignored) { }

        NhanVien nv = new NhanVien();
        nv.setId(rs.getInt("IDNV"));
        nv.setMaNhanVien(rs.getString("ma_nhan_vien"));
        nv.setTenDangNhap(rs.getString("ten_dang_nhap"));
        nv.setHoTen(rs.getString("HoTenNV"));
        hd.setNhanVien(nv);

        int idKhachHang = rs.getInt("IDKH");
        if (!rs.wasNull()) {
            KhachHang kh = new KhachHang();
            kh.setId(idKhachHang);
            kh.setMaKhachHang(rs.getString("ma_khach_hang"));
            kh.setHoTen(rs.getString("HoTenKH"));
            kh.setSoDienThoai(rs.getString("so_dien_thoai"));
            hd.setKhachHang(kh);
        }
        return hd;
    }

    @Override
    public HoaDon selectByMaHD(String maHD) {
        String query = "SELECT hd.id, hd.ma_hoa_don, nv.id AS IDNV, nv.ma_nhan_vien, "
                + "nv.ten_dang_nhap, nv.ho_ten AS HoTenNV, kh.id AS IDKH, kh.ma_khach_hang, "
                + "kh.ho_ten AS HoTenKH, kh.so_dien_thoai, hd.ngay_tao, hd.ngay_thanh_toan, "
                + "hd.trang_thai AS TrangThaiHD, hd.phuong_thuc_tt, hd.tong_tien, hd.tien_thanh_toan, "
                + "hd.id_khuyen_mai, hd.tong_tien_giam, km.ma_khuyen_mai "
                + "FROM HoaDon hd LEFT JOIN NhanVien nv ON hd.id_nhan_vien = nv.id "
                + "LEFT JOIN KhuyenMai km ON hd.id_khuyen_mai = km.id "
                + "LEFT JOIN KhachHang kh ON hd.id_khach_hang = kh.id WHERE hd.ma_hoa_don = ?";
        try (ResultSet rs = JDBC_Helper.selectTongQuat(query, maHD)) {
            if (rs != null && rs.next()) return mapHoaDon(rs);
        } catch (SQLException ex) { ex.printStackTrace(); }
        return null;
    }

    @Override
    public List<HoaDon> selectByHDChoTT() {
        List<HoaDon> listHD = new ArrayList<>();
        String query = "SELECT hd.id, hd.ma_hoa_don, nv.id AS IDNV, nv.ma_nhan_vien, "
                + "nv.ten_dang_nhap, nv.ho_ten AS HoTenNV, kh.id AS IDKH, kh.ma_khach_hang, "
                + "kh.ho_ten AS HoTenKH, kh.so_dien_thoai, hd.ngay_tao, hd.ngay_thanh_toan, "
                + "hd.trang_thai AS TrangThaiHD, hd.phuong_thuc_tt, hd.tong_tien, hd.tien_thanh_toan, "
                + "hd.id_khuyen_mai, hd.tong_tien_giam, km.ma_khuyen_mai "
                + "FROM HoaDon hd LEFT JOIN NhanVien nv ON hd.id_nhan_vien = nv.id "
                + "LEFT JOIN KhuyenMai km ON hd.id_khuyen_mai = km.id "
                + "LEFT JOIN KhachHang kh ON hd.id_khach_hang = kh.id "
                + "WHERE hd.trang_thai LIKE N'%Chờ thanh toán%' ORDER BY hd.ngay_tao DESC";
        try (ResultSet rs = JDBC_Helper.selectTongQuat(query)) {
            if (rs == null) return listHD;
            while (rs.next()) listHD.add(mapHoaDon(rs));
        } catch (SQLException ex) { ex.printStackTrace(); }
        return listHD;
    }

    @Override
    public List<HoaDon> selectAll() {
        List<HoaDon> listHD = new ArrayList<>();
        String query = "SELECT hd.id, hd.ma_hoa_don, nv.id AS IDNV, nv.ma_nhan_vien, "
                + "nv.ten_dang_nhap, nv.ho_ten AS HoTenNV, kh.id AS IDKH, kh.ma_khach_hang, "
                + "kh.ho_ten AS HoTenKH, kh.so_dien_thoai, hd.ngay_tao, hd.ngay_thanh_toan, "
                + "hd.trang_thai AS TrangThaiHD, hd.phuong_thuc_tt, hd.tong_tien, hd.tien_thanh_toan, "
                + "hd.id_khuyen_mai, hd.tong_tien_giam, km.ma_khuyen_mai "
                + "FROM HoaDon hd LEFT JOIN NhanVien nv ON hd.id_nhan_vien = nv.id "
                + "LEFT JOIN KhuyenMai km ON hd.id_khuyen_mai = km.id "
                + "LEFT JOIN KhachHang kh ON hd.id_khach_hang = kh.id "
                + "ORDER BY hd.ngay_tao DESC";
        try (ResultSet rs = JDBC_Helper.selectTongQuat(query)) {
            if (rs == null) return listHD;
            while (rs.next()) listHD.add(mapHoaDon(rs));
        } catch (SQLException ex) { ex.printStackTrace(); }
        return listHD;
    }

    @Override
    public int update(HoaDon hd) {
        String query = "UPDATE HoaDon SET id_nhan_vien = ?, id_khach_hang = ?, tong_tien = ?, "
                + "tien_thanh_toan = ?, phuong_thuc_tt = ?, trang_thai = ?, "
                + "id_khuyen_mai = ?, tong_tien_giam = ?, ngay_thanh_toan = ? WHERE ma_hoa_don = ?";
        return JDBC_Helper.updateTongQuat(query,
                hd.getNhanVien() != null ? hd.getNhanVien().getId() : null,
                hd.getKhachHang() != null ? hd.getKhachHang().getId() : null,
                hd.getTongTien(), hd.getTienThanhToan(), hd.getPhuongThucTT(),
                hd.getTrangThai(), hd.getIdKhuyenMai(), hd.getTongTienGiam(),
                hd.getNgayThanhToan(), hd.getMaHoaDon());
    }

    @Override
    public int insert(HoaDon hd) {
        String query = "INSERT INTO HoaDon (ma_hoa_don, id_nhan_vien, id_khach_hang, ngay_tao, "
                + "tong_tien, tien_thanh_toan, phuong_thuc_tt, trang_thai) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        return JDBC_Helper.updateTongQuat(query, hd.getMaHoaDon(),
                hd.getNhanVien() != null ? hd.getNhanVien().getId() : null,
                hd.getKhachHang() != null ? hd.getKhachHang().getId() : null,
                hd.getNgayTao(), hd.getTongTien(), hd.getTienThanhToan(),
                hd.getPhuongThucTT(), hd.getTrangThai());
    }

    @Override
    public int updateNoKH(HoaDon hd) {
        String query = "UPDATE HoaDon SET id_nhan_vien = ?, tong_tien = ?, tien_thanh_toan = ?, "
                + "phuong_thuc_tt = ?, trang_thai = ?, ngay_thanh_toan = ? WHERE ma_hoa_don = ?";
        return JDBC_Helper.updateTongQuat(query, hd.getNhanVien().getId(), hd.getTongTien(),
                hd.getTienThanhToan(), hd.getPhuongThucTT(), hd.getTrangThai(), hd.getNgayThanhToan(), hd.getMaHoaDon());
    }

    @Override
    public int thanhToan(HoaDon hd, int diemSuDung) {
        if (hd == null || hd.getTongTien() == null || hd.getTongTien().signum() < 0 || diemSuDung < 0) {
            return 0;
        }

        Integer idKhachHang = hd.getKhachHang() == null ? null : hd.getKhachHang().getId();
        if (idKhachHang == null && diemSuDung > 0) {
            return -2;
        }

        BigDecimal tienThucTra = hd.getTongTien();
        int diemCong = tienThucTra.divide(BigDecimal.valueOf(1000), 0, RoundingMode.DOWN).intValue();
        Connection con = null;
        try {
            con = DBConnect.getConnect();
            con.setAutoCommit(false);

            int idHoaDon;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT id, trang_thai FROM HoaDon WITH (UPDLOCK, HOLDLOCK) WHERE ma_hoa_don = ?")) {
                ps.setString(1, hd.getMaHoaDon());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || !"Chờ thanh toán".equals(rs.getString("trang_thai"))) {
                        con.rollback();
                        return 0;
                    }
                    idHoaDon = rs.getInt("id");
                }
            }

            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT COUNT(*) FROM HoaDonChiTiet WHERE id_hoa_don = ?")) {
                ps.setInt(1, idHoaDon);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || rs.getInt(1) == 0) {
                        con.rollback();
                        return -3;
                    }
                }
            }

            if (idKhachHang != null) {
                String capNhatKhach = "UPDATE KhachHang SET "
                        + "tong_chi_tieu = COALESCE(tong_chi_tieu, 0) + ?, "
                        + "diem_tich_luy = COALESCE(diem_tich_luy, 0) - ? + ?, "
                        + "id_hang_thanh_vien = (SELECT TOP 1 h.id FROM HangThanhVien h "
                        + "WHERE h.tong_chi_tieu_toi_thieu <= "
                        + "COALESCE((SELECT tong_chi_tieu FROM KhachHang WHERE id = ?), 0) + ? "
                        + "ORDER BY h.tong_chi_tieu_toi_thieu DESC) "
                        + "WHERE id = ? AND COALESCE(diem_tich_luy, 0) >= ?";
                try (PreparedStatement ps = con.prepareStatement(capNhatKhach)) {
                    ps.setBigDecimal(1, tienThucTra);
                    ps.setInt(2, diemSuDung);
                    ps.setInt(3, diemCong);
                    ps.setInt(4, idKhachHang);
                    ps.setBigDecimal(5, tienThucTra);
                    ps.setInt(6, idKhachHang);
                    ps.setInt(7, diemSuDung);
                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return -2;
                    }
                }

                if (diemSuDung > 0) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO LichSuTichDiem (id_khach_hang, id_hoa_don, loai_giao_dich, diem_thay_doi, ghi_chu) "
                            + "VALUES (?, ?, N'SU_DUNG_DIEM', ?, N'Sử dụng điểm thanh toán hóa đơn')")) {
                        ps.setInt(1, idKhachHang);
                        ps.setInt(2, idHoaDon);
                        ps.setInt(3, -diemSuDung);
                        ps.executeUpdate();
                    }
                }

                if (diemCong > 0) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO LichSuTichDiem (id_khach_hang, id_hoa_don, loai_giao_dich, diem_thay_doi, ghi_chu) "
                            + "VALUES (?, ?, N'TICH_DIEM', ?, N'Cộng điểm khi thanh toán hóa đơn')")) {
                        ps.setInt(1, idKhachHang);
                        ps.setInt(2, idHoaDon);
                        ps.setInt(3, diemCong);
                        ps.executeUpdate();
                    }
                }
            }

            String capNhatHoaDon = "UPDATE HoaDon SET id_nhan_vien = ?, id_khach_hang = ?, tong_tien = ?, "
                    + "tien_thanh_toan = ?, phuong_thuc_tt = ?, trang_thai = ?, id_khuyen_mai = ?, "
                    + "tong_tien_giam = ?, ngay_thanh_toan = ? WHERE id = ? AND trang_thai = N'Chờ thanh toán'";
            try (PreparedStatement ps = con.prepareStatement(capNhatHoaDon)) {
                ps.setObject(1, hd.getNhanVien() == null ? null : hd.getNhanVien().getId());
                ps.setObject(2, idKhachHang);
                ps.setBigDecimal(3, tienThucTra);
                ps.setBigDecimal(4, hd.getTienThanhToan());
                ps.setString(5, hd.getPhuongThucTT());
                ps.setString(6, "Đã thanh toán");
                ps.setObject(7, hd.getIdKhuyenMai());
                ps.setBigDecimal(8, hd.getTongTienGiam());
                ps.setObject(9, hd.getNgayThanhToan());
                ps.setInt(10, idHoaDon);
                if (ps.executeUpdate() != 1) {
                    con.rollback();
                    return 0;
                }
            }

            con.commit();
            return 1;
        } catch (SQLException ex) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                }
            }
            ex.printStackTrace();
            return -1;
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    @Override
    public int hoanHoaDon(int idHoaDon) {
        Connection con = null;
        try {
            con = DBConnect.getConnect();
            con.setAutoCommit(false);

            int idKhachHang = 0;
            BigDecimal tongTien = BigDecimal.ZERO;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT id_khach_hang, tong_tien, trang_thai FROM HoaDon WITH (UPDLOCK, HOLDLOCK) WHERE id = ?")) {
                ps.setInt(1, idHoaDon);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) { con.rollback(); return -1; }
                    if (!"Đã thanh toán".equals(rs.getString("trang_thai"))) { con.rollback(); return -2; }
                    idKhachHang = rs.getInt("id_khach_hang");
                    if (rs.wasNull()) idKhachHang = 0;
                    BigDecimal tien = rs.getBigDecimal("tong_tien");
                    tongTien = tien == null ? BigDecimal.ZERO : tien;
                }
            }

            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT COUNT(*) FROM LichSuTichDiem WHERE id_hoa_don = ? AND loai_giao_dich = N'HOAN_DIEM'")) {
                ps.setInt(1, idHoaDon);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) { con.rollback(); return -3; }
                }
            }

            int diemDaCong = 0;
            int diemDaDung = 0;
            if (idKhachHang > 0) {
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT diem_thay_doi FROM LichSuTichDiem WHERE id_hoa_don = ? AND loai_giao_dich = N'TICH_DIEM'")) {
                    ps.setInt(1, idHoaDon);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            diemDaCong = rs.getInt("diem_thay_doi");
                        }
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT COALESCE(-SUM(diem_thay_doi), 0) FROM LichSuTichDiem WHERE id_hoa_don = ? AND loai_giao_dich = N'SU_DUNG_DIEM'")) {
                    ps.setInt(1, idHoaDon);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            diemDaDung = rs.getInt(1);
                        }
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE KhachHang SET "
                        + "diem_tich_luy = CASE WHEN COALESCE(diem_tich_luy, 0) - ? + ? < 0 THEN 0 ELSE COALESCE(diem_tich_luy, 0) - ? + ? END, "
                        + "tong_chi_tieu = CASE WHEN COALESCE(tong_chi_tieu, 0) - ? < 0 THEN 0 ELSE COALESCE(tong_chi_tieu, 0) - ? END "
                        + "WHERE id = ?")) {
                    ps.setInt(1, diemDaCong);
                    ps.setInt(2, diemDaDung);
                    ps.setInt(3, diemDaCong);
                    ps.setInt(4, diemDaDung);
                    ps.setBigDecimal(5, tongTien);
                    ps.setBigDecimal(6, tongTien);
                    ps.setInt(7, idKhachHang);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE KhachHang SET id_hang_thanh_vien = "
                        + "(SELECT TOP 1 h.id FROM HangThanhVien h "
                        + "WHERE h.tong_chi_tieu_toi_thieu <= (SELECT tong_chi_tieu FROM KhachHang WHERE id = ?) "
                        + "ORDER BY h.tong_chi_tieu_toi_thieu DESC) WHERE id = ?")) {
                    ps.setInt(1, idKhachHang);
                    ps.setInt(2, idKhachHang);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO LichSuTichDiem (id_khach_hang, id_hoa_don, loai_giao_dich, diem_thay_doi, ghi_chu) "
                        + "VALUES (?, ?, N'HOAN_DIEM', ?, N'Hoàn điểm do hủy/hoàn hóa đơn')")) {
                    ps.setInt(1, idKhachHang);
                    ps.setInt(2, idHoaDon);
                    ps.setInt(3, -diemDaCong);
                    ps.executeUpdate();
                }

                if (diemDaDung > 0) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO LichSuTichDiem (id_khach_hang, id_hoa_don, loai_giao_dich, diem_thay_doi, ghi_chu) "
                            + "VALUES (?, ?, N'HOAN_SU_DUNG_DIEM', ?, N'Hoàn điểm đã sử dụng do hủy/hoàn hóa đơn')")) {
                        ps.setInt(1, idKhachHang);
                        ps.setInt(2, idHoaDon);
                        ps.setInt(3, diemDaDung);
                        ps.executeUpdate();
                    }
                }
            }

            try (PreparedStatement ps = con.prepareStatement("UPDATE HoaDon SET trang_thai = N'Đã hoàn', id_khuyen_mai = NULL, tong_tien_giam = 0 WHERE id = ?")) {
                ps.setInt(1, idHoaDon); ps.executeUpdate();
            }

            con.commit();
            return 1;
        } catch (SQLException ex) {
            if (con != null) try { con.rollback(); } catch (SQLException rollbackEx) { rollbackEx.printStackTrace(); }
            ex.printStackTrace();
            return -99;
        } finally {
            if (con != null) try { con.setAutoCommit(true); } catch (SQLException ex) { ex.printStackTrace(); }
        }
    }
}
