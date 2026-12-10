
package Repositories;

import DomainModels.Size;
import ViewModels.SizeViewModel;
import java.util.List;

public interface SizeRepository {
    List<SizeViewModel> getAll();
    boolean add(Size s);
    boolean update(Size s, String maS);
    boolean delete(String maS);
    List<Size> getSizesBySPId(int spId);
} 
