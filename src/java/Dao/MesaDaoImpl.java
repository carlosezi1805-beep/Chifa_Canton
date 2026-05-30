package Dao;

import Interface.IMesa;
import Model.EstadoMesa;
import Model.Mesa;
import Util.ConexionSingleton;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MesaDaoImpl implements IMesa {

    private Mesa convertir(ResultSet rs) throws SQLException {
        Mesa m = new Mesa();
        m.setIdMesa(rs.getInt("id_mesa"));
        m.setCodigoMesa(rs.getString("codigo_mesa"));
        m.setCapacidad(rs.getInt("capacidad"));
        m.setEstado(EstadoMesa.valueOf(rs.getString("estado")));

        Timestamp fecha = rs.getTimestamp("fecha_registro");
        if (fecha != null) {
            m.setFechaRegistro(fecha.toLocalDateTime());
        }

        return m;
    }

    @Override
    public List<Mesa> lista() {
        List<Mesa> data = new ArrayList<>();
        String sql = "SELECT * FROM mesas ORDER BY id_mesa";

        try (Connection cn = ConexionSingleton.getConnection(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                data.add(convertir(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error lista mesas: " + e.getMessage());
        }

        return data;
    }

    @Override
    public List<Mesa> listaPorEstado(EstadoMesa estado) {
        List<Mesa> data = new ArrayList<>();
        String sql = "SELECT * FROM mesas WHERE estado=? ORDER BY id_mesa";

        try (Connection cn = ConexionSingleton.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, estado.name());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.add(convertir(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error lista mesas estado: " + e.getMessage());
        }

        return data;
    }

    @Override
    public boolean insert(Mesa m) {
        String sql = "INSERT INTO mesas(codigo_mesa, capacidad, estado) VALUES(?,?,?)";

        try (Connection cn = ConexionSingleton.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, m.getCodigoMesa());
            ps.setInt(2, m.getCapacidad());
            ps.setString(3, m.getEstado().name());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error insert mesa: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Mesa m) {
        String sql = "UPDATE mesas SET codigo_mesa=?, capacidad=?, estado=? WHERE id_mesa=?";

        try (Connection cn = ConexionSingleton.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, m.getCodigoMesa());
            ps.setInt(2, m.getCapacidad());
            ps.setString(3, m.getEstado().name());
            ps.setInt(4, m.getIdMesa());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error update mesa: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Mesa searchById(int id) {
        String sql = "SELECT * FROM mesas WHERE id_mesa=?";

        try (Connection cn = ConexionSingleton.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertir(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error buscar mesa: " + e.getMessage());
        }

        return null;
    }

    @Override
    public boolean cambiarEstado(int id, EstadoMesa estado) {
        String sql = "UPDATE mesas SET estado=? WHERE id_mesa=?";

        try (Connection cn = ConexionSingleton.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, estado.name());
            ps.setInt(2, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error estado mesa: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM mesas WHERE id_mesa=?";

        try (Connection cn = ConexionSingleton.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error delete mesa: " + e.getMessage());
            return false;
        }
    }
}
