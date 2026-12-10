package Services;

import DomainModels.HoaDonChiTiet;
import java.util.List;

public interface HoaDonChiTietService {

    int insert(HoaDonChiTiet hdct);

    int delete(int IDHD);

    int deleteOne(int idHDCT);

    List<HoaDonChiTiet> selectByID(int idHoaDon);

}
