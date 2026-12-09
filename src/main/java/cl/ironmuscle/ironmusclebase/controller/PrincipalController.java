package cl.ironmuscle.ironmusclebase.controller;

import cl.ironmuscle.ironmusclebase.model.PlanContratado;
import cl.ironmuscle.ironmusclebase.repository.GimnasioRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class PrincipalController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<PlanContratado> tablaPlanes;
    @FXML private TableColumn<PlanContratado, String> colCodigo;
    @FXML private TableColumn<PlanContratado, String> colTipo;
    @FXML private TableColumn<PlanContratado, String> colSocio;
    @FXML private TableColumn<PlanContratado, String> colDuracion;
    @FXML private TableColumn<PlanContratado, String> colEstado;
    @FXML private TableColumn<PlanContratado, String> colValorMensual;
    @FXML private TableColumn<PlanContratado, String> colTotalContrato;

    private final GimnasioRepository repository = new GimnasioRepository();
    private final ObservableList<PlanContratado> listaPlanes = FXCollections.observableArrayList();
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

    @FXML
    public void initialize() {
        configurarColumnas();
        tablaPlanes.setItems(listaPlanes);
        cargarDatos("");

        txtBuscar.textProperty().addListener((obs, antiguo, nuevo) -> cargarDatos(nuevo));
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoPlan()));
        colSocio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSocio().toString()));
        colDuracion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDuracionMeses() + " m"));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colValorMensual.setCellValueFactory(c -> new SimpleStringProperty(formatoMoneda.format(c.getValue().calcularValorMensual())));
        colTotalContrato.setCellValueFactory(c -> new SimpleStringProperty(formatoMoneda.format(c.getValue().calcularTotalContrato())));
    }

    private void cargarDatos(String filtro) {
        try {
            listaPlanes.setAll(repository.buscarPlanes(filtro));
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", "No se pudieron cargar los planes:\n" + e.getMessage());
        }
    }

    @FXML
    private void abrirFormularioNuevo() {
        abrirModalFormulario(null);
    }

    @FXML
    private void abrirFormularioEditar() {
        PlanContratado seleccionado = tablaPlanes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un plan de la tabla para editar.");
            return;
        }
        abrirModalFormulario(seleccionado);
    }

    private void abrirModalFormulario(PlanContratado planAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/ironmuscle/ironmusclebase/view/FormularioPlan.fxml"));
            Parent root = loader.load();

            FormularioPlanController controller = loader.getController();
            controller.inicializarDatos(repository, planAEditar);

            Stage stage = new Stage();
            stage.setTitle(planAEditar == null ? "Nuevo Plan - Iron Muscle" : "Editar Plan - " + planAEditar.getCodigo());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.showAndWait();

            cargarDatos(txtBuscar.getText());
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Vista", "No se pudo abrir el formulario:\n" + e.getMessage());
        }
    }

    @FXML
    private void eliminarPlanSeleccionado() {
        PlanContratado seleccionado = tablaPlanes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un plan de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("¿Eliminar el plan " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText("Socio: " + seleccionado.getSocio().getNombreCompleto() + "\nEsta acción no se puede deshacer.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                repository.eliminarPlan(seleccionado.getCodigo());
                cargarDatos(txtBuscar.getText());
                mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminado", "El plan fue eliminado correctamente.");
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}