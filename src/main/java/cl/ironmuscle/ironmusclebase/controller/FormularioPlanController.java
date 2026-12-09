package cl.ironmuscle.ironmusclebase.controller;

import cl.ironmuscle.ironmusclebase.exception.ValidacionNegocioException;
import cl.ironmuscle.ironmusclebase.model.*;
import cl.ironmuscle.ironmusclebase.repository.GimnasioRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.sql.SQLException;

public class FormularioPlanController {

    @FXML private Label lblTituloForm;
    @FXML private CheckBox chkNuevoSocio;
    @FXML private ComboBox<Socio> cmbSociosExistentes;
    @FXML private TextField txtRutSocio;
    @FXML private TextField txtNombreSocio;
    @FXML private TextField txtTelefonoSocio;

    @FXML private TextField txtCodigo;
    @FXML private TextField txtDuracion;
    @FXML private ComboBox<String> cmbTipoPlan;
    @FXML private ComboBox<String> cmbEstado;

    @FXML private HBox boxSalaLibre;
    @FXML private ComboBox<String> cmbHorario;
    @FXML private CheckBox chkNutricional;

    @FXML private HBox boxClasesGrupales;
    @FXML private ComboBox<String> cmbDisciplina;
    @FXML private TextField txtClasesSemana;

    @FXML private HBox boxPersonalizado;
    @FXML private TextField txtSesionesMes;
    @FXML private ComboBox<String> cmbObjetivo;

    private GimnasioRepository repository;
    private PlanContratado planEnEdicion;

    @FXML
    public void initialize() {
        cmbTipoPlan.setItems(FXCollections.observableArrayList("Sala Libre", "Clases Grupales", "Entrenamiento Personalizado"));
        cmbEstado.setItems(FXCollections.observableArrayList("Pendiente de pago", "Activo", "Suspendido", "Finalizado"));
        cmbHorario.setItems(FXCollections.observableArrayList("Diurno", "Full"));
        cmbDisciplina.setItems(FXCollections.observableArrayList("Spinning", "CrossFit", "Yoga", "Boxeo"));
        cmbObjetivo.setItems(FXCollections.observableArrayList("Hipertrofia", "Pérdida de peso", "Rehabilitación"));

        cmbTipoPlan.getSelectionModel().selectFirst();
        cmbEstado.getSelectionModel().selectFirst();
        cmbHorario.getSelectionModel().selectFirst();
        cmbDisciplina.getSelectionModel().selectFirst();
        cmbObjetivo.getSelectionModel().selectFirst();

        actualizarCamposPorTipo();
    }

    public void inicializarDatos(GimnasioRepository repository, PlanContratado planAEditar) {
        this.repository = repository;
        this.planEnEdicion = planAEditar;

        try {
            cmbSociosExistentes.setItems(FXCollections.observableArrayList(repository.obtenerTodosLosSocios()));
        } catch (SQLException e) {
            mostrarError("No se pudieron cargar los socios: " + e.getMessage());
        }

        if (planAEditar != null) {
            lblTituloForm.setText("Editar Plan Contratado: " + planAEditar.getCodigo());
            txtCodigo.setText(planAEditar.getCodigo());
            txtCodigo.setDisable(true);

            txtDuracion.setText(String.valueOf(planAEditar.getDuracionMeses()));
            cmbEstado.setValue(planAEditar.getEstado());
            cmbTipoPlan.setValue(planAEditar.getTipoPlan());
            cmbTipoPlan.setDisable(true);

            chkNuevoSocio.setSelected(false);
            chkNuevoSocio.setDisable(true);
            cmbSociosExistentes.setDisable(true);
            for (Socio s : cmbSociosExistentes.getItems()) {
                if (s.getRut().equals(planAEditar.getSocio().getRut())) {
                    cmbSociosExistentes.setValue(s);
                    break;
                }
            }
            toggleNuevoSocio();

            if (planAEditar instanceof PlanSalaLibre sl) {
                cmbHorario.setValue(sl.getHorarioAcceso());
                chkNutricional.setSelected(sl.isEvaluacionNutricional());
            } else if (planAEditar instanceof PlanClasesGrupales cg) {
                cmbDisciplina.setValue(cg.getDisciplina());
                txtClasesSemana.setText(String.valueOf(cg.getClasesSemana()));
            } else if (planAEditar instanceof PlanEntrenamientoPersonalizado ep) {
                txtSesionesMes.setText(String.valueOf(ep.getSesionesMes()));
                cmbObjetivo.setValue(ep.getObjetivo());
            }
            actualizarCamposPorTipo();
        } else {
            cmbEstado.setValue("Pendiente de pago");
            cmbEstado.setDisable(true);
            chkNuevoSocio.setSelected(cmbSociosExistentes.getItems().isEmpty());
            toggleNuevoSocio();
        }
    }

