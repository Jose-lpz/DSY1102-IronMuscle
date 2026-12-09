package cl.ironmuscle.ironmusclebase.dao;

import cl.ironmuscle.ironmusclebase.model.PlanContratado;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface PlanDAO {
    void guardar(PlanContratado plan) throws SQLException;
    void actualizar(PlanContratado plan) throws SQLException;
    void eliminar(String codigo) throws SQLException;
    Optional<PlanContratado> buscarPorCodigo(String codigo) throws SQLException;
    List<PlanContratado> listarTodos() throws SQLException;
}