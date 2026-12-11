package cl.ironmuscle.ironmusclebase.dao;

import cl.ironmuscle.ironmusclebase.conexion.ConexionBD;
import cl.ironmuscle.ironmusclebase.exception.PersistenciaException;
import cl.ironmuscle.ironmusclebase.model.PlanClasesGrupales;
import cl.ironmuscle.ironmusclebase.model.PlanContratado;
import cl.ironmuscle.ironmusclebase.model.PlanEntrenamientoPersonalizado;
import cl.ironmuscle.ironmusclebase.model.PlanSalaLibre;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PlanDAOImpl implements PlanDAO {

    @Override
    public List<PlanContratado> listarTodos() throws PersistenciaException {
        String sql = """
                SELECT id, id_tipo, rut_socio, codigo_contrato, duracion_meses, estado,
                       horario_acceso, evaluacion_nutri, disciplina, clases_semana,
                       sesiones_mes, objetivo
                FROM plan_contratado
                ORDER BY id
                """;

        List<PlanContratado> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                int idTipo = rs.getInt("id_tipo");
                String rutSocio = rs.getString("rut_socio");
                String codigo = rs.getString("codigo_contrato");
                int duracion = rs.getInt("duracion_meses");
                String estado = rs.getString("estado");

                PlanContratado plan = null;

                if (idTipo == 1) {
                    String horario = rs.getString("horario_acceso");
                    boolean evalNutri = rs.getBoolean("evaluacion_nutri");
                    plan = new PlanSalaLibre(id, rutSocio, codigo, duracion, estado, horario, evalNutri);
                } else if (idTipo == 2) {
                    String disciplina = rs.getString("disciplina");
                    int clasesSemana = rs.getInt("clases_semana");
                    plan = new PlanClasesGrupales(id, rutSocio, codigo, duracion, estado, disciplina, clasesSemana);
                } else if (idTipo == 3) {
                    int sesionesMes = rs.getInt("sesiones_mes");
                    String objetivo = rs.getString("objetivo");
                    plan = new PlanEntrenamientoPersonalizado(id, rutSocio, codigo, duracion, estado, sesionesMes, objetivo);
                }

                if (plan != null) {
                    plan.setId(id);
                    lista.add(plan);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar planes contratados");
        }

        return lista;
    }

    @Override
    public void insertar(PlanContratado plan) throws PersistenciaException {
        String sql = """
                INSERT INTO plan_contratado (id_tipo, rut_socio, codigo_contrato, duracion_meses, estado,
                                             horario_acceso, evaluacion_nutri, disciplina, clases_semana,
                                             sesiones_mes, objetivo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            setParametrosPlan(ps, plan);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    plan.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar plan contratado");
        }
    }

    @Override
    public void actualizar(PlanContratado plan) throws PersistenciaException {
        String sql = """
                UPDATE plan_contratado
                SET id_tipo = ?, rut_socio = ?, codigo_contrato = ?, duracion_meses = ?, estado = ?,
                    horario_acceso = ?, evaluacion_nutri = ?, disciplina = ?, clases_semana = ?,
                    sesiones_mes = ?, objetivo = ?
                WHERE id = ?
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            setParametrosPlan(ps, plan);
            ps.setInt(12, plan.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar plan contratado");
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM plan_contratado WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar plan contratado");
        }
    }

    private void setParametrosPlan(PreparedStatement ps, PlanContratado plan) throws SQLException {
        if (plan instanceof PlanSalaLibre) {
            PlanSalaLibre p = (PlanSalaLibre) plan;
            ps.setInt(1, 1);
            ps.setString(2, p.getRutSocio());
            ps.setString(3, p.getCodigoContrato());
            ps.setInt(4, p.getDuracionMeses());
            ps.setString(5, p.getEstado());
            ps.setString(6, p.getHorarioAcceso());
            ps.setBoolean(7, p.isEvaluacionNutricional());
            ps.setNull(8, Types.VARCHAR);
            ps.setNull(9, Types.INTEGER);
            ps.setNull(10, Types.INTEGER);
            ps.setNull(11, Types.VARCHAR);
        } else if (plan instanceof PlanClasesGrupales) {
            PlanClasesGrupales p = (PlanClasesGrupales) plan;
            ps.setInt(1, 2);
            ps.setString(2, p.getRutSocio());
            ps.setString(3, p.getCodigoContrato());
            ps.setInt(4, p.getDuracionMeses());
            ps.setString(5, p.getEstado());
            ps.setNull(6, Types.VARCHAR);
            ps.setNull(7, Types.BOOLEAN);
            ps.setString(8, p.getDisciplina());
            ps.setInt(9, p.getClasesSemana());
            ps.setNull(10, Types.INTEGER);
            ps.setNull(11, Types.VARCHAR);
        } else if (plan instanceof PlanEntrenamientoPersonalizado) {
            PlanEntrenamientoPersonalizado p = (PlanEntrenamientoPersonalizado) plan;
            ps.setInt(1, 3);
            ps.setString(2, p.getRutSocio());
            ps.setString(3, p.getCodigoContrato());
            ps.setInt(4, p.getDuracionMeses());
            ps.setString(5, p.getEstado());
            ps.setNull(6, Types.VARCHAR);
            ps.setNull(7, Types.BOOLEAN);
            ps.setNull(8, Types.VARCHAR);
            ps.setNull(9, Types.INTEGER);
            ps.setInt(10, p.getSesionesMes());
            ps.setString(11, p.getObjetivo());
        }
    }
}