package cl.ironmuscle.ironmusclebase.dao;

import cl.ironmuscle.ironmusclebase.conexion.ConexionBD;
import cl.ironmuscle.ironmusclebase.exception.ValidacionNegocioException;
import cl.ironmuscle.ironmusclebase.model.Socio;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SocioDAOImpl implements SocioDAO {

    @Override
    public void guardar(Socio socio) throws SQLException {
        String sql = "INSERT INTO socio (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, socio.getRut());
            ps.setString(2, socio.getNombreCompleto());
            ps.setString(3, socio.getTelefono());
            ps.executeUpdate();
        }
    }

    @Override
    public Optional<Socio> buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT rut, nombre_completo, telefono FROM socio WHERE rut = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearSocio(rs));
                }
            }
        } catch (ValidacionNegocioException e) {
            throw new SQLException("Error de integridad en socio: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Socio> listarTodos() throws SQLException {
        List<Socio> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono FROM socio ORDER BY nombre_completo";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearSocio(rs));
            }
        } catch (ValidacionNegocioException e) {
            throw new SQLException("Error al listar socios: " + e.getMessage(), e);
        }
        return lista;
    }

    private Socio mapearSocio(ResultSet rs) throws SQLException, ValidacionNegocioException {
        return new Socio(
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );
    }
}