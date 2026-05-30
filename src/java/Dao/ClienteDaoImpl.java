package Dao;

import Interface.ICliente;
import Model.Cliente;
import Util.ConexionSingleton;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDaoImpl implements ICliente {

    private Cliente convertir(ResultSet rs) throws SQLException {
        Cliente c = new Cliente();
        c.setIdCliente(rs.getInt("id_cliente"));
        c.setTipoDocumento(rs.getString("tipo_documento"));
        c.setNumeroDocumento(rs.getString("numero_documento"));
        c.setNombresCompletos(rs.getString("nombres_completos"));
        c.setEmail(rs.getString("email"));
        c.setTelefono(rs.getString("telefono"));
        c.setDireccion(rs.getString("direccion"));

        Timestamp fecha = rs.getTimestamp("fecha_registro");
        if (fecha != null) {
            c.setFechaRegistro(fecha.toLocalDateTime());
        }

        return c;
    }

    @Override
    public List<Cliente> lista() {
        List<Cliente> data = new ArrayList<>();
        String sql = "SELECT * FROM clientes ORDER BY id_cliente DESC";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                data.add(convertir(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error lista clientes: " + e.getMessage());
        }

        return data;
    }

    @Override
    public boolean insert(Cliente c) {
        String sql = "INSERT INTO clientes(tipo_documento, numero_documento, nombres_completos, email, telefono, direccion) "
                   + "VALUES(?,?,?,?,?,?)";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, c.getTipoDocumento());
            ps.setString(2, c.getNumeroDocumento());
            ps.setString(3, c.getNombresCompletos());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getTelefono());
            ps.setString(6, c.getDireccion());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error insert cliente: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Cliente c) {
        String sql = "UPDATE clientes SET tipo_documento=?, numero_documento=?, nombres_completos=?, email=?, telefono=?, direccion=? "
                   + "WHERE id_cliente=?";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, c.getTipoDocumento());
            ps.setString(2, c.getNumeroDocumento());
            ps.setString(3, c.getNombresCompletos());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getTelefono());
            ps.setString(6, c.getDireccion());
            ps.setInt(7, c.getIdCliente());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error update cliente: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Cliente searchById(int id) {
        String sql = "SELECT * FROM clientes WHERE id_cliente=?";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertir(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error buscar cliente: " + e.getMessage());
        }

        return null;
    }

    @Override
    public Cliente searchByDocumento(String documento) {
        String sql = "SELECT * FROM clientes WHERE numero_documento=? LIMIT 1";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, documento);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertir(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error buscar cliente por documento: " + e.getMessage());
        }

        return null;
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM clientes WHERE id_cliente=?";

        try (Connection cn = ConexionSingleton.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error delete cliente: " + e.getMessage());
            return false;
        }
    }
}
