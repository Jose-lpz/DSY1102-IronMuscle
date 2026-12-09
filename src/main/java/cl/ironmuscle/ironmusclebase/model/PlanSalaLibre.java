package cl.ironmuscle.ironmusclebase.model;

import cl.ironmuscle.ironmusclebase.exception.ValidacionNegocioException;

public class PlanSalaLibre extends PlanContratado {
    private String horarioAcceso; // Diurno, Full
    private boolean evaluacionNutricional;

    public PlanSalaLibre(String codigo, int duracionMeses, String estado, Socio socio,
                         String horarioAcceso, boolean evaluacionNutricional) throws ValidacionNegocioException {
        super(codigo, duracionMeses, estado, socio);
        setHorarioAcceso(horarioAcceso);
        this.evaluacionNutricional = evaluacionNutricional;
    }

    @Override
    public double calcularValorMensual() {
        double monto = 25000;
        if ("Full".equalsIgnoreCase(horarioAcceso)) {
            monto += 8000;
        }
        if (evaluacionNutricional) {
            monto += 5000;
        }
        return monto;
    }

    @Override
    public String getTipoPlan() {
        return "Sala Libre";
    }

    public String getHorarioAcceso() { return horarioAcceso; }

    public void setHorarioAcceso(String horarioAcceso) throws ValidacionNegocioException {
        if (horarioAcceso == null || (!horarioAcceso.equals("Diurno") && !horarioAcceso.equals("Full"))) {
            throw new ValidacionNegocioException("El horario de acceso debe ser Diurno o Full.");
        }
        this.horarioAcceso = horarioAcceso;
    }

    public boolean isEvaluacionNutricional() { return evaluacionNutricional; }
    public void setEvaluacionNutricional(boolean evaluacionNutricional) { this.evaluacionNutricional = evaluacionNutricional; }
}