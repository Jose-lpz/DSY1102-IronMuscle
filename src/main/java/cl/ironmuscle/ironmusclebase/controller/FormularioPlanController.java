package cl.ironmuscle.ironmusclebase.controller;

import cl.ironmuscle.ironmusclebase.dao.PlanDAO;
import cl.ironmuscle.ironmusclebase.dao.PlanDAOImpl;
import cl.ironmuscle.ironmusclebase.dao.SocioDAO;
import cl.ironmuscle.ironmusclebase.dao.SocioDAOImpl;
import cl.ironmuscle.ironmusclebase.exception.PersistenciaException;
import cl.ironmuscle.ironmusclebase.model.PlanClasesGrupales;
import cl.ironmuscle.ironmusclebase.model.PlanContratado;
import cl.ironmuscle.ironmusclebase.model.PlanEntrenamientoPersonalizado;
import cl.ironmuscle.ironmusclebase.model.PlanSalaLibre;
import cl.ironmuscle.ironmusclebase.model.Socio;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

public class FormularioPlanController {

    public static final int MAX_PLANES_POR_SOCIO = 3;
    public static final int MAX_SALA_LIBRE = 15;
    public static final int MAX_CLASES_GRUPALES = 10;
    public static final int MAX_PERSONALIZADO = 5;

    @FXML private Label lblTituloForm;

    @FXML private CheckBox chkNuevoSocio;
    @FXML private ComboBox<String> cmbSociosExistentes;
    @FXML private TextField txtRutSocio;
    @FXML private TextField txtTelefonoSocio;
    @FXML private TextField txtNombreSocio;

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

    private PlanDAO planDAO = new PlanDAOImpl();
    private SocioDAO socioDAO = new SocioDAOImpl();
    private PlanContratado planEnEdicion = null;

    @FXML
    public void initialize() {
        cmbTipoPlan.getItems().addAll(
                PlanSalaLibre.TIPO,
                PlanClasesGrupales.TIPO,
                PlanEntrenamientoPersonalizado.TIPO
        );

        cmbEstado.getItems().addAll(
                PlanContratado.ESTADO_PENDIENTE,
                PlanContratado.ESTADO_ACTIVO,
                PlanContratado.ESTADO_SUSPENDIDO,
                PlanContratado.ESTADO_FINALIZADO
        );

        cmbHorario.getItems().addAll("Diurno", "Full");
        cmbDisciplina.getItems().addAll("Spinning", "CrossFit", "Yoga", "Boxeo");
        cmbObjetivo.getItems().addAll("Hipertrofia", "Pérdida de peso", "Rehabilitación");

        cmbTipoPlan.setValue(PlanSalaLibre.TIPO);
        cmbEstado.setValue(PlanContratado.ESTADO_PENDIENTE);

        cargarSociosExistentes();
        chkNuevoSocio.setSelected(true);
        toggleNuevoSocio();
        actualizarCamposPorTipo();
    }

    private void cargarSociosExistentes() {
        try {
            List<Socio> socios = socioDAO.listarTodos();
            cmbSociosExistentes.getItems().clear();
            int i = 0;
            while (i < socios.size()) {
                Socio s = socios.get(i);
                cmbSociosExistentes.getItems().add(s.getRut() + " - " + s.getNombreCompleto());
                i += 1;
            }
            cmbSociosExistentes.setOnAction(e -> seleccionarSocioExistente());
        } catch (PersistenciaException e) {
            mostrarAlerta("Error", e.getMessage());
        }
    }

    private void seleccionarSocioExistente() {
        String seleccion = cmbSociosExistentes.getValue();
        if (seleccion == null || seleccion.isEmpty()) {
            return;
        }
        String rutSeleccionado = seleccion.split(" - ")[0];
        try {
            List<Socio> socios = socioDAO.listarTodos();
            int i = 0;
            while (i < socios.size()) {
                if (socios.get(i).getRut().equals(rutSeleccionado)) {
                    Socio s = socios.get(i);
                    txtRutSocio.setText(s.getRut());
                    txtNombreSocio.setText(s.getNombreCompleto());
                    txtTelefonoSocio.setText(s.getTelefono());
                }
                i += 1;
            }
        } catch (PersistenciaException e) {
            mostrarAlerta("Error", e.getMessage());
        }
    }

