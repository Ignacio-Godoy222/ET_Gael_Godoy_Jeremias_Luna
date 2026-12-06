package org.example.et_gaelgodoy_jeremiasluna.CONTROLLER;

import org.example.et_gaelgodoy_jeremiasluna.bbdd.PersistenciaException;
import org.example.et_gaelgodoy_jeremiasluna.MODEL.Bicicleta;
import org.example.et_gaelgodoy_jeremiasluna.MODEL.Cliente;
import org.example.et_gaelgodoy_jeremiasluna.MODEL.Montanna;
import org.example.et_gaelgodoy_jeremiasluna.MODEL.Urbana;
import org.example.et_gaelgodoy_jeremiasluna.SERVICE.BicicletaService;
import org.example.et_gaelgodoy_jeremiasluna.SERVICE.ValidacionException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;
import java.util.Optional;


public class MainController {


    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    // ------------------------------------------------------------ indicadores (I4)
    @FXML private Label lblCantidad;
    @FXML private Label lblTotal;

    // ------------------------------------------------------------ clientes (C4)
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefono;

    // ------------------------------------------------------------ formulario bicicleta
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private Spinner<Integer> spnCambios;
    @FXML private ComboBox<String> cmbSuspension;
    @FXML private TextField txtAutonomia;

    // ------------------------------------------------------------ arriendo y estado
    @FXML private Label lblSeleccion;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private TextField txtDias;

    // ------------------------------------------------------------ mensajes y tabla
    @FXML private Label lblMensaje;
    @FXML private TableView<Bicicleta> tblBicicletas;
    @FXML private TableColumn<Bicicleta, String> colCodigo;
    @FXML private TableColumn<Bicicleta, String> colTipo;
    @FXML private TableColumn<Bicicleta, String> colMarca;
    @FXML private TableColumn<Bicicleta, String> colModelo;
    @FXML private TableColumn<Bicicleta, String> colAnio;
    @FXML private TableColumn<Bicicleta, String> colDetalle;
    @FXML private TableColumn<Bicicleta, String> colEstado;
    @FXML private TableColumn<Bicicleta, String> colCliente;
    @FXML private TableColumn<Bicicleta, String> colDias;
    @FXML private TableColumn<Bicicleta, String> colValor;
    @FXML private TableColumn<Bicicleta, String> colTotal;

    private final BicicletaService service = new BicicletaService();


    private final ObservableList<Bicicleta> bicicletas = FXCollections.observableArrayList();
    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();


    @FXML
    public void initialize() {
        // Tipos de bicicleta y suspensiones (textos fijos de las clases del modelo).
        cmbTipo.getItems().addAll(BicicletaService.URBANA, BicicletaService.MONTANA, BicicletaService.ELECTRICA);
        cmbSuspension.getItems().addAll(Montanna.SUSPENSION_RIGIDA, Montanna.SUSPENSION_DELANTERA, Montanna.SUSPENSION_DOBLE);

        // Spinner de cambios: mínimo 1, máximo 7, valor inicial 1.
        spnCambios.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(
                Urbana.CAMBIOS_MINIMO, Urbana.CAMBIOS_MAXIMO, Urbana.CAMBIOS_MINIMO));

