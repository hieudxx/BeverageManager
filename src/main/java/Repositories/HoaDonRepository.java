package Repositories;

import DomainModels.HoaDon;
import java.util.List;

public interface HoaDonRepository {

    int insert(HoaDon hd);

    int update(HoaDon hd);

    int updateNoKH(HoaDon hd);

    int thanhToan(HoaDon hd, int diemSuDung);

    List<HoaDon> selectByHDChoTT();

    List<HoaDon> selectAll();

    HoaDon selectByMaHD(String maHD);

    int hoanHoaDon(int idHoaDon);
}
