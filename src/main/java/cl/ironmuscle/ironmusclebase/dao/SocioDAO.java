package cl.ironmuscle.ironmusclebase.dao;

import cl.ironmuscle.ironmusclebase.exception.PersistenciaException;
import cl.ironmuscle.ironmusclebase.model.Socio;
import java.util.List;

public interface SocioDAO {

    public List<Socio> listarTodos() throws PersistenciaException;

    public void insertar(Socio socio) throws PersistenciaException;

    public void actualizar(Socio socio) throws PersistenciaException;

    public void eliminar(String rut) throws PersistenciaException;
}