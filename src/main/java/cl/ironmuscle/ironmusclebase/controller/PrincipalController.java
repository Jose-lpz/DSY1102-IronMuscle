package cl.ironmuscle.ironmusclebase.controller;

import cl.ironmuscle.ironmusclebase.dao.PlanDAO;
import cl.ironmuscle.ironmusclebase.dao.PlanDAOImpl;
import cl.ironmuscle.ironmusclebase.dao.SocioDAO;
import cl.ironmuscle.ironmusclebase.dao.SocioDAOImpl;
import cl.ironmuscle.ironmusclebase.exception.PersistenciaException;
import cl.ironmuscle.ironmusclebase.model.PlanContratado;
import cl.ironmuscle.ironmusclebase.model.Socio;
import java.io.IOException;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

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

    private PlanDAO planDAO = new PlanDAOImpl();
    private SocioDAO socioDAO = new SocioDAOImpl();

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodigoContrato()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipo()));
        colSocio.setCellValueFactory(cell -> new SimpleStringProperty(obtenerTextoSocio(cell.getValue().getRutSocio())));
        colDuracion.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDuracionMeses() + " meses"));
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEstado()));
        colValorMensual.setCellValueFactory(cell -> new SimpleStringProperty("$" + (int) cell.getValue().calcularValorMensual()));
        colTotalContrato.setCellValueFactory(cell -> new SimpleStringProperty("$" + (int) cell.getValue().calcularTotalContrato()));

        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> cargarTabla());

        cargarTabla();
    }

    @FXML
    public void cargarTabla() {
        try {
            List<PlanContratado> todos = planDAO.listarTodos();
            tablaPlanes.getItems().clear();

            String textoBusqueda = "";
            if (txtBuscar.getText() != null) {
                textoBusqueda = txtBuscar.getText().trim().toLowerCase();
            }

            int i = 0;
            while (i < todos.size()) {
                PlanContratado p = todos.get(i);
                String textoSocio = obtenerTextoSocio(p.getRutSocio()).toLowerCase();

                boolean coincide = textoBusqueda.isEmpty()
                        || p.getCodigoContrato().toLowerCase().contains(textoBusqueda)
                        || textoSocio.contains(textoBusqueda);

                if (coincide) {
                    tablaPlanes.getItems().add(p);
                }
                i += 1;
            }
        } catch (PersistenciaException e) {
            mostrarAlerta("Error", e.getMessage());
        }
    }

    @FXML
    public void abrirFormularioNuevo() {
        abrirFormulario(null);
    }

    @FXML
    public void abrirFormularioEditar() {
        PlanContratado seleccionado = tablaPlanes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Atención", "Seleccione un plan de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    public void eliminarPlanSeleccionado() {
        PlanContratado seleccionado = tablaPlanes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Atención", "Seleccione un plan de la tabla para eliminar.");
            return;
        }

        try {
            planDAO.eliminar(seleccionado.getId());
            cargarTabla();
        } catch (PersistenciaException e) {
            mostrarAlerta("Error", e.getMessage());
        }
    }

    private void abrirFormulario(PlanContratado plan) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/ironmuscle/ironmusclebase/view/FormularioPlan.fxml"));
            Scene scene = new Scene(loader.load());

            FormularioPlanController controller = loader.getController();
            if (plan != null) {
                Socio socio = buscarSocioPorRut(plan.getRutSocio());
                controller.cargarPlanParaEditar(plan, socio);
            }

            Stage stage = new Stage();
            stage.setTitle("Gestión de Plan - Iron Muscle");
            stage.setScene(scene);
            stage.showAndWait();

            cargarTabla();
        } catch (IOException | PersistenciaException e) {
            mostrarAlerta("Error", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private String obtenerTextoSocio(String rut) {
        try {
            Socio s = buscarSocioPorRut(rut);
            if (s != null) {
                return s.getRut() + " - " + s.getNombreCompleto();
            }
        } catch (PersistenciaException e) {
            return rut;
        }
        return rut;
    }

    private Socio buscarSocioPorRut(String rut) throws PersistenciaException {
        List<Socio> socios = socioDAO.listarTodos();
        int i = 0;
        while (i < socios.size()) {
            if (socios.get(i).getRut().equals(rut)) {
                return socios.get(i);
            }
            i += 1;
        }
        return null;
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}