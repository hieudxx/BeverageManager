package Repositories;

import DomainModels.KhuyenMai;
import java.util.List;

public interface KhuyenMaiRepository {
    List<KhuyenMai> getAll();
    List<KhuyenMai> getDangApDung();
    boolean add(KhuyenMai khuyenMai);
    boolean update(KhuyenMai khuyenMai);
    boolean delete(int id);
    int getSoLanDaDung(int idKhuyenMai);
    boolean daDuocApDung(int idKhuyenMai);
    boolean kiemTraConHanDung(int idKhuyenMai);
}
