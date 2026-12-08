package org.poli.sockets;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.*;

public class ServidorApp extends Application {

    private static final int PUERTO = 59420;
    private TextArea txtLog;
    private ServerSocket serverSocket;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Servidor Transaccional RRHH - Puerto " + PUERTO);

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #ffffff; -fx-border-color: #000000; -fx-border-width: 2;");

        Label lblTitulo = new Label("Log del Servidor Transaccional");
        lblTitulo.setStyle("-fx-background-color: #1ec71e; -fx-text-fill: #ffff00; -fx-font-family: 'Consolas'; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 8px;");
        lblTitulo.setMaxWidth(Double.MAX_VALUE);
        lblTitulo.setAlignment(Pos.CENTER);

        txtLog = new TextArea();
        txtLog.setEditable(false);
        txtLog.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 14px; -fx-control-inner-background: #ffffff; -fx-text-fill: #000000;");
        VBox.setMargin(txtLog, new Insets(10));

        root.setTop(lblTitulo);
        root.setCenter(txtLog);

        Scene scene = new Scene(root, 500, 340);
        primaryStage.setScene(scene);
        primaryStage.setOnCloseRequest(e -> detenerServidor());
        primaryStage.show();

        iniciarServidor();
    }

    private void iniciarServidor() {
        Thread serverThread = new Thread(() -> {
            try {
                serverSocket = new ServerSocket(PUERTO);
                agregarLog("Servidor Transaccional iniciado y escuchando en puerto " + PUERTO);

                while (!serverSocket.isClosed()) {
                    Socket socketCliente = serverSocket.accept();
                    new ManejadorCliente(socketCliente).start();
                }
            } catch (IOException e) {
                if (serverSocket != null && !serverSocket.isClosed()) {
                    agregarLog("Error en el servidor: " + e.getMessage());
                }
            }
        });
        serverThread.setDaemon(true);
        serverThread.start();
    }

    private void agregarLog(String mensaje) {
        Platform.runLater(() -> txtLog.appendText(mensaje + "\n"));
    }

    private void detenerServidor() {
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        Platform.exit();
        System.exit(0);
    }

    // =========================================================================
    // Hilo independiente para atender las transacciones de cada Cliente
    // =========================================================================
    private class ManejadorCliente extends Thread {
        private final Socket socket;

        public ManejadorCliente(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            String clienteIP = socket.getInetAddress().getHostAddress();
            agregarLog("Cliente conectado desde: " + clienteIP);

            try (
                    BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    PrintWriter salida = new PrintWriter(socket.getOutputStream(), true)
            ) {
                String peticion;
                while ((peticion = entrada.readLine()) != null) {
                    if (peticion.equalsIgnoreCase("SALIR")) {
                        break;
                    }
                    String respuesta = procesarPeticion(peticion);
                    // El servidor envía el resultado para que SOLO se visualice en el cliente
                    salida.println(respuesta);
                }
            } catch (IOException e) {
                agregarLog("Conexión finalizada con cliente " + clienteIP);
            } finally {
                try {
                    socket.close();
                } catch (IOException ignored) {
                }
                agregarLog("Cliente desconectado: " + clienteIP);
            }
        }

        private String procesarPeticion(String peticion) {
            String[] partes = peticion.split("\\|", -1);
            String comando = partes[0].toUpperCase();
            agregarLog("Ejecutando transacción: " + comando);

            try {
                switch (comando) {
                    case "INSERT_PAIS":
                        return insertarPais(partes[1]);
                    case "INSERT_CIUDAD":
                        return insertarCiudad(Integer.parseInt(partes[1]), partes[2]);
                    case "INSERT_LOCALIZACION":
                        return insertarLocalizacion(Integer.parseInt(partes[1]), partes[2]);
                    case "INSERT_DEPARTAMENTO":
                        return insertarDepartamento(partes[1], Integer.parseInt(partes[2]));
                    case "INSERT_CARGO":
                        return insertarCargo(partes[1], Double.parseDouble(partes[2]), Double.parseDouble(partes[3]));
                    case "INSERT_EMPLEADO":
                        return insertarEmpleado(partes);
                    case "SELECT_EMPLEADO":
                        return consultarEmpleado(Integer.parseInt(partes[1]));
                    case "UPDATE_DIRECCION":
                        return actualizarDireccionYCiudad(Integer.parseInt(partes[1]), partes[2], Integer.parseInt(partes[3]));
                    case "UPDATE_EMPLEADO":
                        return actualizarDatosEmpleado(
                                Integer.parseInt(partes[1]),
                                partes[2],
                                Double.parseDouble(partes[3]),
                                Double.parseDouble(partes[4])
                        );
                    case "DELETE_EMPLEADO":
                        return retirarEmpleado(Integer.parseInt(partes[1]));
                    default:
                        return "ERROR|Comando no reconocido: " + comando;
                }
            } catch (Exception e) {
                return "ERROR|Error procesando " + comando + ": " + e.getMessage();
            }
        }

        // ---------------------------------------------------------------------
        // 1. OPERACIONES INSERT
        // ---------------------------------------------------------------------
        private String insertarPais(String nombre) {
            String sql = "INSERT INTO PAISES (pais_nombre) VALUES (?)";
            try (Connection con = ConexionDB.obtenerConexion()) {
                con.setAutoCommit(false);
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, nombre);
                    ps.executeUpdate();
                    ResultSet keys = ps.getGeneratedKeys();
                    int idGenerado = keys.next() ? keys.getInt(1) : -1;
                    con.commit();
                    return "OK|País insertado correctamente. ID generado: " + idGenerado;
                } catch (SQLException ex) {
                    con.rollback();
                    return "ERROR|No se pudo insertar el país: " + ex.getMessage();
                }
            } catch (SQLException e) {
                return "ERROR|Error de conexión: " + e.getMessage();
            }
        }

        private String insertarCiudad(int paisId, String nombre) {
            String sql = "INSERT INTO CIUDADES (ciud_pais_ID, ciud_nombre) VALUES (?, ?)";
            try (Connection con = ConexionDB.obtenerConexion()) {
                con.setAutoCommit(false);
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, paisId);
                    ps.setString(2, nombre);
                    ps.executeUpdate();
                    ResultSet keys = ps.getGeneratedKeys();
                    int idGenerado = keys.next() ? keys.getInt(1) : -1;
                    con.commit();
                    return "OK|Ciudad insertada correctamente. ID generado: " + idGenerado;
                } catch (SQLException ex) {
                    con.rollback();
                    return "ERROR|No se pudo insertar la ciudad: " + ex.getMessage();
                }
            } catch (SQLException e) {
                return "ERROR|Error de conexión: " + e.getMessage();
            }
        }

        private String insertarLocalizacion(int ciudadId, String direccion) {
            String sql = "INSERT INTO LOCALIZACIONES (localiz_ciudad_ID, localiz_direccion) VALUES (?, ?)";
            try (Connection con = ConexionDB.obtenerConexion()) {
                con.setAutoCommit(false);
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, ciudadId);
                    ps.setString(2, direccion);
                    ps.executeUpdate();
                    ResultSet keys = ps.getGeneratedKeys();
                    int idGenerado = keys.next() ? keys.getInt(1) : -1;
                    con.commit();
                    return "OK|Localización insertada correctamente. ID generado: " + idGenerado;
                } catch (SQLException ex) {
                    con.rollback();
                    return "ERROR|No se pudo insertar la localización: " + ex.getMessage();
                }
            } catch (SQLException e) {
                return "ERROR|Error de conexión: " + e.getMessage();
            }
        }

        private String insertarDepartamento(String nombre, int localizId) {
            String sql = "INSERT INTO DEPARTAMENTOS (dpto_nombre, dpto_localiz_ID) VALUES (?, ?)";
            try (Connection con = ConexionDB.obtenerConexion()) {
                con.setAutoCommit(false);
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, nombre);
                    ps.setInt(2, localizId);
                    ps.executeUpdate();
                    ResultSet keys = ps.getGeneratedKeys();
                    int idGenerado = keys.next() ? keys.getInt(1) : -1;
                    con.commit();
                    return "OK|Departamento insertado correctamente. ID generado: " + idGenerado;
                } catch (SQLException ex) {
                    con.rollback();
                    return "ERROR|No se pudo insertar el departamento: " + ex.getMessage();
                }
            } catch (SQLException e) {
                return "ERROR|Error de conexión: " + e.getMessage();
            }
        }

        private String insertarCargo(String nombre, double sueldoMin, double sueldoMax) {
            String sql = "INSERT INTO CARGOS (cargo_nombre, cargo_sueldo_minimo, cargo_sueldo_maximo) VALUES (?, ?, ?)";
            try (Connection con = ConexionDB.obtenerConexion()) {
                con.setAutoCommit(false);
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, nombre);
                    ps.setDouble(2, sueldoMin);
                    ps.setDouble(3, sueldoMax);
                    ps.executeUpdate();
                    ResultSet keys = ps.getGeneratedKeys();
                    int idGenerado = keys.next() ? keys.getInt(1) : -1;
                    con.commit();
                    return "OK|Cargo insertado correctamente. ID generado: " + idGenerado;
                } catch (SQLException ex) {
                    con.rollback();
                    return "ERROR|No se pudo insertar el cargo: " + ex.getMessage();
                }
            } catch (SQLException e) {
                return "ERROR|Error de conexión: " + e.getMessage();
            }
        }

        private String insertarEmpleado(String[] p) {
            // Formato: INSERT_EMPLEADO|pNombre|sNombre|email|fechaNac|sueldo|comision|cargoId|gerenteId|dptoId
            String sql = "INSERT INTO EMPLEADOS (empl_primer_nombre, empl_segundo_nombre, empl_email, "
                    + "empl_fecha_nac, empl_sueldo, empl_comision, empl_cargo_ID, empl_Gerente_ID, empl_dpto_ID, empl_estado) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'ACTIVO')";
            try (Connection con = ConexionDB.obtenerConexion()) {
                con.setAutoCommit(false);
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, p[1]);
                    if (p[2].isEmpty()) ps.setNull(2, Types.VARCHAR); else ps.setString(2, p[2]);
                    ps.setString(3, p[3]);
                    ps.setDate(4, Date.valueOf(p[4])); // Formato YYYY-MM-DD
                    ps.setDouble(5, Double.parseDouble(p[5]));
                    ps.setDouble(6, Double.parseDouble(p[6]));
                    ps.setInt(7, Integer.parseInt(p[7]));
                    if (p[8].isEmpty()) ps.setNull(8, Types.INTEGER); else ps.setInt(8, Integer.parseInt(p[8]));
                    ps.setInt(9, Integer.parseInt(p[9]));

                    ps.executeUpdate();
                    ResultSet keys = ps.getGeneratedKeys();
                    int idGenerado = keys.next() ? keys.getInt(1) : -1;
                    con.commit();
                    return "OK|Empleado insertado correctamente. ID generado: " + idGenerado;
                } catch (SQLException ex) {
                    con.rollback();
                    return "ERROR|No se pudo insertar el empleado: " + ex.getMessage();
                }
            } catch (SQLException e) {
                return "ERROR|Error de conexión: " + e.getMessage();
            }
        }

        // ---------------------------------------------------------------------
        // 2. OPERACIÓN SELECT
        // ---------------------------------------------------------------------
        private String consultarEmpleado(int emplId) {
            String sql = "SELECT e.empl_ID, e.empl_primer_nombre, e.empl_segundo_nombre, e.empl_email, "
                    + "e.empl_fecha_nac, e.empl_sueldo, e.empl_comision, e.empl_estado, "
                    + "c.cargo_nombre, d.dpto_nombre, l.localiz_direccion, ci.ciud_nombre, pa.pais_nombre "
                    + "FROM EMPLEADOS e "
                    + "JOIN CARGOS c ON e.empl_cargo_ID = c.cargo_ID "
                    + "JOIN DEPARTAMENTOS d ON e.empl_dpto_ID = d.dpto_ID "
                    + "JOIN LOCALIZACIONES l ON d.dpto_localiz_ID = l.localiz_ID "
                    + "JOIN CIUDADES ci ON l.localiz_ciudad_ID = ci.ciud_ID "
                    + "JOIN PAISES pa ON ci.ciud_pais_ID = pa.pais_ID "
                    + "WHERE e.empl_ID = ?";

            try (Connection con = ConexionDB.obtenerConexion();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, emplId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String segundoNombre = rs.getString("empl_segundo_nombre");
                        String nombreCompleto = rs.getString("empl_primer_nombre")
                                + (segundoNombre != null ? " " + segundoNombre : "");

                        // Usamos <<BR>> como salto de línea para enviarlo en una sola trama TCP
                        String info = "=== DATOS DEL EMPLEADO ==="
                                + "<<BR>>ID: " + rs.getInt("empl_ID")
                                + "<<BR>>Nombre: " + nombreCompleto
                                + "<<BR>>Email: " + rs.getString("empl_email")
                                + "<<BR>>Fecha Nac.: " + rs.getDate("empl_fecha_nac")
                                + "<<BR>>Sueldo: $" + rs.getBigDecimal("empl_sueldo")
                                + "<<BR>>Comisión: " + rs.getBigDecimal("empl_comision") + "%"
                                + "<<BR>>Estado: " + rs.getString("empl_estado")
                                + "<<BR>>Cargo: " + rs.getString("cargo_nombre")
                                + "<<BR>>Departamento: " + rs.getString("dpto_nombre")
                                + "<<BR>>Dirección: " + rs.getString("localiz_direccion")
                                + "<<BR>>Ciudad: " + rs.getString("ciud_nombre")
                                + "<<BR>>País: " + rs.getString("pais_nombre");
                        return "OK|" + info;
                    } else {
                        return "ERROR|No se encontró ningún empleado con ID: " + emplId;
                    }
                }
            } catch (SQLException e) {
                return "ERROR|Error consultando empleado: " + e.getMessage();
            }
        }

        // ---------------------------------------------------------------------
        // 3. OPERACIÓN UPDATE
        // ---------------------------------------------------------------------
        private String actualizarDireccionYCiudad(int emplId, String nuevaDireccion, int nuevaCiudadId) {
            String sqlBuscarLoc = "SELECT d.dpto_localiz_ID FROM EMPLEADOS e "
                    + "JOIN DEPARTAMENTOS d ON e.empl_dpto_ID = d.dpto_ID WHERE e.empl_ID = ?";
            String sqlUpdateLoc = "UPDATE LOCALIZACIONES SET localiz_direccion = ?, localiz_ciudad_ID = ? "
                    + "WHERE localiz_ID = ?";

            try (Connection con = ConexionDB.obtenerConexion()) {
                con.setAutoCommit(false);
                try (PreparedStatement psBuscar = con.prepareStatement(sqlBuscarLoc)) {
                    psBuscar.setInt(1, emplId);
                    ResultSet rs = psBuscar.executeQuery();
                    if (!rs.next()) {
                        con.rollback();
                        return "ERROR|No se encontró el empleado con ID: " + emplId;
                    }
                    int localizId = rs.getInt("dpto_localiz_ID");

                    try (PreparedStatement psUpdate = con.prepareStatement(sqlUpdateLoc)) {
                        psUpdate.setString(1, nuevaDireccion);
                        psUpdate.setInt(2, nuevaCiudadId);
                        psUpdate.setInt(3, localizId);
                        int filas = psUpdate.executeUpdate();
                        if (filas == 1) {
                            con.commit();
                            return "OK|Dirección y ciudad actualizadas correctamente para el empleado ID " + emplId
                                    + " (Localización ID " + localizId + ").";
                        } else {
                            con.rollback();
                            return "ERROR|No se pudo actualizar la localización.";
                        }
                    }
                } catch (SQLException ex) {
                    con.rollback();
                    return "ERROR|Error en la transacción UPDATE (rollback ejecutado): " + ex.getMessage();
                }
            } catch (SQLException e) {
                return "ERROR|Error de conexión: " + e.getMessage();
            }
        }

        private String actualizarDatosEmpleado(int emplId, String nuevoEmail, double nuevoSueldo, double nuevaComision) {
            String sql = "UPDATE EMPLEADOS SET empl_email = ?, empl_sueldo = ?, empl_comision = ? WHERE empl_ID = ?";
            try (Connection con = ConexionDB.obtenerConexion()) {
                con.setAutoCommit(false);
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, nuevoEmail);
                    ps.setDouble(2, nuevoSueldo);
                    ps.setDouble(3, nuevaComision);
                    ps.setInt(4, emplId);
                    int filas = ps.executeUpdate();
                    if (filas == 1) {
                        con.commit();
                        return "OK|Datos del empleado ID " + emplId + " actualizados correctamente.";
                    } else {
                        con.rollback();
                        return "ERROR|No se encontró el empleado con ID: " + emplId;
                    }
                } catch (SQLException ex) {
                    con.rollback();
                    return "ERROR|Error actualizando empleado (rollback ejecutado): " + ex.getMessage();
                }
            } catch (SQLException e) {
                return "ERROR|Error de conexión: " + e.getMessage();
            }
        }

        // ---------------------------------------------------------------------
        // 4. OPERACIÓN DELETE
        // ---------------------------------------------------------------------
        private String retirarEmpleado(int emplId) {
            String sqlBuscar = "SELECT empl_cargo_ID, empl_dpto_ID, empl_estado FROM EMPLEADOS WHERE empl_ID = ?";
            String sqlInsertHist = "INSERT INTO HISTORICO (emphist_empl_ID, emphist_fecha_retiro, emphist_cargo_ID, emphist_dpto_ID) "
                    + "VALUES (?, CURDATE(), ?, ?)";
            String sqlMarcarBorrado = "UPDATE EMPLEADOS SET empl_estado = 'BORRADO' WHERE empl_ID = ?";

            try (Connection con = ConexionDB.obtenerConexion()) {
                con.setAutoCommit(false);
                try (PreparedStatement psBuscar = con.prepareStatement(sqlBuscar)) {
                    psBuscar.setInt(1, emplId);
                    ResultSet rs = psBuscar.executeQuery();
                    if (!rs.next()) {
                        con.rollback();
                        return "ERROR|No se encontró el empleado con ID: " + emplId;
                    }
                    if ("BORRADO".equalsIgnoreCase(rs.getString("empl_estado"))) {
                        con.rollback();
                        return "ERROR|El empleado ID " + emplId + " ya se encuentra marcado como BORRADO.";
                    }

                    int cargoId = rs.getInt("empl_cargo_ID");
                    int dptoId = rs.getInt("empl_dpto_ID");

                    // Paso 1: Insertar en HISTORICO
                    try (PreparedStatement psHist = con.prepareStatement(sqlInsertHist)) {
                        psHist.setInt(1, emplId);
                        psHist.setInt(2, cargoId);
                        psHist.setInt(3, dptoId);
                        psHist.executeUpdate();
                    }

                    // Paso 2: Marcar como BORRADO en EMPLEADOS
                    try (PreparedStatement psUpd = con.prepareStatement(sqlMarcarBorrado)) {
                        psUpd.setInt(1, emplId);
                        psUpd.executeUpdate();
                    }

                    // Confirmar ambas operaciones juntas
                    con.commit();
                    return "OK|Retiro exitoso: Empleado ID " + emplId
                            + " registrado en HISTORICO y marcado como BORRADO en EMPLEADOS.";
                } catch (SQLException ex) {
                    con.rollback();
                    return "ERROR|Error en retiro (rollback ejecutado): " + ex.getMessage();
                }
            } catch (SQLException e) {
                return "ERROR|Error de conexión: " + e.getMessage();
            }
        }
    }
}