package cl.ironmuscle.ironmusclebase.model;

import cl.ironmuscle.ironmusclebase.exception.PersistenciaException;

public class PlanSalaLibre extends PlanContratado {

    public static final String TIPO = "Sala Libre";
    private static final double TARIFA_BASE = 25000;
    private static final double RECARGO_FULL = 8000;
    private static final double RECARGO_NUTRICIONAL = 5000;

    private String horarioAcceso;
    private boolean evaluacionNutricional;

    public PlanSalaLibre(int id, String rutSocio, String codigoContrato, int duracionMeses, String estado,
                         String horarioAcceso, boolean evaluacionNutricional) throws PersistenciaException {
        super(id, rutSocio, codigoContrato, duracionMeses, estado);
        setHorarioAcceso(horarioAcceso);
        this.evaluacionNutricional = evaluacionNutricional;
    }

    public String getHorarioAcceso() {
        return horarioAcceso;
    }

    public void setHorarioAcceso(String horarioAcceso) throws PersistenciaException {
        if (horarioAcceso == null || horarioAcceso.trim().isEmpty()) {
            throw new PersistenciaException("El horario de acceso es obligatorio.");
        }
        this.horarioAcceso = horarioAcceso.trim();
    }

    public boolean isEvaluacionNutricional() {
        return evaluacionNutricional;
    }

    public void setEvaluacionNutricional(boolean evaluacionNutricional) {
        this.evaluacionNutricional = evaluacionNutricional;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularValorMensual() {
        double total = TARIFA_BASE;
        if ("Full".equals(horarioAcceso)) {
            total += RECARGO_FULL;
        }
        if (evaluacionNutricional) {
            total += RECARGO_NUTRICIONAL;
        }
        return total;
    }
}