        // Al cambiar el tipo, se habilita solo el campo propio de ese tipo.
        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> habilitarCamposPorTipo(nuevo));
        habilitarCamposPorTipo(null);

        // Al seleccionar una fila de la tabla, se muestra cuál quedó seleccionada.
        tblBicicletas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nueva) -> {
            if (nueva == null) {
                lblSeleccion.setText("Bicicleta seleccionada: ninguna");
            } else {
                lblSeleccion.setText("Bicicleta seleccionada: " + nueva);
            }
        });

        configurarTabla();
        tblBicicletas.setItems(bicicletas);
        cmbCliente.setItems(clientes);

        try {
            service.cargar();
            refrescarVista();
            mostrarInfo("Datos cargados: " + service.cantidadBicicletas() + " bicicleta(s) y "
                    + service.getClientes().size() + " cliente(s).");
        } catch (PersistenciaException e) {
            refrescarVista();
            mostrarError("Error de base de datos: " + e.getMessage() + " Revise que el servidor MySQL esté iniciado.");
        }
    }


    private void configurarTabla() {
        colCodigo.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getCodigo()));
        colTipo.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getTipo()));
        colMarca.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getMarca()));
        colModelo.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getModelo()));
        colAnio.setCellValueFactory(fila -> new SimpleStringProperty(String.valueOf(fila.getValue().getAnioFabricacion())));
        colDetalle.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getDetalle()));
        colEstado.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getEstado()));
        colCliente.setCellValueFactory(fila -> new SimpleStringProperty(textoCliente(fila.getValue())));
        colDias.setCellValueFactory(fila -> new SimpleStringProperty(textoDias(fila.getValue())));
        colValor.setCellValueFactory(fila -> new SimpleStringProperty(textoValor(fila.getValue())));
        colTotal.setCellValueFactory(fila -> new SimpleStringProperty(textoTotal(fila.getValue())));
    }

    // ================================================================ BOTONES

    @FXML
    private void onRegistrarCliente() {
        limpiarErrores();
        try {
            service.registrarCliente(txtNombreCliente.getText(), txtTelefono.getText());
            refrescarVista();
            txtNombreCliente.clear();
            txtTelefono.clear();
            mostrarExito("Cliente registrado correctamente.");
        } catch (ValidacionException e) {
            marcarError(campoDeError(e.getMessage()));
            mostrarError(e.getMessage());
        } catch (IllegalArgumentException e) {
            mostrarError("Dato no válido: " + e.getMessage());
        } catch (PersistenciaException e) {
            refrescarVista();
            mostrarError("Error de base de datos: " + e.getMessage());
        }
    }


    @FXML
    private void onRegistrarBicicleta() {
        limpiarErrores();
        try {
            service.registrarBicicleta(cmbTipo.getValue(), txtCodigo.getText(), txtMarca.getText(),
                    txtModelo.getText(), txtAnio.getText(), spnCambios.getValue(),
                    cmbSuspension.getValue(), txtAutonomia.getText());
            refrescarVista();
            String codigo = txtCodigo.getText().trim();
            limpiarFormularioBicicleta();
            mostrarExito("Bicicleta " + codigo + " registrada correctamente.");
        } catch (ValidacionException e) {
            marcarError(campoDeError(e.getMessage()));
            mostrarError(e.getMessage());
        } catch (IllegalArgumentException e) {
            mostrarError("Dato no válido: " + e.getMessage());
        } catch (PersistenciaException e) {
            refrescarVista();
            mostrarError("Error de base de datos: " + e.getMessage());
        }
    }


    @FXML
    private void onLimpiar() {
        limpiarFormularioBicicleta();
        limpiarErrores();
        mostrarInfo("Formulario limpio.");
    }


    @FXML
    private void onArrendar() {
        limpiarErrores();
        Bicicleta seleccionada = tblBicicletas.getSelectionModel().getSelectedItem();
        try {
            service.arrendar(seleccionada, cmbCliente.getValue(), txtDias.getText());
            refrescarVista();
            txtDias.clear();
            mostrarExito("Bicicleta " + seleccionada.getCodigo() + " arrendada correctamente.");
        } catch (ValidacionException e) {
            marcarError(campoDeError(e.getMessage()));
            mostrarError(e.getMessage());
        } catch (IllegalArgumentException e) {
            mostrarError("Dato no válido: " + e.getMessage());
        } catch (PersistenciaException e) {
            refrescarVista();
            mostrarError("Error de base de datos: " + e.getMessage());
        }
    }


    @FXML
    private void onDevolver() {
        limpiarErrores();
        Bicicleta seleccionada = tblBicicletas.getSelectionModel().getSelectedItem();
        try {
            service.devolver(seleccionada);
            refrescarVista();
            mostrarExito("Bicicleta " + seleccionada.getCodigo() + " devuelta: ahora está Disponible.");
        } catch (ValidacionException e) {
            marcarError(campoDeError(e.getMessage()));
            mostrarError(e.getMessage());
        } catch (IllegalArgumentException e) {
            mostrarError("Dato no válido: " + e.getMessage());
        } catch (PersistenciaException e) {
            refrescarVista();
            mostrarError("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void onEnviarMantencion() {
        limpiarErrores();
        Bicicleta seleccionada = tblBicicletas.getSelectionModel().getSelectedItem();
        try {
            service.enviarAMantencion(seleccionada); // Pendiente: implementar en BicicletaService.
            refrescarVista();
            mostrarExito("Bicicleta " + seleccionada.getCodigo() + " enviada a mantención.");
        } catch (ValidacionException e) {
            marcarError(campoDeError(e.getMessage()));
            mostrarError(e.getMessage());
        } catch (IllegalArgumentException e) {
            mostrarError("Dato no válido: " + e.getMessage());
        } catch (PersistenciaException e) {
            refrescarVista();
            mostrarError("Error de base de datos: " + e.getMessage());
        }
    }


    @FXML
    private void onTerminarMantencion() {
        limpiarErrores();
        Bicicleta seleccionada = tblBicicletas.getSelectionModel().getSelectedItem();
        try {
            service.terminarMantencion(seleccionada);
            refrescarVista();
            mostrarExito("Bicicleta " + seleccionada.getCodigo() + " terminó su mantención: ahora está Disponible.");
        } catch (ValidacionException e) {
            marcarError(campoDeError(e.getMessage()));
            mostrarError(e.getMessage());
        } catch (IllegalArgumentException e) {
            mostrarError("Dato no válido: " + e.getMessage());
        } catch (PersistenciaException e) {
            refrescarVista();
            mostrarError("Error de base de datos: " + e.getMessage());
        }
    }


    @FXML
    private void onEliminar() {
        limpiarErrores();
        Bicicleta seleccionada = tblBicicletas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            marcarError("tabla");
            mostrarError("Seleccione una bicicleta en la tabla.");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Confirmar eliminación");
        alerta.setHeaderText("¿Eliminar la bicicleta " + seleccionada.getCodigo() + "?");
        alerta.setContentText(seleccionada.toString());
        // showAndWait espera a que el usuario presione un botón del Alert.
        Optional<ButtonType> respuesta = alerta.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            mostrarInfo("Eliminación cancelada.");
            return;
        }

        try {
            service.eliminar(seleccionada);
            refrescarVista();
            mostrarExito("Bicicleta " + seleccionada.getCodigo() + " eliminada.");
        } catch (ValidacionException e) {
            marcarError(campoDeError(e.getMessage()));
            mostrarError(e.getMessage());
        } catch (IllegalArgumentException e) {
            mostrarError("Dato no válido: " + e.getMessage());
        } catch (PersistenciaException e) {
            refrescarVista();
            mostrarError("Error de base de datos: " + e.getMessage());
        }
    }

    // ================================================================ VISTA


    private void refrescarVista() {
        Cliente elegido = cmbCliente.getValue();

        bicicletas.setAll(service.getBicicletas());
        clientes.setAll(service.getClientes());

        cmbCliente.setValue(null);
        if (elegido != null) {
            for (Cliente cliente : clientes) {
                if (cliente.getId() == elegido.getId()) {
                    cmbCliente.setValue(cliente);
                }
            }
        }
        actualizarIndicadores();
    }


    private void actualizarIndicadores() {
        lblCantidad.setText("Bicicletas registradas: " + service.cantidadBicicletas());
        lblTotal.setText("Suma de valores calculados: " + formatearPesos(service.sumaValoresCalculados()));
    }


    private void habilitarCamposPorTipo(String tipo) {
        spnCambios.setDisable(!BicicletaService.URBANA.equals(tipo));
        cmbSuspension.setDisable(!BicicletaService.MONTANA.equals(tipo));
        txtAutonomia.setDisable(!BicicletaService.ELECTRICA.equals(tipo));
    }


    private void limpiarFormularioBicicleta() {
        cmbTipo.setValue(null);
        txtCodigo.clear();
        txtMarca.clear();
        txtModelo.clear();
        txtAnio.clear();
        spnCambios.getValueFactory().setValue(Urbana.CAMBIOS_MINIMO);
        cmbSuspension.setValue(null);
        txtAutonomia.clear();
    }

    // ================================================================ TEXTOS DE LA TABLA

    private String textoCliente(Bicicleta bicicleta) {
        if (bicicleta.getCliente() == null) {
            return "—";
        }
        return bicicleta.getCliente().getNombreCompleto();
    }


    private String textoDias(Bicicleta bicicleta) {
        if (bicicleta.getDiasArriendo() == 0) {
            return "—";
        }
        return String.valueOf(bicicleta.getDiasArriendo());
    }


    private String textoValor(Bicicleta bicicleta) {
        String texto = formatearPesos(service.valorCalculado(bicicleta));
        if (service.tieneDescuento(bicicleta)) {
            texto = texto + " (-10 %)";
        }
        return texto;
    }


    private String textoTotal(Bicicleta bicicleta) {
        if (!Bicicleta.ESTADO_ARRENDADA.equals(bicicleta.getEstado())) {
            return "—";
        }
        return formatearPesos(service.valorTotalArriendo(bicicleta));
    }


    private String formatearPesos(double valor) {
        return String.format(LOCALE_CL, "$%,.0f", valor);
    }

    // ================================================================ ERRORES Y MENSAJES
    private String campoDeError(String mensaje) {
        if (mensaje == null) return "";
        String[] campos = {"nombreCliente", "telefono", "tipo", "codigo", "marca",
                "modelo", "anio", "cambios", "suspension", "autonomia", "cliente", "dias", "tabla"};
        for (String campo : campos) {
            if (mensaje.startsWith(campo)) return campo;
        }
        return "";
    }


    private void marcarError(String campo) {
        Control control = switch (campo) {
            case "nombreCliente" -> txtNombreCliente;
            case "telefono" -> txtTelefono;
            case "tipo" -> cmbTipo;
            case "codigo" -> txtCodigo;
            case "marca" -> txtMarca;
            case "modelo" -> txtModelo;
            case "anio" -> txtAnio;
            case "cambios" -> spnCambios;
            case "suspension" -> cmbSuspension;
            case "autonomia" -> txtAutonomia;
            case "cliente" -> cmbCliente;
            case "dias" -> txtDias;
            case "tabla" -> tblBicicletas;
            default -> null;
        };
        if (control != null) {
            control.setStyle("-fx-border-color: #c0392b; -fx-border-width: 2;");
            control.requestFocus();
        }
    }


    private void limpiarErrores() {
        Control[] controles = new Control[]{txtNombreCliente, txtTelefono, cmbTipo, txtCodigo, txtMarca,
                txtModelo, txtAnio, spnCambios, cmbSuspension, txtAutonomia, cmbCliente, txtDias, tblBicicletas};
        for (Control control : controles) {
            control.setStyle("");
        }
    }


    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#1e8449");
    }


    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#1f618d");
    }


    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#c0392b");
    }

    private void mostrarMensaje(String mensaje, String color) {
        lblMensaje.setText(mensaje);
        lblMensaje.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;");
    }
}

