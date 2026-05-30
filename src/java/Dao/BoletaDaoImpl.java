package Dao;

import Interface.IBoleta;
import Model.Boleta;
import Model.EstadoBoleta;
import Util.ConexionSingleton;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BoletaDaoImpl implements IBoleta {

    private Boleta convertir(ResultSet rs) throws SQLException {
        Boleta b = new Boleta();
        b.setIdBoleta(rs.getInt("id_boleta"));
        b.setIdPedido(rs.getInt("id_pedido"));
        b.setTipoComprobante(rs.getString("tipo_comprobante"));
        b.setSerie(rs.getString("serie"));
        b.setNumero(rs.getString("numero"));

        Timestamp fecha = rs.getTimestamp("fecha_emision");
        if (fecha != null) {
            b.setFechaEmision(fecha.toLocalDateTime());
        }

        b.setCondicionPago(rs.getString("condicion_pago"));
        b.setMetodoPago(rs.getString("metodo_pago"));
        b.setMontoRecibido(rs.getBigDecimal("monto_recibido"));
        b.setVuelto(rs.getBigDecimal("vuelto"));
        b.setSubtotal(rs.getBigDecimal("subtotal"));
        b.setIgv(rs.getBigDecimal("igv"));
        b.setTotal(rs.getBigDecimal("total"));
        b.setMontoLetras(rs.getString("monto_letras"));
        b.setEstado(EstadoBoleta.valueOf(rs.getString("estado")));

        return b;
    }

    @Override
    public List<Boleta> lista() {
        List<Boleta> data = new ArrayList<>();
        String sql = "SELECT * FROM boletas ORDER BY fecha_emision DESC";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                data.add(convertir(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error lista boletas: " + e.getMessage());
        }

        return data;
    }

    @Override
    public List<Boleta> listaPorEstado(EstadoBoleta estado) {
        List<Boleta> data = new ArrayList<>();
        String sql = "SELECT * FROM boletas WHERE estado=? ORDER BY fecha_emision DESC";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, estado.name());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.add(convertir(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error lista boletas estado: " + e.getMessage());
        }

        return data;
    }

    @Override
    public boolean insert(Boleta b) {
        String sql = "INSERT INTO boletas(id_pedido, tipo_comprobante, serie, numero, condicion_pago, metodo_pago, "
                   + "monto_recibido, vuelto, subtotal, igv, total, monto_letras, estado) "
                   + "VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, b.getIdPedido());
            ps.setString(2, b.getTipoComprobante());
            ps.setString(3, b.getSerie());
            ps.setString(4, b.getNumero());
            ps.setString(5, b.getCondicionPago());
            ps.setString(6, b.getMetodoPago());
            ps.setBigDecimal(7, b.getMontoRecibido());
            ps.setBigDecimal(8, b.getVuelto());
            ps.setBigDecimal(9, b.getSubtotal());
            ps.setBigDecimal(10, b.getIgv());
            ps.setBigDecimal(11, b.getTotal());
            ps.setString(12, b.getMontoLetras());
            ps.setString(13, b.getEstado().name());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error insert boleta: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Boleta b) {
        String sql = "UPDATE boletas SET id_pedido=?, tipo_comprobante=?, serie=?, numero=?, condicion_pago=?, metodo_pago=?, "
                   + "monto_recibido=?, vuelto=?, subtotal=?, igv=?, total=?, monto_letras=?, estado=? "
                   + "WHERE id_boleta=?";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, b.getIdPedido());
            ps.setString(2, b.getTipoComprobante());
            ps.setString(3, b.getSerie());
            ps.setString(4, b.getNumero());
            ps.setString(5, b.getCondicionPago());
            ps.setString(6, b.getMetodoPago());
            ps.setBigDecimal(7, b.getMontoRecibido());
            ps.setBigDecimal(8, b.getVuelto());
            ps.setBigDecimal(9, b.getSubtotal());
            ps.setBigDecimal(10, b.getIgv());
            ps.setBigDecimal(11, b.getTotal());
            ps.setString(12, b.getMontoLetras());
            ps.setString(13, b.getEstado().name());
            ps.setInt(14, b.getIdBoleta());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error update boleta: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Boleta searchById(int id) {
        String sql = "SELECT * FROM boletas WHERE id_boleta=?";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertir(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error buscar boleta: " + e.getMessage());
        }

        return null;
    }

    @Override
    public Boleta searchByPedido(int idPedido) {
        String sql = "SELECT * FROM boletas WHERE id_pedido=? LIMIT 1";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idPedido);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertir(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error boleta pedido: " + e.getMessage());
        }

        return null;
    }

    @Override
    public boolean anular(int id) {
        String sql = "UPDATE boletas SET estado='ANULADA' WHERE id_boleta=?";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error anular boleta: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM boletas WHERE id_boleta=?";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error delete boleta: " + e.getMessage());
            return false;
        }
    }
}
