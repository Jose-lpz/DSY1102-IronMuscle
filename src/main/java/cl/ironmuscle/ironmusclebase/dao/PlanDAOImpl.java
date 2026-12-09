package cl.ironmuscle.ironmusclebase.dao;

import cl.ironmuscle.ironmusclebase.conexion.ConexionBD;
import cl.ironmuscle.ironmusclebase.exception.ValidacionNegocioException;
import cl.ironmuscle.ironmusclebase.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PlanDAOImpl implements PlanDAO {

    @Override
    public void guardar(PlanContratado plan) throws SQLException {
        String sql = "INSERT INTO plan_contratado (id_tipo, rut_socio, codigo_contrato, duracion_meses, estado, "
                + "horario_acceso, evaluacion_nutri, disciplina, clases_semana, sesiones_mes, objetivo, valor_mensual) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, obtenerIdTipo(plan));
            ps.setString(2, plan.getSocio().getRut());
            ps.setString(3, plan.getCodigo());
            ps.setInt(4, plan.getDuracionMeses());
            ps.setString(5, plan.getEstado());
            asignarParametrosEspecificos(ps, plan, 6);
            ps.setDouble(12, plan.calcularValorMensual());
            ps.executeUpdate();
        }
    }

    @Override
    public void actualizar(PlanContratado plan) throws SQLException {
        String sql = "UPDATE plan_contratado SET id_tipo = ?, rut_socio = ?, duracion_meses = ?, estado = ?, "
                + "horario_acceso = ?, evaluacion_nutri = ?, disciplina = ?, clases_semana = ?, "
                + "sesiones_mes = ?, objetivo = ?, valor_mensual = ? WHERE codigo_contrato = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, obtenerIdTipo(plan));
            ps.setString(2, plan.getSocio().getRut());
            ps.setInt(3, plan.getDuracionMeses());
            ps.setString(4, plan.getEstado());
            asignarParametrosEspecificos(ps, plan, 5);
            ps.setDouble(11, plan.calcularValorMensual());
            ps.setString(12, plan.getCodigo());
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM plan_contratado WHERE codigo_contrato = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        }
    }

    @Override
    public Optional<PlanContratado> buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT p.*, s.nombre_completo, s.telefono, t.descripcion AS tipo_nombre "
                + "FROM plan_contratado p "
                + "INNER JOIN socio s ON p.rut_socio = s.rut "
                + "INNER JOIN tipo_plan t ON p.id_tipo = t.id_tipo "
                + "WHERE p.codigo_contrato = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearPlan(rs));
                }
            }
        } catch (ValidacionNegocioException e) {
            throw new SQLException("Error al reconstruir plan: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<PlanContratado> listarTodos() throws SQLException {
        List<PlanContratado> lista = new ArrayList<>();
        String sql = "SELECT p.*, s.nombre_completo, s.telefono, t.descripcion AS tipo_nombre "
                + "FROM plan_contratado p "
                + "INNER JOIN socio s ON p.rut_socio = s.rut "
                + "INNER JOIN tipo_plan t ON p.id_tipo = t.id_tipo "
                + "ORDER BY p.codigo_contrato";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearPlan(rs));
            }
        } catch (ValidacionNegocioException e) {
            throw new SQLException("Error al listar planes: " + e.getMessage(), e);
        }
        return lista;
    }

    private int obtenerIdTipo(PlanContratado plan) {
        if (plan instanceof PlanSalaLibre) return 1;
        if (plan instanceof PlanClasesGrupales) return 2;
        if (plan instanceof PlanEntrenamientoPersonalizado) return 3;
        throw new IllegalArgumentException("Tipo de plan no soportado");
    }

    private void asignarParametrosEspecificos(PreparedStatement ps, PlanContratado plan, int inicio) throws SQLException {
        ps.setNull(inicio, Types.VARCHAR);     // horario_acceso
        ps.setNull(inicio + 1, Types.BOOLEAN); // evaluacion_nutri
        ps.setNull(inicio + 2, Types.VARCHAR); // disciplina
        ps.setNull(inicio + 3, Types.INTEGER); // clases_semana
        ps.setNull(inicio + 4, Types.INTEGER); // sesiones_mes
        ps.setNull(inicio + 5, Types.VARCHAR); // objetivo

        if (plan instanceof PlanSalaLibre sl) {
            ps.setString(inicio, sl.getHorarioAcceso());
            ps.setBoolean(inicio + 1, sl.isEvaluacionNutricional());
        } else if (plan instanceof PlanClasesGrupales cg) {
            ps.setString(inicio + 2, cg.getDisciplina());
            ps.setInt(inicio + 3, cg.getClasesSemana());
        } else if (plan instanceof PlanEntrenamientoPersonalizado ep) {
            ps.setInt(inicio + 4, ep.getSesionesMes());
            ps.setString(inicio + 5, ep.getObjetivo());
        }
    }

    private PlanContratado mapearPlan(ResultSet rs) throws SQLException, ValidacionNegocioException {
        Socio socio = new Socio(
                rs.getString("rut_socio"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );
        String codigo = rs.getString("codigo_contrato");
        int duracion = rs.getInt("duracion_meses");
        String estado = rs.getString("estado");
        int idTipo = rs.getInt("id_tipo");

        return switch (idTipo) {
            case 1 -> new PlanSalaLibre(
                    codigo, duracion, estado, socio,
                    rs.getString("horario_acceso"),
                    rs.getBoolean("evaluacion_nutri")
            );
            case 2 -> new PlanClasesGrupales(
                    codigo, duracion, estado, socio,
                    rs.getString("disciplina"),
                    rs.getInt("clases_semana")
            );
            case 3 -> new PlanEntrenamientoPersonalizado(
                    codigo, duracion, estado, socio,
                    rs.getInt("sesiones_mes"),
                    rs.getString("objetivo")
            );
            default -> throw new ValidacionNegocioException("ID de tipo de plan desconocido: " + idTipo);
        };
    }
}