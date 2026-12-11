package cl.ironmuscle.ironmusclebase.dao;

import cl.ironmuscle.ironmusclebase.exception.PersistenciaException;
import cl.ironmuscle.ironmusclebase.model.PlanContratado;
import java.util.List;

public interface PlanDAO {

    public List<PlanContratado> listarTodos() throws PersistenciaException;

    public void insertar(PlanContratado plan) throws PersistenciaException;

    public void actualizar(PlanContratado plan) throws PersistenciaException;

    public void eliminar(int id) throws PersistenciaException;
}