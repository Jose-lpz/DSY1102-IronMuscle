package cl.ironmuscle.ironmusclebase.model;

import cl.ironmuscle.ironmusclebase.exception.PersistenciaException;

public abstract class PlanContratado implements CalculableTotalContrato {

    public static final String ESTADO_PENDIENTE = "PENDIENTE";
    public static final String ESTADO_ACTIVO = "ACTIVO";
    public static final String ESTADO_SUSPENDIDO = "SUSPENDIDO";
    public static final String ESTADO_FINALIZADO = "FINALIZADO";

    private int id;
    private String rutSocio;
    private String codigoContrato;
    private int duracionMeses;
    private String estado;

    public PlanContratado(int id, String rutSocio, String codigoContrato, int duracionMeses, String estado) throws PersistenciaException {
        setId(id);
        setRutSocio(rutSocio);
        setCodigoContrato(codigoContrato);
        setDuracionMeses(duracionMeses);
        setEstado(estado);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) throws PersistenciaException {
        if (id < 0) {
            throw new PersistenciaException("El ID no puede ser negativo.");
        }
        this.id = id;
    }

    public String getRutSocio() {
        return rutSocio;
    }

    public void setRutSocio(String rutSocio) throws PersistenciaException {
        if (rutSocio == null || rutSocio.trim().isEmpty()) {
            throw new PersistenciaException("El RUT del socio es obligatorio.");
        }
        this.rutSocio = rutSocio.trim();
    }

    public String getCodigoContrato() {
        return codigoContrato;
    }

    public void setCodigoContrato(String codigoContrato) throws PersistenciaException {
        if (codigoContrato == null || codigoContrato.trim().length() < 8 || codigoContrato.trim().length() > 8) {
            throw new PersistenciaException("El código debe tener formato GYM-0000.");
        }
        this.codigoContrato = codigoContrato.trim();
    }

    public int getDuracionMeses() {
        return duracionMeses;
    }

    public void setDuracionMeses(int duracionMeses) throws PersistenciaException {
        if (duracionMeses < 1 || duracionMeses > 12) {
            throw new PersistenciaException("La duración debe estar entre 1 y 12 meses.");
        }
        this.duracionMeses = duracionMeses;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) throws PersistenciaException {
        if (estado == null || estado.trim().isEmpty()) {
            throw new PersistenciaException("El estado del plan es obligatorio.");
        }
        this.estado = estado.trim();
    }

    public abstract String getTipo();

    public abstract double calcularValorMensual();

    @Override
    public double calcularTotalContrato() {
        double total = calcularValorMensual() * duracionMeses;
        if (duracionMeses > 5) {
            total = total * 0.95;
        }
        return total;
    }
}