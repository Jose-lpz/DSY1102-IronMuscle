package cl.ironmuscle.ironmusclebase.model;

import cl.ironmuscle.ironmusclebase.exception.ValidacionNegocioException;
import java.util.List;

public class PlanEntrenamientoPersonalizado extends PlanContratado {
    private int sesionesMes; // 4 a 20
    private String objetivo; // Hipertrofia, Pérdida de peso, Rehabilitación

    public PlanEntrenamientoPersonalizado(String codigo, int duracionMeses, String estado, Socio socio,
                                          int sesionesMes, String objetivo) throws ValidacionNegocioException {
        super(codigo, duracionMeses, estado, socio);
        setSesionesMes(sesionesMes);
        setObjetivo(objetivo);
    }

    @Override
    public double calcularValorMensual() {
        double monto = 40000 + (9000 * sesionesMes);
        if ("Rehabilitación".equalsIgnoreCase(objetivo)) {
            monto += 10000;
        }
        return monto;
    }

    @Override
    public String getTipoPlan() {
        return "Entrenamiento Personalizado";
    }

    public int getSesionesMes() { return sesionesMes; }

    public void setSesionesMes(int sesionesMes) throws ValidacionNegocioException {
        if (sesionesMes < 4 || sesionesMes > 20) {
            throw new ValidacionNegocioException("Las sesiones mensuales deben estar entre 4 y 20.");
        }
        this.sesionesMes = sesionesMes;
    }

    public String getObjetivo() { return objetivo; }

    public void setObjetivo(String objetivo) throws ValidacionNegocioException {
        List<String> validos = List.of("Hipertrofia", "Pérdida de peso", "Rehabilitación");
        if (objetivo == null || !validos.contains(objetivo)) {
            throw new ValidacionNegocioException("Objetivo no válido. Seleccione Hipertrofia, Pérdida de peso o Rehabilitación.");
        }
        this.objetivo = objetivo;
    }
}