    @FXML
    public void toggleNuevoSocio() {
        boolean esNuevo = chkNuevoSocio.isSelected();
        cmbSociosExistentes.setDisable(esNuevo);

        if (planEnEdicion == null) {
            txtRutSocio.setDisable(!esNuevo);
            if (esNuevo) {
                cmbSociosExistentes.setValue(null);
                txtRutSocio.clear();
                txtNombreSocio.clear();
                txtTelefonoSocio.clear();
            }
        }
    }

    @FXML
    public void actualizarCamposPorTipo() {
        String tipo = cmbTipoPlan.getValue();

        boolean esSala = PlanSalaLibre.TIPO.equals(tipo);
        boolean esGrupal = PlanClasesGrupales.TIPO.equals(tipo);
        boolean esPers = PlanEntrenamientoPersonalizado.TIPO.equals(tipo);

        boxSalaLibre.setVisible(esSala);
        boxSalaLibre.setManaged(esSala);

        boxClasesGrupales.setVisible(esGrupal);
        boxClasesGrupales.setManaged(esGrupal);

        boxPersonalizado.setVisible(esPers);
        boxPersonalizado.setManaged(esPers);
    }

    public void cargarPlanParaEditar(PlanContratado plan, Socio socio) {
        this.planEnEdicion = plan;
        lblTituloForm.setText("Editar Plan Contratado");

        chkNuevoSocio.setSelected(false);
        chkNuevoSocio.setDisable(true);
        cmbSociosExistentes.setDisable(true);

        if (socio != null) {
            txtRutSocio.setText(socio.getRut());
            txtNombreSocio.setText(socio.getNombreCompleto());
            txtTelefonoSocio.setText(socio.getTelefono());
            txtRutSocio.setDisable(true);
        }

        txtCodigo.setText(plan.getCodigoContrato());
        txtDuracion.setText(String.valueOf(plan.getDuracionMeses()));
        cmbEstado.setValue(plan.getEstado());

        if (plan instanceof PlanSalaLibre) {
            PlanSalaLibre p = (PlanSalaLibre) plan;
            cmbTipoPlan.setValue(PlanSalaLibre.TIPO);
            cmbHorario.setValue(p.getHorarioAcceso());
            chkNutricional.setSelected(p.isEvaluacionNutricional());
        } else if (plan instanceof PlanClasesGrupales) {
            PlanClasesGrupales p = (PlanClasesGrupales) plan;
            cmbTipoPlan.setValue(PlanClasesGrupales.TIPO);
            cmbDisciplina.setValue(p.getDisciplina());
            txtClasesSemana.setText(String.valueOf(p.getClasesSemana()));
        } else if (plan instanceof PlanEntrenamientoPersonalizado) {
            PlanEntrenamientoPersonalizado p = (PlanEntrenamientoPersonalizado) plan;
            cmbTipoPlan.setValue(PlanEntrenamientoPersonalizado.TIPO);
            txtSesionesMes.setText(String.valueOf(p.getSesionesMes()));
            cmbObjetivo.setValue(p.getObjetivo());
        }

        actualizarCamposPorTipo();
    }

    @FXML
    public void guardarPlan() {
        try {
            String rut = txtRutSocio.getText();
            String nombre = txtNombreSocio.getText();
            String telefono = txtTelefonoSocio.getText();

            Socio socio = new Socio(rut, nombre, telefono);

            String tipo = cmbTipoPlan.getValue();
            String codigo = txtCodigo.getText();
            String estado = cmbEstado.getValue();

            int duracion = parsearEntero(txtDuracion.getText(), "duración en meses");
            int idActual = 0;
            if (planEnEdicion != null) {
                idActual = planEnEdicion.getId();
            }

            PlanContratado plan = null;

            if (PlanSalaLibre.TIPO.equals(tipo)) {
                String horario = cmbHorario.getValue();
                boolean evalNutri = chkNutricional.isSelected();
                plan = new PlanSalaLibre(idActual, socio.getRut(), codigo, duracion, estado, horario, evalNutri);
            } else if (PlanClasesGrupales.TIPO.equals(tipo)) {
                String disciplina = cmbDisciplina.getValue();
                int clases = parsearEntero(txtClasesSemana.getText(), "clases por semana");
                plan = new PlanClasesGrupales(idActual, socio.getRut(), codigo, duracion, estado, disciplina, clases);
            } else if (PlanEntrenamientoPersonalizado.TIPO.equals(tipo)) {
                int sesiones = parsearEntero(txtSesionesMes.getText(), "sesiones al mes");
                String objetivo = cmbObjetivo.getValue();
                plan = new PlanEntrenamientoPersonalizado(idActual, socio.getRut(), codigo, duracion, estado, sesiones, objetivo);
            } else {
                throw new PersistenciaException("Debe seleccionar un tipo de plan.");
            }

            validarReglasNegocio(plan);
            guardarOActualizarSocio(socio);

            if (planEnEdicion == null) {
                planDAO.insertar(plan);
            } else {
                planDAO.actualizar(plan);
            }

            mostrarAlerta("Éxito", "Plan guardado correctamente.\nValor Mensual: $"
                    + (int) plan.calcularValorMensual()
                    + "\nTotal Contrato: $" + (int) plan.calcularTotalContrato());
            cerrarVentana();

        } catch (PersistenciaException e) {
            mostrarAlerta("Error de Validación", e.getMessage());
        }
    }

