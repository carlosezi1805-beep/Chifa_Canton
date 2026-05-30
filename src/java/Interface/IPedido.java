package Interface;

import Model.EstadoPedido;
import Model.Pedido;
import java.util.List;

public interface IPedido {

    public List<Pedido> lista();
    public List<Pedido> listaPorEstado(EstadoPedido estado);
    public boolean insert(Pedido p);
    public int insertReturnId(Pedido p);
    public boolean update(Pedido p);
    public Pedido searchById(int id);
    public boolean cambiarEstado(int id, EstadoPedido estado);
    public boolean delete(int id);
    
}
