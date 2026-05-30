package Interface;

import Model.Boleta;
import Model.EstadoBoleta;
import java.util.List;

public interface IBoleta {

    public List<Boleta> lista();
    public List<Boleta> listaPorEstado(EstadoBoleta estado);
    public boolean insert(Boleta b);
    public boolean update(Boleta b);
    public Boleta searchById(int id);
    public Boleta searchByPedido(int idPedido);
    public boolean anular(int id);
    public boolean delete(int id);
    
}