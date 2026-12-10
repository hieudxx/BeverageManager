package Services.impl;

import DomainModels.KhachHang;
import Repositories.KhachHangRepository;
import Repositories.impl.KhachHangResImpl;
import Services.KhachHangService;
import ViewModels.KhachHangViewModel;
import java.math.BigDecimal;
import java.util.List;

public class KhachHangServiceImpl implements KhachHangService {

    private final KhachHangRepository khRes = new KhachHangResImpl();

    @Override
    public List<KhachHangViewModel> getAll() {
        return khRes.getAll();
    }

    @Override
    public boolean add(KhachHang kh) {
        return khRes.add(kh);
    }

    @Override
    public boolean update(String ma_kh, KhachHang kh) {
        return khRes.update(ma_kh, kh);
    }

    @Override
    public boolean delete(String ma_kh) {
        return khRes.delete(ma_kh);
    }

    @Override
    public KhachHangViewModel getBySdt(String sdt) {
        return khRes.getBySdt(sdt);
    }

    @Override
    public int hoanTatThanhToan(int idKhachHang, int idHoaDon, BigDecimal tongTienSauGiam) {
        return khRes.hoanTatThanhToan(idKhachHang, idHoaDon, tongTienSauGiam);
    }
}
