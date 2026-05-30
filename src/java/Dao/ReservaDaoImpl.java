package Dao;

import Interface.IReserva;
import Model.EstadoReserva;
import Model.Reserva;
import Util.ConexionSingleton;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservaDaoImpl implements IReserva {

    private Reserva convertir(ResultSet rs) throws SQLException {
        Reserva r = new Reserva();
        r.setIdReserva(rs.getInt("id_reserva"));
        r.setIdCliente(rs.getInt("id_cliente"));
        r.setIdMesa(rs.getInt("id_mesa"));

        Date fecha = rs.getDate("fecha_reserva");
        if (fecha != null) {
            r.setFechaReserva(fecha.toLocalDate());
        }

        Time hora = rs.getTime("hora_reserva");
        if (hora != null) {
            r.setHoraReserva(hora.toLocalTime());
        }

        r.setCantidadPersonas(rs.getInt("cantidad_personas"));
        r.setEstado(EstadoReserva.valueOf(rs.getString("estado")));

        Timestamp fechaCreacion = rs.getTimestamp("fecha_creacion");
        if (fechaCreacion != null) {
            r.setFechaCreacion(fechaCreacion.toLocalDateTime());
        }

        return r;
    }

    @Override
    public List<Reserva> lista() {
        List<Reserva> data = new ArrayList<>();
        String sql = "SELECT * FROM reservas ORDER BY fecha_reserva DESC, hora_reserva DESC";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                data.add(convertir(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error lista reservas: " + e.getMessage());
        }

        return data;
    }

    @Override
    public List<Reserva> listaPorEstado(EstadoReserva estado) {
        List<Reserva> data = new ArrayList<>();
        String sql = "SELECT * FROM reservas WHERE estado=? ORDER BY fecha_reserva DESC, hora_reserva DESC";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, estado.name());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.add(convertir(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error lista reservas estado: " + e.getMessage());
        }

        return data;
    }

    @Override
    public boolean insert(Reserva r) {
        String sql = "INSERT INTO reservas(id_cliente, id_mesa, fecha_reserva, hora_reserva, cantidad_personas, estado) "
                   + "VALUES(?,?,?,?,?,?)";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, r.getIdCliente());
            ps.setInt(2, r.getIdMesa());
            ps.setDate(3, Date.valueOf(r.getFechaReserva()));
            ps.setTime(4, Time.valueOf(r.getHoraReserva()));
            ps.setInt(5, r.getCantidadPersonas());
            ps.setString(6, r.getEstado().name());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error insert reserva: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Reserva r) {
        String sql = "UPDATE reservas SET id_cliente=?, id_mesa=?, fecha_reserva=?, hora_reserva=?, cantidad_personas=?, estado=? "
                   + "WHERE id_reserva=?";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, r.getIdCliente());
            ps.setInt(2, r.getIdMesa());
            ps.setDate(3, Date.valueOf(r.getFechaReserva()));
            ps.setTime(4, Time.valueOf(r.getHoraReserva()));
            ps.setInt(5, r.getCantidadPersonas());
            ps.setString(6, r.getEstado().name());
            ps.setInt(7, r.getIdReserva());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error update reserva: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Reserva searchById(int id) {
        String sql = "SELECT * FROM reservas WHERE id_reserva=?";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertir(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error buscar reserva: " + e.getMessage());
        }

        return null;
    }

    @Override
    public boolean cambiarEstado(int id, EstadoReserva estado) {
        String sql = "UPDATE reservas SET estado=? WHERE id_reserva=?";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, estado.name());
            ps.setInt(2, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error estado reserva: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM reservas WHERE id_reserva=?";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error delete reserva: " + e.getMessage());
            return false;
        }
    }
}
