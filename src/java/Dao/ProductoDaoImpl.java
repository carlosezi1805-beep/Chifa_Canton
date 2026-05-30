package Dao;

import Interface.IProducto;
import Model.EstadoGeneral;
import Model.Producto;
import Util.ConexionSingleton;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDaoImpl implements IProducto {

    private Producto convertir(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setIdProducto(rs.getInt("id_producto"));
        p.setCodigoProducto(rs.getString("codigo_producto"));
        p.setCategoria(rs.getString("categoria"));
        p.setNombre(rs.getString("nombre"));
        p.setUnidadMedida(rs.getString("unidad_medida"));
        p.setPrecio(rs.getBigDecimal("precio"));
        p.setImagen(rs.getString("imagen"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setEstado(EstadoGeneral.valueOf(rs.getString("estado")));

        Timestamp fecha = rs.getTimestamp("fecha_registro");
        if (fecha != null) {
            p.setFechaRegistro(fecha.toLocalDateTime());
        }

        return p;
    }

    @Override
    public List<Producto> lista() {
        List<Producto> data = new ArrayList<>();
        String sql = "SELECT * FROM productos ORDER BY categoria, nombre";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                data.add(convertir(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error lista productos: " + e.getMessage());
        }

        return data;
    }

    @Override
    public List<Producto> listaActivos() {
        List<Producto> data = new ArrayList<>();
        String sql = "SELECT * FROM productos WHERE estado='ACTIVO' ORDER BY categoria, nombre";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                data.add(convertir(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error lista productos activos: " + e.getMessage());
        }

        return data;
    }

    @Override
    public List<Producto> listaPorCategoria(String categoria) {
        List<Producto> data = new ArrayList<>();
        String sql = "SELECT * FROM productos WHERE categoria=? AND estado='ACTIVO' ORDER BY nombre";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, categoria);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.add(convertir(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error categoria productos: " + e.getMessage());
        }

        return data;
    }

    @Override
    public boolean insert(Producto p) {
        String sql = "INSERT INTO productos(codigo_producto, categoria, nombre, unidad_medida, precio, imagen, descripcion, estado) "
                   + "VALUES(?,?,?,?,?,?,?,?)";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, p.getCodigoProducto());
            ps.setString(2, p.getCategoria());
            ps.setString(3, p.getNombre());
            ps.setString(4, p.getUnidadMedida());
            ps.setBigDecimal(5, p.getPrecio());
            ps.setString(6, p.getImagen());
            ps.setString(7, p.getDescripcion());
            ps.setString(8, p.getEstado().name());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error insert producto: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Producto p) {
        String sql = "UPDATE productos SET codigo_producto=?, categoria=?, nombre=?, unidad_medida=?, precio=?, imagen=?, descripcion=?, estado=? "
                   + "WHERE id_producto=?";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, p.getCodigoProducto());
            ps.setString(2, p.getCategoria());
            ps.setString(3, p.getNombre());
            ps.setString(4, p.getUnidadMedida());
            ps.setBigDecimal(5, p.getPrecio());
            ps.setString(6, p.getImagen());
            ps.setString(7, p.getDescripcion());
            ps.setString(8, p.getEstado().name());
            ps.setInt(9, p.getIdProducto());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error update producto: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Producto searchById(int id) {
        String sql = "SELECT * FROM productos WHERE id_producto=?";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertir(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error buscar producto: " + e.getMessage());
        }

        return null;
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM productos WHERE id_producto=?";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error delete producto: " + e.getMessage());
            return false;
        }
    }
}
