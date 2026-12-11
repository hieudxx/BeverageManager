package Repositories.impl;

import DomainModels.KhuyenMai;
import Repositories.KhuyenMaiRepository;
import Utilities.JDBC_Helper;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class KhuyenMaiRepositoryImpl implements KhuyenMaiRepository {

    private KhuyenMai map(ResultSet rs) throws SQLException {
        KhuyenMai km = new KhuyenMai();
        km.setId(rs.getInt("id"));
        km.setMaKhuyenMai(rs.getString("ma_khuyen_mai"));
        km.setTenKhuyenMai(rs.getString("ten_khuyen_mai"));
        km.setLoaiGiam(rs.getString("loai_giam"));
        km.setGiaTriGiam(rs.getBigDecimal("gia_tri_giam"));
        km.setHoaDonToiThieu(rs.getBigDecimal("hoa_don_toi_thieu"));
        Timestamp batDau = rs.getTimestamp("ngay_bat_dau");
        Timestamp ketThuc = rs.getTimestamp("ngay_ket_thuc");
        km.setNgayBatDau(batDau == null ? null : batDau.toLocalDateTime());
        km.setNgayKetThuc(ketThuc == null ? null : ketThuc.toLocalDateTime());
        int gioiHan = rs.getInt("gioi_han_su_dung");
        km.setGioiHanSuDung(rs.wasNull() ? null : gioiHan);
        km.setTrangThai(rs.getBoolean("trang_thai"));
        return km;
    }

    @Override
    public List<KhuyenMai> getAll() {
        String sql = "SELECT id, ma_khuyen_mai, ten_khuyen_mai, loai_giam, gia_tri_giam, "
                + "hoa_don_toi_thieu, ngay_bat_dau, ngay_ket_thuc, gioi_han_su_dung, trang_thai "
                + "FROM KhuyenMai ORDER BY ngay_bat_dau DESC";
        List<KhuyenMai> list = new ArrayList<>();
        try (ResultSet rs = JDBC_Helper.selectTongQuat(sql)) {
            if (rs == null) {
                return list;
            }
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<KhuyenMai> getDangApDung() {
        String sql = "SELECT id, ma_khuyen_mai, ten_khuyen_mai, loai_giam, gia_tri_giam, "
                + "hoa_don_toi_thieu, ngay_bat_dau, ngay_ket_thuc, gioi_han_su_dung, trang_thai "
                + "FROM KhuyenMai WHERE trang_thai = 1 "
                + "AND ngay_bat_dau <= GETDATE() AND ngay_ket_thuc >= GETDATE()";
        List<KhuyenMai> list = new ArrayList<>();
        try (ResultSet rs = JDBC_Helper.selectTongQuat(sql)) {
            if (rs == null) {
                return list;
            }
            while (rs.next()) {
                KhuyenMai km = map(rs);
                if (kiemTraConHanDung(km.getId())) {
                    list.add(km);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private boolean isValid(KhuyenMai km) {
        if (km == null || km.getGiaTriGiam() == null || km.getGiaTriGiam().signum() < 0
                || km.getNgayBatDau() == null || km.getNgayKetThuc() == null
                || km.getNgayKetThuc().isBefore(km.getNgayBatDau())) {
            return false;
        }
        return !"PHAN_TRAM".equalsIgnoreCase(km.getLoaiGiam())
                || km.getGiaTriGiam().compareTo(new java.math.BigDecimal("100")) <= 0;
    }

    @Override
    public boolean add(KhuyenMai km) {
        if (!isValid(km)) {
            return false;
        }
        String sql = "INSERT INTO KhuyenMai (ma_khuyen_mai, ten_khuyen_mai, loai_giam, gia_tri_giam, "
                + "hoa_don_toi_thieu, ngay_bat_dau, ngay_ket_thuc, gioi_han_su_dung, trang_thai "
                + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            return JDBC_Helper.updateOrThrow(sql,
                    km.getMaKhuyenMai(), km.getTenKhuyenMai(), km.getLoaiGiam(), km.getGiaTriGiam(),
                    km.getHoaDonToiThieu(), Timestamp.valueOf(km.getNgayBatDau()), Timestamp.valueOf(km.getNgayKetThuc()),
                    km.getGioiHanSuDung(), km.isTrangThai()) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean update(KhuyenMai km) {
        if (!isValid(km)) {
            return false;
        }
        if (daDuocApDung(km.getId())) {
            return false;
        }
        String sql = "UPDATE KhuyenMai SET ma_khuyen_mai = ?, ten_khuyen_mai = ?, loai_giam = ?, "
                + "gia_tri_giam = ?, hoa_don_toi_thieu = ?, ngay_bat_dau = ?, ngay_ket_thuc = ?, "
                + "gioi_han_su_dung = ?, trang_thai = ? WHERE id = ?";
        try {
            return JDBC_Helper.updateOrThrow(sql,
                    km.getMaKhuyenMai(), km.getTenKhuyenMai(), km.getLoaiGiam(), km.getGiaTriGiam(),
                    km.getHoaDonToiThieu(), Timestamp.valueOf(km.getNgayBatDau()), Timestamp.valueOf(km.getNgayKetThuc()),
                    km.getGioiHanSuDung(), km.isTrangThai(), km.getId()) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        return JDBC_Helper.updateTongQuat("UPDATE KhuyenMai SET trang_thai = 0 WHERE id = ?", id) > 0;
    }

    @Override
    public boolean daDuocApDung(int idKhuyenMai) {
        String sql = "SELECT COUNT(*) FROM HoaDon WHERE id_khuyen_mai = ?";
        try (ResultSet rs = JDBC_Helper.selectTongQuat(sql, idKhuyenMai)) {
            return rs != null && rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public int getSoLanDaDung(int idKhuyenMai) {
        String sql = "SELECT COUNT(*) FROM HoaDon WHERE id_khuyen_mai = ? AND trang_thai = N'Đã thanh toán'";
        try (ResultSet rs = JDBC_Helper.selectTongQuat(sql, idKhuyenMai)) {
            if (rs != null && rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public boolean kiemTraConHanDung(int idKhuyenMai) {
        String sql = "SELECT gioi_han_su_dung FROM KhuyenMai WHERE id = ?";
        try (ResultSet rs = JDBC_Helper.selectTongQuat(sql, idKhuyenMai)) {
            if (rs != null && rs.next()) {
                int gioiHan = rs.getInt(1);
                if (rs.wasNull()) {
                    return true;
                }
                return getSoLanDaDung(idKhuyenMai) < gioiHan;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
