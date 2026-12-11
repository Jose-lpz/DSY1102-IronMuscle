package cl.ironmuscle.ironmusclebase.model;

import cl.ironmuscle.ironmusclebase.exception.PersistenciaException;

public class PlanEntrenamientoPersonalizado extends PlanContratado {

    public static final String TIPO = "Entrenamiento Personalizado";
    private static final double TARIFA_BASE = 40000;
    private static final double VALOR_SESION = 9000;
    private static final double RECARGO_REHABILITACION = 10000;

    private int sesionesMes;
    private String objetivo;

    public PlanEntrenamientoPersonalizado(int id, String rutSocio, String codigoContrato, int duracionMeses, String estado,
                                          int sesionesMes, String objetivo) throws PersistenciaException {
        super(id, rutSocio, codigoContrato, duracionMeses, estado);
        setSesionesMes(sesionesMes);
        setObjetivo(objetivo);
    }

    public int getSesionesMes() {
        return sesionesMes;
    }

    public void setSesionesMes(int sesionesMes) throws PersistenciaException {
        if (sesionesMes < 4 || sesionesMes > 20) {
            throw new PersistenciaException("Las sesiones al mes deben estar entre 4 y 20.");
        }
        this.sesionesMes = sesionesMes;
    }

    public String getObjetivo() {
        return objetivo;
    }

    public void setObjetivo(String objetivo) throws PersistenciaException {
        if (objetivo == null || objetivo.trim().isEmpty()) {
            throw new PersistenciaException("El objetivo es obligatorio.");
        }
        this.objetivo = objetivo.trim();
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularValorMensual() {
        double total = TARIFA_BASE + (sesionesMes * VALOR_SESION);
        if ("Rehabilitación".equals(objetivo)) {
            total += RECARGO_REHABILITACION;
        }
        return total;
    }
}