package cl.ironmuscle.ironmusclebase.repository;

import cl.ironmuscle.ironmusclebase.dao.*;
import cl.ironmuscle.ironmusclebase.exception.ValidacionNegocioException;
import cl.ironmuscle.ironmusclebase.model.PlanContratado;
import cl.ironmuscle.ironmusclebase.model.Socio;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

public class GimnasioRepository {
    private final SocioDAO socioDAO;
    private final PlanDAO planDAO;

    public GimnasioRepository() {
        this.socioDAO = new SocioDAOImpl();
        this.planDAO = new PlanDAOImpl();
    }

    public List<Socio> obtenerTodosLosSocios() throws SQLException {
        return socioDAO.listarTodos();
    }

    public void registrarSocioSiNoExiste(Socio socio) throws SQLException {
        if (socioDAO.buscarPorRut(socio.getRut()).isEmpty()) {
            socioDAO.guardar(socio);
        }
    }

    public List<PlanContratado> obtenerTodosLosPlanes() throws SQLException {
        return planDAO.listarTodos();
    }

    public List<PlanContratado> buscarPlanes(String filtro) throws SQLException {
        if (filtro == null || filtro.isBlank()) {
            return planDAO.listarTodos();
        }
        String f = filtro.trim().toLowerCase();
        return planDAO.listarTodos().stream()
                .filter(p -> p.getCodigo().toLowerCase().contains(f)
                        || p.getSocio().getRut().toLowerCase().contains(f)
                        || p.getSocio().getNombreCompleto().toLowerCase().contains(f))
                .collect(Collectors.toList());
    }

    public void registrarPlan(PlanContratado nuevoPlan) throws SQLException, ValidacionNegocioException {
        if (planDAO.buscarPorCodigo(nuevoPlan.getCodigo()).isPresent()) {
            throw new ValidacionNegocioException("Ya existe un plan registrado con el código " + nuevoPlan.getCodigo());
        }

        List<PlanContratado> existentes = planDAO.listarTodos();
        validarLimitesNegocio(nuevoPlan, existentes);

        registrarSocioSiNoExiste(nuevoPlan.getSocio());
        planDAO.guardar(nuevoPlan);
    }

    public void actualizarPlan(PlanContratado planEditado) throws SQLException, ValidacionNegocioException {
        if (planDAO.buscarPorCodigo(planEditado.getCodigo()).isEmpty()) {
            throw new ValidacionNegocioException("No se encontró el plan a editar: " + planEditado.getCodigo());
        }
        planDAO.actualizar(planEditado);
    }

    public void eliminarPlan(String codigo) throws SQLException {
        planDAO.eliminar(codigo);
    }

    private void validarLimitesNegocio(PlanContratado plan, List<PlanContratado> existentes) throws ValidacionNegocioException {
        long planesDelSocio = existentes.stream()
                .filter(p -> p.getSocio().getRut().equalsIgnoreCase(plan.getSocio().getRut()))
                .count();
        if (planesDelSocio >= 3) {
            throw new ValidacionNegocioException("El socio ya alcanzó el máximo de 3 planes contratados.");
        }

        long activosDelTipo = existentes.stream()
                .filter(p -> p.getTipoPlan().equals(plan.getTipoPlan()))
                .filter(p -> !"Finalizado".equalsIgnoreCase(p.getEstado()))
                .count();

        int limiteTipo = switch (plan.getTipoPlan()) {
            case "Sala Libre" -> 15;
            case "Clases Grupales" -> 10;
            case "Entrenamiento Personalizado" -> 5;
            default -> 999;
        };

        if (activosDelTipo >= limiteTipo) {
            throw new ValidacionNegocioException("Se alcanzó la capacidad máxima (" + limiteTipo + ") para planes de tipo " + plan.getTipoPlan());
        }
    }
}