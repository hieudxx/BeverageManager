package Services.impl;

import DomainModels.KhuyenMai;
import Repositories.KhuyenMaiRepository;
import Repositories.impl.KhuyenMaiRepositoryImpl;
import Services.KhuyenMaiService;
import java.util.List;

public class KhuyenMaiServiceImpl implements KhuyenMaiService {

    private final KhuyenMaiRepository repository = new KhuyenMaiRepositoryImpl();

    @Override
    public List<KhuyenMai> getAll() {
        return repository.getAll();
    }

    @Override
    public List<KhuyenMai> getDangApDung() {
        return repository.getDangApDung();
    }

    @Override
    public boolean add(KhuyenMai khuyenMai) {
        return repository.add(khuyenMai);
    }

    @Override
    public boolean update(KhuyenMai khuyenMai) {
        return repository.update(khuyenMai);
    }

    @Override
    public boolean delete(int id) {
        return repository.delete(id);
    }

    @Override
    public int getSoLanDaDung(int idKhuyenMai) {
        return repository.getSoLanDaDung(idKhuyenMai);
    }

    @Override
    public boolean daDuocApDung(int idKhuyenMai) {
        return repository.daDuocApDung(idKhuyenMai);
    }

    @Override
    public boolean kiemTraConHanDung(int idKhuyenMai) {
        return repository.kiemTraConHanDung(idKhuyenMai);
    }
}
