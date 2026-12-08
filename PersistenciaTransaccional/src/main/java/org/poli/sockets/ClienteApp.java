package org.poli.sockets;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClienteApp extends Application {

    private Stage mainStage;
    private Socket socket;
    private BufferedReader entrada;
    private PrintWriter salida;

    private TextArea txtResultados;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        this.mainStage = primaryStage;
        mostrarVentanaConexion();
    }

    // =========================================================================
    // Ventana 1: Conexión al Socket Servidor
    // =========================================================================
    private void mostrarVentanaConexion() {
        mainStage.setTitle("Conectar al Servidor Transaccional");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(12);
        grid.setHgap(15);
        grid.setStyle("-fx-background-color: #d6d9df;");

        Label lblIp = new Label("IP del Servidor:");
        TextField txtIp = new TextField("127.0.0.1");
        txtIp.setPrefWidth(220);

        Label lblPuerto = new Label("Puerto de la conexión:");
        TextField txtPuerto = new TextField("59420");

        Button btnCancelar = new Button("Cancelar");
        Button btnConectar = new Button("Conectar");
        btnConectar.setDefaultButton(true);

        HBox boxBotones = new HBox(10, btnCancelar, btnConectar);
        boxBotones.setAlignment(Pos.CENTER_RIGHT);

        grid.add(lblIp, 0, 0);
        grid.add(txtIp, 1, 0);
        grid.add(lblPuerto, 0, 1);
        grid.add(txtPuerto, 1, 1);
        grid.add(boxBotones, 1, 2);

        btnCancelar.setOnAction(e -> Platform.exit());
        btnConectar.setOnAction(e -> {
            try {
                String ip = txtIp.getText().trim();
                int puerto = Integer.parseInt(txtPuerto.getText().trim());
                conectarAlServidor(ip, puerto);
            } catch (NumberFormatException ex) {
                mostrarAlerta("Puerto inválido", "Ingrese un número de puerto válido.");
            }
        });

        Scene scene = new Scene(grid, 390, 155);
        mainStage.setScene(scene);
        mainStage.show();
    }

    private void conectarAlServidor(String ip, int puerto) {
        try {
            socket = new Socket(ip, puerto);
            entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            salida = new PrintWriter(socket.getOutputStream(), true);

            mostrarVentanaTransacciones();
        } catch (IOException ex) {
            mostrarAlerta("Error de conexión", "No se pudo conectar al servidor: " + ex.getMessage());
        }
    }

    // =========================================================================
    // Ventana 2: Panel de Operaciones Transaccionales (CRUD)
    // =========================================================================
    private void mostrarVentanaTransacciones() {
        mainStage.setTitle("Cliente Transaccional - Recursos Humanos");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f4f6f9;");

        Label lblCabecera = new Label("SISTEMA TRANSACCIONAL RRHH (CLIENTE)");
        lblCabecera.setStyle("-fx-background-color: #1ec71e; -fx-text-fill: #ffff00; -fx-font-family: 'Consolas'; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 10px;");
        lblCabecera.setMaxWidth(Double.MAX_VALUE);
        lblCabecera.setAlignment(Pos.CENTER);

        // Pestañas con todas las operaciones obligatorias
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        tabPane.getTabs().addAll(
                crearTabCatalogos(),
                crearTabEmpleado(),
                crearTabConsultar(),
                crearTabActualizar(),
                crearTabRetirar()
        );

        // Área inferior de resultados (visualización exclusiva en el cliente)
        txtResultados = new TextArea();
        txtResultados.setEditable(false);
        txtResultados.setPrefHeight(190);
        txtResultados.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 13px;");
        txtResultados.setText("Conectado al servidor. Seleccione una pestaña para enviar transacciones.\n");

        Button btnLimpiar = new Button("Limpiar resultados");
        btnLimpiar.setOnAction(e -> txtResultados.clear());

        HBox barraResultados = new HBox(10, new Label("Resultados del Servidor (solo visibles en Cliente):"), btnLimpiar);
        barraResultados.setAlignment(Pos.CENTER_LEFT);
        barraResultados.setPadding(new Insets(6, 10, 4, 10));

        VBox bottomBox = new VBox(barraResultados, txtResultados);
        bottomBox.setPadding(new Insets(0, 10, 10, 10));

        root.setTop(lblCabecera);
        root.setCenter(tabPane);
        root.setBottom(bottomBox);

        Scene scene = new Scene(root, 680, 620);
        mainStage.setScene(scene);
        mainStage.setOnCloseRequest(e -> cerrarConexion());
    }

    // -------------------------------------------------------------------------
    // Pestaña 1: Crear País, Ciudad, Localización, Departamento y Cargo (5a)
    // -------------------------------------------------------------------------
    private Tab crearTabCatalogos() {
        VBox contenedor = new VBox(10);
        contenedor.setPadding(new Insets(12));

        // 1. País
        TextField txtPais = new TextField();
        txtPais.setPromptText("Ej: Perú");
        Button btnPais = new Button("Crear País");
        btnPais.setOnAction(e -> enviarComando("INSERT_PAIS|" + txtPais.getText().trim()));
        HBox rowPais = new HBox(8, new Label("País:"), txtPais, btnPais);
        rowPais.setAlignment(Pos.CENTER_LEFT);

        // 2. Ciudad
        TextField txtCiudPaisId = new TextField();
        txtCiudPaisId.setPromptText("ID País");
        txtCiudPaisId.setPrefWidth(70);
        TextField txtCiudNombre = new TextField();
        txtCiudNombre.setPromptText("Ej: Lima");
        Button btnCiudad = new Button("Crear Ciudad");
        btnCiudad.setOnAction(e -> enviarComando("INSERT_CIUDAD|" + txtCiudPaisId.getText().trim() + "|" + txtCiudNombre.getText().trim()));
        HBox rowCiudad = new HBox(8, new Label("Ciudad:"), txtCiudPaisId, txtCiudNombre, btnCiudad);
        rowCiudad.setAlignment(Pos.CENTER_LEFT);

        // 3. Localización
        TextField txtLocCiudId = new TextField();
        txtLocCiudId.setPromptText("ID Ciudad");
        txtLocCiudId.setPrefWidth(80);
        TextField txtLocDir = new TextField();
        txtLocDir.setPromptText("Ej: Av. Javier Prado 450, Lima");
        txtLocDir.setPrefWidth(220);
        Button btnLoc = new Button("Crear Localización");
        btnLoc.setOnAction(e -> enviarComando("INSERT_LOCALIZACION|" + txtLocCiudId.getText().trim() + "|" + txtLocDir.getText().trim()));
        HBox rowLoc = new HBox(8, new Label("Localización:"), txtLocCiudId, txtLocDir, btnLoc);
        rowLoc.setAlignment(Pos.CENTER_LEFT);

        // 4. Departamento
        TextField txtDptoNombre = new TextField();
        txtDptoNombre.setPromptText("Ej: Analítica de Datos");
        TextField txtDptoLocId = new TextField();
        txtDptoLocId.setPromptText("ID Localiz.");
        txtDptoLocId.setPrefWidth(85);
        Button btnDpto = new Button("Crear Depto");
        btnDpto.setOnAction(e -> enviarComando("INSERT_DEPARTAMENTO|" + txtDptoNombre.getText().trim() + "|" + txtDptoLocId.getText().trim()));
        HBox rowDpto = new HBox(8, new Label("Departamento:"), txtDptoNombre, txtDptoLocId, btnDpto);
        rowDpto.setAlignment(Pos.CENTER_LEFT);

        // 5. Cargo
        TextField txtCargoNom = new TextField();
        txtCargoNom.setPromptText("Ej: Científico de Datos");
        TextField txtCargoMin = new TextField();
        txtCargoMin.setPromptText("Sueldo Mín");
        txtCargoMin.setPrefWidth(95);
        TextField txtCargoMax = new TextField();
        txtCargoMax.setPromptText("Sueldo Máx");
        txtCargoMax.setPrefWidth(95);
        Button btnCargo = new Button("Crear Cargo");
        btnCargo.setOnAction(e -> enviarComando("INSERT_CARGO|" + txtCargoNom.getText().trim() + "|"
                + txtCargoMin.getText().trim() + "|" + txtCargoMax.getText().trim()));
        HBox rowCargo = new HBox(8, new Label("Cargo:"), txtCargoNom, txtCargoMin, txtCargoMax, btnCargo);
        rowCargo.setAlignment(Pos.CENTER_LEFT);

        contenedor.getChildren().addAll(
                new Label("Creación en orden jerárquico (Punto 5a):"),
                rowPais, new Separator(),
                rowCiudad, new Separator(),
                rowLoc, new Separator(),
                rowDpto, new Separator(),
                rowCargo
        );

        return new Tab("1. Crear Catálogos", new ScrollPane(contenedor));
    }

    // -------------------------------------------------------------------------
    // Pestaña 2: Insertar Empleado (3a / 5a)
    // -------------------------------------------------------------------------
    private Tab crearTabEmpleado() {
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(12));
        grid.setHgap(10);
        grid.setVgap(8);

        TextField txtPNombre = new TextField();
        TextField txtSNombre = new TextField();
        txtSNombre.setPromptText("(Opcional)");
        TextField txtEmail = new TextField();
        TextField txtFechaNac = new TextField();
        txtFechaNac.setPromptText("YYYY-MM-DD");
        TextField txtSueldo = new TextField();
        TextField txtComision = new TextField("0.00");
        TextField txtCargoId = new TextField();
        TextField txtGerenteId = new TextField();
        txtGerenteId.setPromptText("(Opcional)");
        TextField txtDptoId = new TextField();

        grid.add(new Label("Primer Nombre:"), 0, 0);   grid.add(txtPNombre, 1, 0);
        grid.add(new Label("Segundo Nombre:"), 2, 0);  grid.add(txtSNombre, 3, 0);
        grid.add(new Label("Email:"), 0, 1);           grid.add(txtEmail, 1, 1);
        grid.add(new Label("Fecha Nac.:"), 2, 1);      grid.add(txtFechaNac, 3, 1);
        grid.add(new Label("Sueldo:"), 0, 2);          grid.add(txtSueldo, 1, 2);
        grid.add(new Label("Comisión (%):"), 2, 2);    grid.add(txtComision, 3, 2);
        grid.add(new Label("Cargo ID:"), 0, 3);        grid.add(txtCargoId, 1, 3);
        grid.add(new Label("Gerente ID:"), 2, 3);      grid.add(txtGerenteId, 3, 3);
        grid.add(new Label("Depto ID:"), 0, 4);        grid.add(txtDptoId, 1, 4);

        Button btnInsertar = new Button("Insertar Empleado");
        btnInsertar.setOnAction(e -> {
            String cmd = String.join("|",
                    "INSERT_EMPLEADO",
                    txtPNombre.getText().trim(),
                    txtSNombre.getText().trim(),
                    txtEmail.getText().trim(),
                    txtFechaNac.getText().trim(),
                    txtSueldo.getText().trim(),
                    txtComision.getText().trim(),
                    txtCargoId.getText().trim(),
                    txtGerenteId.getText().trim(),
                    txtDptoId.getText().trim()
            );
            enviarComando(cmd);
        });
        grid.add(btnInsertar, 1, 5);

        return new Tab("2. Crear Empleado", grid);
    }

    // -------------------------------------------------------------------------
    // Pestaña 3: Consultar Empleado (3c / 5b)
    // -------------------------------------------------------------------------
    private Tab crearTabConsultar() {
        VBox box = new VBox(12);
        box.setPadding(new Insets(15));

        TextField txtEmplId = new TextField();
        txtEmplId.setPromptText("Ingrese ID del empleado (Ej: 6)");
        txtEmplId.setMaxWidth(220);

        Button btnConsultar = new Button("Consultar Empleado (SELECT)");
        btnConsultar.setOnAction(e -> enviarComando("SELECT_EMPLEADO|" + txtEmplId.getText().trim()));

        box.getChildren().addAll(
                new Label("Consulta completa de empleado (incluye cargo, depto, dirección y ciudad):"),
                txtEmplId,
                btnConsultar
        );
        return new Tab("3. Consultar", box);
    }

    // -------------------------------------------------------------------------
    // Pestaña 4: Actualizar Dirección/Ciudad (5d) y Datos del Empleado (3b)
    // -------------------------------------------------------------------------
    private Tab crearTabActualizar() {
        VBox box = new VBox(12);
        box.setPadding(new Insets(12));

        // Bloque A: Cambio de Dirección y Ciudad
        GridPane gDir = new GridPane();
        gDir.setHgap(10);
        gDir.setVgap(8);

        TextField txtDirEmplId = new TextField();
        txtDirEmplId.setPromptText("ID Empleado");
        TextField txtNuevaDir = new TextField();
        txtNuevaDir.setPromptText("Ej: Carrera 15 # 88-21, Bogotá");
        txtNuevaDir.setPrefWidth(250);
        TextField txtNuevaCiudId = new TextField();
        txtNuevaCiudId.setPromptText("ID Nueva Ciudad (Ej: 2)");

        Button btnUpdDir = new Button("Actualizar Dirección y Ciudad");
        btnUpdDir.setOnAction(e -> enviarComando("UPDATE_DIRECCION|"
                + txtDirEmplId.getText().trim() + "|"
                + txtNuevaDir.getText().trim() + "|"
                + txtNuevaCiudId.getText().trim()));

        gDir.add(new Label("Empleado ID:"), 0, 0);     gDir.add(txtDirEmplId, 1, 0);
        gDir.add(new Label("Nueva Dirección:"), 0, 1); gDir.add(txtNuevaDir, 1, 1);
        gDir.add(new Label("Nueva Ciudad ID:"), 0, 2); gDir.add(txtNuevaCiudId, 1, 2);
        gDir.add(btnUpdDir, 1, 3);

        // Bloque B: Actualizar Datos propios del Empleado
        GridPane gEmpl = new GridPane();
        gEmpl.setHgap(10);
        gEmpl.setVgap(8);

        TextField txtUpdId = new TextField();
        TextField txtUpdEmail = new TextField();
        TextField txtUpdSueldo = new TextField();
        TextField txtUpdCom = new TextField();

        Button btnUpdEmpl = new Button("Actualizar Datos Empleado");
        btnUpdEmpl.setOnAction(e -> enviarComando("UPDATE_EMPLEADO|"
                + txtUpdId.getText().trim() + "|"
                + txtUpdEmail.getText().trim() + "|"
                + txtUpdSueldo.getText().trim() + "|"
                + txtUpdCom.getText().trim()));

        gEmpl.add(new Label("Empleado ID:"), 0, 0);    gEmpl.add(txtUpdId, 1, 0);
        gEmpl.add(new Label("Nuevo Email:"), 2, 0);    gEmpl.add(txtUpdEmail, 3, 0);
        gEmpl.add(new Label("Nuevo Sueldo:"), 0, 1);   gEmpl.add(txtUpdSueldo, 1, 1);
        gEmpl.add(new Label("Nueva Comisión:"), 2, 1); gEmpl.add(txtUpdCom, 3, 1);
        gEmpl.add(btnUpdEmpl, 1, 2);

        box.getChildren().addAll(
                new Label("A. Cambio de Dirección y Ciudad (Punto 5d):"), gDir,
                new Separator(),
                new Label("B. Actualizar Email, Sueldo y Comisión (Punto 3b):"), gEmpl
        );

        return new Tab("4. Actualizar", new ScrollPane(box));
    }

    // -------------------------------------------------------------------------
    // Pestaña 5: Retirar Empleado
    // -------------------------------------------------------------------------
    private Tab crearTabRetirar() {
        VBox box = new VBox(12);
        box.setPadding(new Insets(15));

        TextField txtEmplId = new TextField();
        txtEmplId.setPromptText("Ingrese ID del empleado a retirar");
        txtEmplId.setMaxWidth(220);

        Button btnRetirar = new Button("Retirar Empleado (Histórico + Borrado)");
        btnRetirar.setStyle("-fx-background-color: #d9534f; -fx-text-fill: white; -fx-font-weight: bold;");
        btnRetirar.setOnAction(e -> enviarComando("DELETE_EMPLEADO|" + txtEmplId.getText().trim()));

        box.getChildren().addAll(
                new Label("Transacción atómica de retiro: inserta el registro en HISTORICO y marca el empleado como BORRADO."),
                txtEmplId,
                btnRetirar
        );
        return new Tab("5. Retirar (Delete)", box);
    }

    // =========================================================================
    // Envío de comando por Socket y recepción de respuesta en hilo separado
    // =========================================================================
    private void enviarComando(String comando) {
        Thread worker = new Thread(() -> {
            try {
                salida.println(comando);
                String respuesta = entrada.readLine();
                if (respuesta != null) {
                    String formateada = respuesta.replace("<<BR>>", "\n");
                    Platform.runLater(() -> txtResultados.appendText("\n> " + formateada + "\n"));
                } else {
                    Platform.runLater(() -> txtResultados.appendText("\n> El servidor cerró la conexión.\n"));
                }
            } catch (IOException ex) {
                Platform.runLater(() -> txtResultados.appendText("\n> Error de comunicación: " + ex.getMessage() + "\n"));
            }
        });
        worker.setDaemon(true);
        worker.start();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR, mensaje);
        alert.setTitle(titulo);
        alert.showAndWait();
    }

    private void cerrarConexion() {
        try {
            if (salida != null) {
                salida.println("SALIR");
            }
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException ignored) {
        }
        Platform.exit();
        System.exit(0);
    }
}