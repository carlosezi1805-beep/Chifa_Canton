package Interface;

import Model.EstadoMesa;
import Model.Mesa;
import java.util.List;

public interface IMesa {

    public List<Mesa> lista();
    public List<Mesa> listaPorEstado(EstadoMesa estado);
    public boolean insert(Mesa m);
    public boolean update(Mesa m);
    public Mesa searchById(int id);
    public boolean cambiarEstado(int id, EstadoMesa estado);
    public boolean delete(int id);
    
}
