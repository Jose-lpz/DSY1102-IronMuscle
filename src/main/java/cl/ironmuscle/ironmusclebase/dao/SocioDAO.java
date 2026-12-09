package cl.ironmuscle.ironmusclebase.dao;

import cl.ironmuscle.ironmusclebase.model.Socio;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface SocioDAO {
    void guardar(Socio socio) throws SQLException;
    Optional<Socio> buscarPorRut(String rut) throws SQLException;
    List<Socio> listarTodos() throws SQLException;
}