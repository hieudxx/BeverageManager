package Services;

import DomainModels.Size;
import ViewModels.SizeViewModel;
import java.util.List;

public interface SizeService {
    List<SizeViewModel> getAll();
    List<SizeViewModel> search(String keyword);
    public boolean add(Size s);
    public boolean update(Size s, String maS);
    public boolean delete(String maS);
    List<Size> getSizesBySPId(int spId);
}
