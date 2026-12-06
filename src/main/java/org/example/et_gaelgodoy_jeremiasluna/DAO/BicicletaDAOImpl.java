package org.example.et_gaelgodoy_jeremiasluna.dao;

import org.example.et_gaelgodoy_jeremiasluna.MODEL.*;
import org.example.et_gaelgodoy_jeremiasluna.bbdd.ConexionBD;
import org.example.et_gaelgodoy_jeremiasluna.bbdd.PersistenciaException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BicicletaDAOImpl implements BicicletaDAO {

    private static final int TIPO_URBANA = 1;
    private static final int TIPO_MONTANA = 2;
    private static final int TIPO_ELECTRICA = 3;

    private static final int ESTADO_DISPONIBLE = 1;
    private static final int ESTADO_ARRENDADA = 2;
    private static final int ESTADO_MANTENCION = 3;

    private final ClienteDAO clienteDAO = new ClienteDAOImpl();

    @Override
    public List<Bicicleta> obtenerTodos() throws PersistenciaException {

        List<Bicicleta> bicicletas = new ArrayList<>();
        List<Cliente> clientes = clienteDAO.obtenerTodos();

        String sql = "SELECT codigo, id_tipo, marca, modelo, anio, " +
                "id_estado, id_cliente, dias_arriendo, cambios, " +
                "suspension, autonomia_km FROM bicicleta ORDER BY codigo";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String codigo = rs.getString("codigo");
                String marca = rs.getString("marca");
                String modelo = rs.getString("modelo");
                int anio = rs.getInt("anio");
                int tipo = rs.getInt("id_tipo");

                String estado = obtenerEstado(rs.getInt("id_estado"));

                Bicicleta bicicleta;

                switch (tipo) {

                    case TIPO_URBANA:
                        bicicleta = new Urbana(
                                codigo, marca, modelo, anio,
                                estado, rs.getInt("cambios")
                        );
                        break;

                    case TIPO_MONTANA:
                        bicicleta = new Montanna(
                                codigo, marca, modelo, anio,
                                estado, rs.getString("suspension")
                        );
                        break;

                    case TIPO_ELECTRICA:
                        bicicleta = new Electrica(
                                codigo, marca, modelo, anio,
                                estado, rs.getInt("autonomia_km")
                        );
                        break;

                    default:
                        throw new PersistenciaException("Tipo de bicicleta desconocido");
                }

                Cliente cliente = buscarCliente(
                        clientes, rs.getInt("id_cliente")
                );

                bicicleta.restaurarEstado(
                        estado,
                        cliente,
                        rs.getInt("dias_arriendo")
                );

                bicicletas.add(bicicleta);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener bicicletas", e);
        }

        return bicicletas;
    }

    @Override
    public void insertar(Bicicleta bicicleta) throws PersistenciaException {

        String sql = "INSERT INTO bicicleta " +
                "(codigo, id_tipo, marca, modelo, anio, id_estado, " +
                "id_cliente, dias_arriendo, cambios, suspension, autonomia_km) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, bicicleta.getCodigo());
            ps.setInt(2, obtenerTipoId(bicicleta));
            ps.setString(3, bicicleta.getMarca());
            ps.setString(4, bicicleta.getModelo());
            ps.setInt(5, bicicleta.getAnioFabricacion());
            ps.setInt(6, obtenerEstadoId(bicicleta.getEstado()));

            if (bicicleta.getCliente() != null) {
                ps.setInt(7, bicicleta.getCliente().getId());
            } else {
                ps.setNull(7, Types.INTEGER);
            }

            ps.setInt(8, bicicleta.getDiasArriendo());

            asignarDetalles(ps, bicicleta, 9);

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar bicicleta", e);
        }
    }

    @Override
    public void actualizar(Bicicleta bicicleta) throws PersistenciaException {

        String sql = "UPDATE bicicleta SET marca = ?, modelo = ?, " +
                "anio = ?, id_estado = ?, id_cliente = ?, dias_arriendo = ?, " +
                "cambios = ?, suspension = ?, autonomia_km = ? WHERE codigo = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, bicicleta.getMarca());
            ps.setString(2, bicicleta.getModelo());
            ps.setInt(3, bicicleta.getAnioFabricacion());
            ps.setInt(4, obtenerEstadoId(bicicleta.getEstado()));

            if (bicicleta.getCliente() != null) {
                ps.setInt(5, bicicleta.getCliente().getId());
            } else {
                ps.setNull(5, Types.INTEGER);
            }

            ps.setInt(6, bicicleta.getDiasArriendo());

            asignarDetalles(ps, bicicleta, 7);

            ps.setString(10, bicicleta.getCodigo());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar bicicleta", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {

        String sql = "DELETE FROM bicicleta WHERE codigo = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, codigo);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar bicicleta", e);
        }
    }

    private void asignarDetalles(PreparedStatement ps,
                                 Bicicleta bicicleta,
                                 int posicion) throws SQLException {

        ps.setNull(posicion, Types.INTEGER);
        ps.setNull(posicion + 1, Types.VARCHAR);
        ps.setNull(posicion + 2, Types.INTEGER);

        if (bicicleta instanceof Urbana urbana) {
            ps.setInt(posicion, urbana.getCambios());

        } else if (bicicleta instanceof Montanna montanna) {
            ps.setString(posicion + 1, montanna.getSuspension());

        } else if (bicicleta instanceof Electrica electrica) {
            ps.setInt(posicion + 2, electrica.getAutonomiaKm());
        }
    }

    private Cliente buscarCliente(List<Cliente> clientes, int id) {

        for (Cliente cliente : clientes) {
            if (cliente.getId() == id) {
                return cliente;
            }
        }

        return null;
    }

    private int obtenerTipoId(Bicicleta bicicleta) {

        if (bicicleta instanceof Urbana) {
            return TIPO_URBANA;
        }

        if (bicicleta instanceof Montanna) {
            return TIPO_MONTANA;
        }

        if (bicicleta instanceof Electrica) {
            return TIPO_ELECTRICA;
        }

        throw new PersistenciaException("Tipo de bicicleta desconocido");
    }

    private String obtenerEstado(int id) {

        switch (id) {

            case ESTADO_DISPONIBLE:
                return Bicicleta.ESTADO_DISPONIBLE;

            case ESTADO_ARRENDADA:
                return Bicicleta.ESTADO_ARRENDADA;

            case ESTADO_MANTENCION:
                return Bicicleta.ESTADO_EN_MANTENCION;

            default:
                throw new PersistenciaException("Estado desconocido");
        }
    }

    private int obtenerEstadoId(String estado) {

        if (Bicicleta.ESTADO_DISPONIBLE.equals(estado)) {
            return ESTADO_DISPONIBLE;
        }

        if (Bicicleta.ESTADO_ARRENDADA.equals(estado)) {
            return ESTADO_ARRENDADA;
        }

        if (Bicicleta.ESTADO_EN_MANTENCION.equals(estado)) {
            return ESTADO_MANTENCION;
        }

        throw new PersistenciaException("Estado desconocido");
    }
}
