package Interface;

import Model.Producto;
import java.util.List;

public interface IProducto {

    public List<Producto> lista();
    public List<Producto> listaActivos();
    public List<Producto> listaPorCategoria(String categoria);
    public boolean insert(Producto p);
    public boolean update(Producto p);
    public Producto searchById(int id);
    public boolean delete(int id);
    
}
