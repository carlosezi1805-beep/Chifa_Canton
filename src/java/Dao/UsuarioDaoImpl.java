package Dao;

import Interface.IUsuario;
import Model.EstadoGeneral;
import Model.Rol;
import Model.Usuario;
import Util.ConexionSingleton;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDaoImpl implements IUsuario {

    private Usuario convertir(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setIdUsuario(rs.getInt("id_usuario"));
        u.setNombresCompletos(rs.getString("nombres_completos"));
        u.setUsuario(rs.getString("usuario"));
        u.setContrasena(rs.getString("contrasena"));
        u.setRol(Rol.valueOf(rs.getString("rol")));
        u.setEstado(EstadoGeneral.valueOf(rs.getString("estado")));

        Timestamp fecha = rs.getTimestamp("fecha_registro");
        if (fecha != null) {
            u.setFechaRegistro(fecha.toLocalDateTime());
        }

        return u;
    }

    @Override
    public List<Usuario> lista() {
        List<Usuario> data = new ArrayList<>();
        String sql = "SELECT * FROM usuarios ORDER BY id_usuario DESC";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                data.add(convertir(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error lista usuarios: " + e.getMessage());
        }

        return data;
    }

    @Override
    public boolean insert(Usuario u) {
        String sql = "INSERT INTO usuarios(nombres_completos, usuario, contrasena, rol, estado) "
                   + "VALUES(?,?,?,?,?)";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, u.getNombresCompletos());
            ps.setString(2, u.getUsuario());
            ps.setString(3, u.getContrasena());
            ps.setString(4, u.getRol().name());
            ps.setString(5, u.getEstado().name());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error insert usuario: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Usuario u) {
        String sql = "UPDATE usuarios SET nombres_completos=?, usuario=?, contrasena=?, rol=?, estado=? "
                   + "WHERE id_usuario=?";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, u.getNombresCompletos());
            ps.setString(2, u.getUsuario());
            ps.setString(3, u.getContrasena());
            ps.setString(4, u.getRol().name());
            ps.setString(5, u.getEstado().name());
            ps.setInt(6, u.getIdUsuario());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error update usuario: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Usuario searchById(int id) {
        String sql = "SELECT * FROM usuarios WHERE id_usuario=?";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertir(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error buscar usuario: " + e.getMessage());
        }

        return null;
    }

    @Override
    public Usuario validarLogin(String usuario, String contrasena) {
        String sql = "SELECT * FROM usuarios WHERE usuario=? AND contrasena=? AND estado='ACTIVO' LIMIT 1";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, usuario);
            ps.setString(2, contrasena);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertir(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error login usuario: " + e.getMessage());
        }

        return null;
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM usuarios WHERE id_usuario=?";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error delete usuario: " + e.getMessage());
            return false;
        }
    }
}
