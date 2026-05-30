package Dao;

import Interface.IDetallePedido;
import Model.DetallePedido;
import Util.ConexionSingleton;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DetallePedidoDaoImpl implements IDetallePedido {

    private DetallePedido convertir(ResultSet rs) throws SQLException {
        DetallePedido d = new DetallePedido();
        d.setIdDetalle(rs.getInt("id_detalle"));
        d.setIdPedido(rs.getInt("id_pedido"));
        d.setIdProducto(rs.getInt("id_producto"));
        d.setNombreProducto(rs.getString("nombre_producto"));
        d.setCantidad(rs.getInt("cantidad"));
        d.setUnidadMedida(rs.getString("unidad_medida"));
        d.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
        d.setSubtotal(rs.getBigDecimal("subtotal"));
        return d;
    }

    @Override
    public List<DetallePedido> lista() {
        List<DetallePedido> data = new ArrayList<>();
        String sql = "SELECT * FROM detalles_pedido ORDER BY id_detalle DESC";

        try (Connection cn = ConexionSingleton.getConnection(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                data.add(convertir(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error lista detalle: " + e.getMessage());
        }

        return data;
    }

    @Override
    public List<DetallePedido> listaPorPedido(int idPedido) {
        List<DetallePedido> data = new ArrayList<>();
        String sql = "SELECT * FROM detalles_pedido WHERE id_pedido=? ORDER BY id_detalle";

        try (Connection cn = ConexionSingleton.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idPedido);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.add(convertir(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error detalle por pedido: " + e.getMessage());
        }

        return data;
    }

    @Override
    public boolean insert(DetallePedido d) {
        String sql = "INSERT INTO detalles_pedido(id_pedido, id_producto, nombre_producto, cantidad, unidad_medida, precio_unitario) "
                + "VALUES(?,?,?,?,?,?)";

        try (Connection cn = ConexionSingleton.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, d.getIdPedido());
            ps.setInt(2, d.getIdProducto());
            ps.setString(3, d.getNombreProducto());
            ps.setInt(4, d.getCantidad());
            ps.setString(5, d.getUnidadMedida());
            ps.setBigDecimal(6, d.getPrecioUnitario());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error insert detalle: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(DetallePedido d) {
        String sql = "UPDATE detalles_pedido SET id_pedido=?, id_producto=?, nombre_producto=?, cantidad=?, unidad_medida=?, precio_unitario=? "
                + "WHERE id_detalle=?";

        try (Connection cn = ConexionSingleton.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, d.getIdPedido());
            ps.setInt(2, d.getIdProducto());
            ps.setString(3, d.getNombreProducto());
            ps.setInt(4, d.getCantidad());
            ps.setString(5, d.getUnidadMedida());
            ps.setBigDecimal(6, d.getPrecioUnitario());
            ps.setInt(7, d.getIdDetalle());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error update detalle: " + e.getMessage());
            return false;
        }
    }

    @Override
    public DetallePedido searchById(int id) {
        String sql = "SELECT * FROM detalles_pedido WHERE id_detalle=?";

        try (Connection cn = ConexionSingleton.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertir(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error buscar detalle: " + e.getMessage());
        }

        return null;
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM detalles_pedido WHERE id_detalle=?";

        try (Connection cn = ConexionSingleton.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error delete detalle: " + e.getMessage());
            return false;
        }
    }
}
