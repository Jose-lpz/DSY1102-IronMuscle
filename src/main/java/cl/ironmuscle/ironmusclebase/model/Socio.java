package cl.ironmuscle.ironmusclebase.model;

import cl.ironmuscle.ironmusclebase.exception.PersistenciaException;

public class Socio {

    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Socio(String rut, String nombreCompleto, String telefono) throws PersistenciaException {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) throws PersistenciaException {
        if (rut == null || rut.trim().isEmpty()) {
            throw new PersistenciaException("El RUT del socio es obligatorio.");
        }
        String limpio = rut.trim();
        if (limpio.length() < 9 || limpio.length() > 10) {
            throw new PersistenciaException("El RUT debe tener formato sin puntos con guion (ej: 12345678-9).");
        }
        this.rut = limpio;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) throws PersistenciaException {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new PersistenciaException("El nombre completo del socio es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws PersistenciaException {
        if (telefono == null || telefono.trim().length() != 9) {
            throw new PersistenciaException("El teléfono debe tener exactamente 9 dígitos.");
        }
        this.telefono = telefono.trim();
    }
}