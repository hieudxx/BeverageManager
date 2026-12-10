package Repositories;

import DomainModels.DanhMuc;
import java.util.List;


public interface DanhMucRepository {
    List<DanhMuc> getAll();
    boolean add(DanhMuc dm);
    boolean update(DanhMuc dm, String maDM);
    boolean delete(String maDM);
    List<DanhMuc> getAllByTrangThai();
}
