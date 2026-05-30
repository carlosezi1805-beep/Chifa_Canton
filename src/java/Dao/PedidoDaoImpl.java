package Dao;

import Interface.IPedido;
import Model.EstadoPedido;
import Model.Pedido;
import Util.ConexionSingleton;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoDaoImpl implements IPedido {

    private Pedido convertir(ResultSet rs) throws SQLException {
        Pedido p = new Pedido();
        p.setIdPedido(rs.getInt("id_pedido"));
        p.setIdCliente(rs.getInt("id_cliente"));
        p.setIdUsuario(rs.getInt("id_usuario"));

        int mesa = rs.getInt("id_mesa");
        if (rs.wasNull()) {
            p.setIdMesa(0);
        } else {
            p.setIdMesa(mesa);
        }

        p.setTipoAtencion(rs.getString("tipo_atencion"));
        p.setTotal(rs.getBigDecimal("total"));
        p.setEstado(EstadoPedido.valueOf(rs.getString("estado")));
        p.setEstadoPago(rs.getString("estado_pago"));
        p.setObservacion(rs.getString("observacion"));

        Timestamp fecha = rs.getTimestamp("fecha_pedido");
        if (fecha != null) {
            p.setFechaPedido(fecha.toLocalDateTime());
        }

        return p;
    }

    @Override
    public List<Pedido> lista() {
        List<Pedido> data = new ArrayList<>();
        String sql = "SELECT * FROM pedidos ORDER BY fecha_pedido DESC";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                data.add(convertir(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error lista pedidos: " + e.getMessage());
        }

        return data;
    }

    @Override
    public List<Pedido> listaPorEstado(EstadoPedido estado) {
        List<Pedido> data = new ArrayList<>();
        String sql = "SELECT * FROM pedidos WHERE estado=? ORDER BY fecha_pedido DESC";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, estado.name());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.add(convertir(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error lista pedidos estado: " + e.getMessage());
        }

        return data;
    }

    @Override
    public boolean insert(Pedido p) {
        return insertReturnId(p) > 0;
    }

    @Override
    public int insertReturnId(Pedido p) {
        String sql = "INSERT INTO pedidos(id_cliente, id_usuario, id_mesa, tipo_atencion, total, estado, estado_pago, observacion) "
                   + "VALUES(?,?,?,?,?,?,?,?)";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, p.getIdCliente());
            ps.setInt(2, p.getIdUsuario());

            if (p.getIdMesa() <= 0) {
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(3, p.getIdMesa());
            }

            ps.setString(4, p.getTipoAtencion());
            ps.setBigDecimal(5, p.getTotal());
            ps.setString(6, p.getEstado().name());
            ps.setString(7, p.getEstadoPago());
            ps.setString(8, p.getObservacion());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error insert pedido: " + e.getMessage());
        }

        return 0;
    }

    @Override
    public boolean update(Pedido p) {
        String sql = "UPDATE pedidos SET id_cliente=?, id_usuario=?, id_mesa=?, tipo_atencion=?, total=?, estado=?, estado_pago=?, observacion=? "
                   + "WHERE id_pedido=?";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, p.getIdCliente());
            ps.setInt(2, p.getIdUsuario());

            if (p.getIdMesa() <= 0) {
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(3, p.getIdMesa());
            }

            ps.setString(4, p.getTipoAtencion());
            ps.setBigDecimal(5, p.getTotal());
            ps.setString(6, p.getEstado().name());
            ps.setString(7, p.getEstadoPago());
            ps.setString(8, p.getObservacion());
            ps.setInt(9, p.getIdPedido());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error update pedido: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Pedido searchById(int id) {
        String sql = "SELECT * FROM pedidos WHERE id_pedido=?";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertir(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error buscar pedido: " + e.getMessage());
        }

        return null;
    }

    @Override
    public boolean cambiarEstado(int id, EstadoPedido estado) {
        String sql = "UPDATE pedidos SET estado=? WHERE id_pedido=?";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, estado.name());
            ps.setInt(2, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error estado pedido: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM pedidos WHERE id_pedido=?";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error delete pedido: " + e.getMessage());
            return false;
        }
    }
}