    private void guardarOActualizarSocio(Socio socio) throws PersistenciaException {
        List<Socio> socios = socioDAO.listarTodos();
        boolean existe = false;
        int i = 0;
        while (i < socios.size()) {
            if (socios.get(i).getRut().equals(socio.getRut())) {
                existe = true;
            }
            i += 1;
        }

        if (existe) {
            socioDAO.actualizar(socio);
        } else {
            socioDAO.insertar(socio);
        }
    }

    private void validarReglasNegocio(PlanContratado nuevoPlan) throws PersistenciaException {
        List<PlanContratado> existentes = planDAO.listarTodos();
        int planesDelSocio = 0;
        int activosSala = 0;
        int activosGrupal = 0;
        int activosPersonalizado = 0;

        int i = 0;
        while (i < existentes.size()) {
            PlanContratado actual = existentes.get(i);

            if (actual.getId() != nuevoPlan.getId()) {
                if (actual.getCodigoContrato().equals(nuevoPlan.getCodigoContrato())) {
                    throw new PersistenciaException("El código " + nuevoPlan.getCodigoContrato() + " ya está registrado.");
                }

                if (actual.getRutSocio().equals(nuevoPlan.getRutSocio())) {
                    planesDelSocio += 1;
                }

                if (!PlanContratado.ESTADO_FINALIZADO.equals(actual.getEstado())) {
                    if (actual instanceof PlanSalaLibre) {
                        activosSala += 1;
                    } else if (actual instanceof PlanClasesGrupales) {
                        activosGrupal += 1;
                    } else if (actual instanceof PlanEntrenamientoPersonalizado) {
                        activosPersonalizado += 1;
                    }
                }
            }
            i += 1;
        }

        if (planesDelSocio >= MAX_PLANES_POR_SOCIO) {
            throw new PersistenciaException("El socio ya alcanzó el máximo de 3 planes contratados (R2).");
        }

        if (!PlanContratado.ESTADO_FINALIZADO.equals(nuevoPlan.getEstado())) {
            if (nuevoPlan instanceof PlanSalaLibre && activosSala >= MAX_SALA_LIBRE) {
                throw new PersistenciaException("Capacidad máxima alcanzada para Sala Libre: 15 planes vigentes (R3).");
            } else if (nuevoPlan instanceof PlanClasesGrupales && activosGrupal >= MAX_CLASES_GRUPALES) {
                throw new PersistenciaException("Capacidad máxima alcanzada para Clases Grupales: 10 planes vigentes (R3).");
            } else if (nuevoPlan instanceof PlanEntrenamientoPersonalizado && activosPersonalizado >= MAX_PERSONALIZADO) {
                throw new PersistenciaException("Capacidad máxima alcanzada para Entrenamiento Personalizado: 5 planes vigentes (R3).");
            }
        }
    }

    private int parsearEntero(String texto, String campo) throws PersistenciaException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new PersistenciaException("El campo " + campo + " es obligatorio.");
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new PersistenciaException("El campo " + campo + " debe ser un número entero.");
        }
    }

    @FXML
    public void cerrarVentana() {
        lblTituloForm.getScene().getWindow().hide();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}