package Repositories.impl;

import DomainModels.KhachHang;
import Repositories.KhachHangRepository;
import Utilities.DBConnect;
import Utilities.JDBC_Helper;
import ViewModels.KhachHangViewModel;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KhachHangResImpl implements KhachHangRepository {

    private void setThongTinHang(KhachHangViewModel kh, ResultSet rs) throws SQLException {
        kh.setDiemTichLuy(rs.getInt("diem_tich_luy"));
        BigDecimal tongChiTieu = rs.getBigDecimal("tong_chi_tieu");
        kh.setTongChiTieu(tongChiTieu == null ? BigDecimal.ZERO : tongChiTieu);
        kh.setIdHangThanhVien(rs.getInt("id_hang_thanh_vien"));
        kh.setTenHangThanhVien(rs.getString("ten_hang"));
        BigDecimal heSo = rs.getBigDecimal("he_so_giam_gia");
        kh.setHeSoGiamGia(heSo == null ? BigDecimal.ZERO : heSo);
    }

    @Override
    public List<KhachHangViewModel> getAll() {
        List<KhachHangViewModel> listKh = new ArrayList<>();
        String sql = "SELECT kh.id, kh.ma_khach_hang, kh.ho_ten, kh.so_dien_thoai, kh.trang_thai, "
                + "kh.diem_tich_luy, kh.tong_chi_tieu, kh.id_hang_thanh_vien, "
                + "h.ten_hang, h.he_so_giam_gia "
                + "FROM KhachHang kh LEFT JOIN HangThanhVien h ON kh.id_hang_thanh_vien = h.id "
                + "WHERE kh.trang_thai = 1";
        try (ResultSet rs = JDBC_Helper.selectTongQuat(sql)) {
            if (rs == null) {
                return null;
            }
            while (rs.next()) {
                KhachHangViewModel kh = new KhachHangViewModel();
                kh.setId(rs.getInt("id"));
                kh.setMaKhachHang(rs.getString("ma_khach_hang"));
                kh.setHoTen(rs.getString("ho_ten"));
                kh.setSoDienThoai(rs.getString("so_dien_thoai"));
                kh.setTrangThai(rs.getBoolean("trang_thai"));
                setThongTinHang(kh, rs);
                listKh.add(kh);
            }
            return listKh;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public boolean add(KhachHang kh) {
        if (getBySdt(kh.getSoDienThoai()) != null) {
            throw new RuntimeException("Số điện thoại đã tồn tại!");
        }
        String sql = "INSERT INTO KhachHang "
                + "(ma_khach_hang, so_dien_thoai, ho_ten, trang_thai, diem_tich_luy, tong_chi_tieu, id_hang_thanh_vien) "
                + "VALUES (?, ?, ?, 1, 0, 0, "
                + "(SELECT TOP 1 id FROM HangThanhVien WHERE ten_hang = N'Đồng'))";
        try {
            return JDBC_Helper.updateOrThrow(sql, kh.getMaKhachHang(), kh.getSoDienThoai(), kh.getHoTen()) > 0;
        } catch (SQLException e) {
            throw chuyenLoi(e, "Thêm khách hàng thất bại!");
        }
    }

    @Override
    public boolean update(String maKh, KhachHang kh) {
        String sql = "UPDATE KhachHang SET so_dien_thoai = ?, ho_ten = ? "
                + "WHERE ma_khach_hang = ? AND trang_thai = 1";
        try {
            return JDBC_Helper.updateOrThrow(sql, kh.getSoDienThoai(), kh.getHoTen(), maKh) > 0;
        } catch (SQLException e) {
            throw chuyenLoi(e, "Cập nhật khách hàng thất bại!");
        }
    }

    private RuntimeException chuyenLoi(SQLException e, String thongBaoMacDinh) {
        String msg = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
        if (msg.contains("sdt_active") || msg.contains("so_dien_thoai")
                || msg.contains("duplicate") || msg.contains("unique")
                || e.getErrorCode() == 2601 || e.getErrorCode() == 2627) {
            return new RuntimeException("Số điện thoại đã tồn tại!");
        }
        if (msg.contains("ma_kh_active") || msg.contains("ma_khach_hang")) {
            return new RuntimeException("Mã khách hàng đã tồn tại!");
        }
        e.printStackTrace();
        return new RuntimeException(thongBaoMacDinh);
    }

    @Override
    public boolean delete(String maKH) {
        String sql = "UPDATE KhachHang SET trang_thai = 0 WHERE ma_khach_hang = ?";
        return JDBC_Helper.updateTongQuat(sql, maKH) > 0;
    }

    @Override
    public KhachHangViewModel getBySdt(String sdt) {
        String sql = "SELECT kh.id, kh.ma_khach_hang, kh.ho_ten, kh.so_dien_thoai, kh.trang_thai, "
                + "kh.diem_tich_luy, kh.tong_chi_tieu, kh.id_hang_thanh_vien, "
                + "h.ten_hang, h.he_so_giam_gia "
                + "FROM KhachHang kh LEFT JOIN HangThanhVien h ON kh.id_hang_thanh_vien = h.id "
                + "WHERE kh.so_dien_thoai = ? AND kh.trang_thai = 1";
        try (ResultSet rs = JDBC_Helper.selectTongQuat(sql, sdt)) {
            if (rs != null && rs.next()) {
                KhachHangViewModel kh = new KhachHangViewModel();
                kh.setId(rs.getInt("id"));
                kh.setMaKhachHang(rs.getString("ma_khach_hang"));
                kh.setHoTen(rs.getString("ho_ten"));
                kh.setSoDienThoai(rs.getString("so_dien_thoai"));
                kh.setTrangThai(rs.getBoolean("trang_thai"));
                setThongTinHang(kh, rs);
                return kh;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public int hoanTatThanhToan(int idKhachHang, int idHoaDon, BigDecimal tongTienSauGiam) {
        if (idKhachHang <= 0 || tongTienSauGiam == null) {
            return 0;
        }

        int diemCong = tongTienSauGiam.divide(BigDecimal.valueOf(1000), 0, RoundingMode.DOWN).intValue();
        if (diemCong <= 0) {
            return 0;
        }

        Connection con = null;
        try {
            con = DBConnect.getConnect();
            con.setAutoCommit(false);

            String kiemTra = "SELECT COUNT(*) FROM LichSuTichDiem "
                    + "WHERE id_hoa_don = ? AND loai_giao_dich = N'TICH_DIEM'";
            try (PreparedStatement ps = con.prepareStatement(kiemTra)) {
                ps.setInt(1, idHoaDon);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        con.rollback();
                        return 0;
                    }
                }
            }

            String capNhatKhach = "UPDATE KhachHang SET "
                    + "tong_chi_tieu = COALESCE(tong_chi_tieu, 0) + ?, "
                    + "diem_tich_luy = COALESCE(diem_tich_luy, 0) + ?, "
                    + "id_hang_thanh_vien = (SELECT TOP 1 h.id FROM HangThanhVien h "
                    + "WHERE h.tong_chi_tieu_toi_thieu <= "
                    + "COALESCE((SELECT tong_chi_tieu FROM KhachHang WHERE id = ?), 0) + ? "
                    + "ORDER BY h.tong_chi_tieu_toi_thieu DESC) "
                    + "WHERE id = ?";
            try (PreparedStatement ps = con.prepareStatement(capNhatKhach)) {
                ps.setBigDecimal(1, tongTienSauGiam);
                ps.setInt(2, diemCong);
                ps.setInt(3, idKhachHang);
                ps.setBigDecimal(4, tongTienSauGiam);
                ps.setInt(5, idKhachHang);
                ps.executeUpdate();
            }

            String ghiLichSu = "INSERT INTO LichSuTichDiem "
                    + "(id_khach_hang, id_hoa_don, loai_giao_dich, diem_thay_doi, ghi_chu) "
                    + "VALUES (?, ?, N'TICH_DIEM', ?, N'Cộng điểm khi thanh toán hóa đơn')";
            try (PreparedStatement ps = con.prepareStatement(ghiLichSu)) {
                ps.setInt(1, idKhachHang);
                ps.setInt(2, idHoaDon);
                ps.setInt(3, diemCong);
                ps.executeUpdate();
            }

            con.commit();
            return diemCong;
        } catch (SQLException e) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                }
            }
            e.printStackTrace();
            return -1;
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
