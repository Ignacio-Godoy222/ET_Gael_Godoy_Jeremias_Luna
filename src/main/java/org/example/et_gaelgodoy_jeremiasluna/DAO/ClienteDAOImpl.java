package org.example.et_gaelgodoy_jeremiasluna.dao;

import org.example.et_gaelgodoy_jeremiasluna.MODEL.Cliente;
import org.example.et_gaelgodoy_jeremiasluna.bbdd.ConexionBD;
import org.example.et_gaelgodoy_jeremiasluna.bbdd.PersistenciaException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO {

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {

        List<Cliente> clientes = new ArrayList<>();

        String sql = "SELECT id, nombre_completo, telefono FROM cliente ORDER BY nombre_completo";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Cliente cliente = new Cliente(
                        rs.getInt("id"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                );

                cliente.setId(rs.getInt("id"));
                clientes.add(cliente);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener clientes", e);
        }

        return clientes;
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {

        String sql = "INSERT INTO cliente (nombre_completo, telefono) VALUES (?, ?)";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, cliente.getNombreCompleto());
            ps.setString(2, cliente.getTelefono());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar cliente", e);
        }
    }
}