package Interface;

import Model.Cliente;
import java.util.List;

public interface ICliente {

    public List<Cliente> lista();
    public boolean insert(Cliente c);
    public boolean update(Cliente c);
    public Cliente searchById(int id);
    public Cliente searchByDocumento(String documento);
    public boolean delete(int id);
    
}
