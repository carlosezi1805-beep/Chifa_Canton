package Interface;

import Model.DetallePedido;
import java.util.List;

public interface IDetallePedido {

    public List<DetallePedido> lista();
    public List<DetallePedido> listaPorPedido(int idPedido);
    public boolean insert(DetallePedido d);
    public boolean update(DetallePedido d);
    public DetallePedido searchById(int id);
    public boolean delete(int id);
    
}
