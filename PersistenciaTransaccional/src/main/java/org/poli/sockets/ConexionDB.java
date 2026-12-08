package org.poli.sockets;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {

    // Parámetros de conexión a tu base de datos MySQL 8.4
    private static final String URL =
            "jdbc:mysql://localhost:3306/recursos_humanos"
                    + "?useSSL=false"
                    + "&allowPublicKeyRetrieval=true"
                    + "&serverTimezone=America/Bogota";

    private static final String USUARIO = "Poli01";
    private static final String PASSWORD = "Poli1234";

    /**
     * Abre y devuelve una conexión activa hacia MySQL.
     */
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }

    /**
     * Prueba rápida para verificar que Java se conecta correctamente a MySQL.
     */
    public static void main(String[] args) {
        try (Connection conn = obtenerConexion()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("¡Conexión exitosa a MySQL (recursos_humanos) como " + USUARIO + "!");
            }
        } catch (SQLException e) {
            System.err.println("Error al conectar con MySQL: " + e.getMessage());
            e.printStackTrace();
        }
    }
}