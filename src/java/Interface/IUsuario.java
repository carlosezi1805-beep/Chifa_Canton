package Interface;

import Model.Usuario;
import java.util.List;

public interface IUsuario {

    public List<Usuario> lista();
    public boolean insert(Usuario u);
    public boolean update(Usuario u);
    public Usuario searchById(int id);
    public Usuario validarLogin(String usuario, String contrasena);
    public boolean delete(int id);
    
}
