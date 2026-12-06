package org.example.et_gaelgodoy_jeremiasluna.bbdd;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {

    public static void main(String[] args) {

        try (Connection conexion = ConexionBD.conectar()) {

            System.out.println("Conexion exitosa a MySQL");
            System.out.println("Base de datos: " + conexion.getCatalog());

        } catch (SQLException e) {

            System.out.println("Error de conexion: " + e.getMessage());
        }
    }
}