    @FXML
    private void toggleNuevoSocio() {
        boolean esNuevo = chkNuevoSocio.isSelected();
        cmbSociosExistentes.setDisable(esNuevo || planEnEdicion != null);
        txtRutSocio.setDisable(!esNuevo);
        txtNombreSocio.setDisable(!esNuevo);
        txtTelefonoSocio.setDisable(!esNuevo);
    }

    @FXML
    private void actualizarCamposPorTipo() {
        String tipo = cmbTipoPlan.getValue();
        boxSalaLibre.setDisable(!"Sala Libre".equals(tipo));
        boxClasesGrupales.setDisable(!"Clases Grupales".equals(tipo));
        boxPersonalizado.setDisable(!"Entrenamiento Personalizado".equals(tipo));
    }

    @FXML
    private void guardarPlan() {
        try {
            Socio socio;
            if (chkNuevoSocio.isSelected()) {
                socio = new Socio(txtRutSocio.getText(), txtNombreSocio.getText(), txtTelefonoSocio.getText());
            } else {
                socio = cmbSociosExistentes.getValue();
                if (socio == null) {
                    throw new ValidacionNegocioException("Debe seleccionar un socio existente o marcar 'Registrar socio nuevo'.");
                }
            }

            String codigo = txtCodigo.getText();
            int duracion = parsearEntero(txtDuracion.getText(), "La duración en meses debe ser un número entero.");
            String estado = cmbEstado.getValue();
            String tipo = cmbTipoPlan.getValue();

            PlanContratado plan;
            switch (tipo) {
                case "Sala Libre" -> plan = new PlanSalaLibre(
                        codigo, duracion, estado, socio,
                        cmbHorario.getValue(), chkNutricional.isSelected()
                );
                case "Clases Grupales" -> {
                    int clases = parsearEntero(txtClasesSemana.getText(), "Las clases por semana deben ser un número entero.");
                    plan = new PlanClasesGrupales(
                            codigo, duracion, estado, socio,
                            cmbDisciplina.getValue(), clases
                    );
                }
                case "Entrenamiento Personalizado" -> {
                    int sesiones = parsearEntero(txtSesionesMes.getText(), "Las sesiones mensuales deben ser un número entero.");
                    plan = new PlanEntrenamientoPersonalizado(
                            codigo, duracion, estado, socio,
                            sesiones, cmbObjetivo.getValue()
                    );
                }
                default -> throw new ValidacionNegocioException("Seleccione un tipo de plan válido.");
            }

            if (planEnEdicion == null) {
                repository.registrarPlan(plan);
            } else {
                repository.actualizarPlan(plan);
            }

            cerrarVentana();

        } catch (ValidacionNegocioException e) {
            mostrarError(e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error de base de datos:\n" + e.getMessage());
        }
    }

    private int parsearEntero(String texto, String mensajeError) throws ValidacionNegocioException {
        try {
            if (texto == null || texto.isBlank()) {
                throw new ValidacionNegocioException(mensajeError);
            }
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionNegocioException(mensajeError);
        }
    }

    @FXML
    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error de Validación");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}