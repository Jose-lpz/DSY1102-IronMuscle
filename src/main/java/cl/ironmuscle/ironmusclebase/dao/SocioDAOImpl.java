package cl.ironmuscle.ironmusclebase.dao;

import cl.ironmuscle.ironmusclebase.conexion.ConexionBD;
import cl.ironmuscle.ironmusclebase.exception.PersistenciaException;
import cl.ironmuscle.ironmusclebase.model.Socio;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SocioDAOImpl implements SocioDAO {

    @Override
    public List<Socio> listarTodos() throws PersistenciaException {
        String sql = """
                SELECT rut, nombre_completo, telefono
                FROM socio
                ORDER BY nombre_completo
                """;

        List<Socio> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String rut = rs.getString("rut");
                String nombre = rs.getString("nombre_completo");
                String telefono = rs.getString("telefono");
                Socio socio = new Socio(rut, nombre, telefono);
                lista.add(socio);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar socios");
        }

        return lista;
    }

    @Override
    public void insertar(Socio socio) throws PersistenciaException {
        String sql = """
                INSERT INTO socio (rut, nombre_completo, telefono)
                VALUES (?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, socio.getRut());
            ps.setString(2, socio.getNombreCompleto());
            ps.setString(3, socio.getTelefono());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar socio");
        }
    }

    @Override
    public void actualizar(Socio socio) throws PersistenciaException {
        String sql = """
                UPDATE socio
                SET nombre_completo = ?, telefono = ?
                WHERE rut = ?
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, socio.getNombreCompleto());
            ps.setString(2, socio.getTelefono());
            ps.setString(3, socio.getRut());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar socio");
        }
    }

    @Override
    public void eliminar(String rut) throws PersistenciaException {
        String sql = "DELETE FROM socio WHERE rut = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar socio");
        }
    }
}