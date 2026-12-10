package Services.impl;

import DomainModels.HoaDon;
import Repositories.HoaDonRepository;
import Repositories.impl.HoaDonRepositoryImpl;
import Services.HoaDonService;
import java.util.List;

public class HoaDonServiceImpl implements HoaDonService {

    private final HoaDonRepository hoaDonRep = new HoaDonRepositoryImpl();

    @Override
    public List<HoaDon> selectByHDChoTT() {
        return hoaDonRep.selectByHDChoTT();
    }

    @Override
    public List<HoaDon> selectAll() {
        return hoaDonRep.selectAll();
    }

    @Override
    public HoaDon selectByMaHD(String maHD) {
        return hoaDonRep.selectByMaHD(maHD);
    }

    @Override
    public int insert(HoaDon hd) {
        return hoaDonRep.insert(hd);
    }

    @Override
    public int update(HoaDon hd) {
        return hoaDonRep.update(hd);
    }

    @Override
    public int updateNoKH(HoaDon hd) {
        return hoaDonRep.updateNoKH(hd);
    }

    @Override
    public int thanhToan(HoaDon hd, int diemSuDung) {
        return hoaDonRep.thanhToan(hd, diemSuDung);
    }

    @Override
    public int hoanHoaDon(int idHoaDon) {
        return hoaDonRep.hoanHoaDon(idHoaDon);
    }
}
