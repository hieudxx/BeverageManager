package Utilities;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


public class MigratePasswords {

    public static void main(String[] args) {
        int daDoi = 0;
        int boQua = 0;
        try {
            Connection con = DBConnect.getConnect();
            con.setAutoCommit(false);
            try (PreparedStatement select = con.prepareStatement("SELECT id, mat_khau FROM NhanVien");
                 PreparedStatement update = con.prepareStatement("UPDATE NhanVien SET mat_khau = ? WHERE id = ?");
                 ResultSet rs = select.executeQuery()) {

                while (rs.next()) {
                    int id = rs.getInt("id");
                    String matKhau = rs.getString("mat_khau");
                    if (matKhau == null || matKhau.isEmpty() || PasswordUtil.isHashed(matKhau)) {
                        boQua++;
                        continue;
                    }
                    update.setString(1, PasswordUtil.hash(matKhau));
                    update.setInt(2, id);
                    update.addBatch();
                    daDoi++;
                }
                update.executeBatch();
            }
            con.commit();
            con.setAutoCommit(true);
            System.out.println("Hoàn tất. Đã băm: " + daDoi + " | Bỏ qua: " + boQua);
        } catch (SQLException e) {
            System.out.println("Lỗi, không có thay đổi nào được ghi: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
