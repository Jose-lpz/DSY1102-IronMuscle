package cl.ironmuscle.ironmusclebase.model;

import cl.ironmuscle.ironmusclebase.exception.ValidacionNegocioException;

public abstract class PlanContratado implements CalculableTotalContrato {
    private String codigo;
    private int duracionMeses;
    private String estado;
    private Socio socio;

    public PlanContratado() {
        this.estado = "Pendiente de pago";
    }

    public PlanContratado(String codigo, int duracionMeses, String estado, Socio socio) throws ValidacionNegocioException {
        setCodigo(codigo);
        setDuracionMeses(duracionMeses);
        setEstado(estado);
        setSocio(socio);
    }

    public abstract double calcularValorMensual();
    public abstract String getTipoPlan();

    @Override
    public double calcularTotalContrato() {
        double total = calcularValorMensual() * duracionMeses;
        if (duracionMeses >= 6) {
            total = total * 0.95; // 5% de descuento por 6 o más meses
        }
        return total;
    }

    public String getCodigo() { return codigo; }

    public void setCodigo(String codigo) throws ValidacionNegocioException {
        if (codigo == null || !codigo.trim().matches("^GYM-\\d{4}$")) {
            throw new ValidacionNegocioException("El código debe tener el formato GYM- seguido de 4 números (ej: GYM-1024).");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public int getDuracionMeses() { return duracionMeses; }

    public void setDuracionMeses(int duracionMeses) throws ValidacionNegocioException {
        if (duracionMeses < 1 || duracionMeses > 12) {
            throw new ValidacionNegocioException("La duración del contrato debe estar entre 1 y 12 meses.");
        }
        this.duracionMeses = duracionMeses;
    }

    public String getEstado() { return estado; }

    public void setEstado(String estado) throws ValidacionNegocioException {
        if (estado == null || (!estado.equals("Pendiente de pago") && !estado.equals("Activo")
                && !estado.equals("Suspendido") && !estado.equals("Finalizado"))) {
            throw new ValidacionNegocioException("Estado de plan no válido.");
        }
        this.estado = estado;
    }

    public Socio getSocio() { return socio; }

    public void setSocio(Socio socio) throws ValidacionNegocioException {
        if (socio == null) {
            throw new ValidacionNegocioException("Debe asociar un socio válido al plan.");
        }
        this.socio = socio;
    }
}