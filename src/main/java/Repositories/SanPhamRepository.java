package Repositories;

import DomainModels.SanPham;
import ViewModels.SanPhamViewModel;
import java.util.List;

public interface SanPhamRepository {
    
    List<SanPhamViewModel> getAll();
    SanPhamViewModel getOne(String ma);
    
    boolean add(SanPham sp);
    boolean update(SanPham sp);
    boolean delete(String maSP);
}
