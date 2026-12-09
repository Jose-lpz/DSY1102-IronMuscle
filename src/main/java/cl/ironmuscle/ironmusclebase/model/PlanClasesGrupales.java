package cl.ironmuscle.ironmusclebase.model;

import cl.ironmuscle.ironmusclebase.exception.ValidacionNegocioException;
import java.util.List;

public class PlanClasesGrupales extends PlanContratado {
    private String disciplina; // Spinning, CrossFit, Yoga, Boxeo
    private int clasesSemana;  // 2 a 6

    public PlanClasesGrupales(String codigo, int duracionMeses, String estado, Socio socio,
                              String disciplina, int clasesSemana) throws ValidacionNegocioException {
        super(codigo, duracionMeses, estado, socio);
        setDisciplina(disciplina);
        setClasesSemana(clasesSemana);
    }

    @Override
    public double calcularValorMensual() {
        double monto = 30000 + (3500 * clasesSemana);
        if ("CrossFit".equalsIgnoreCase(disciplina) || "Boxeo".equalsIgnoreCase(disciplina)) {
            monto += 4000;
        }
        return monto;
    }

    @Override
    public String getTipoPlan() {
        return "Clases Grupales";
    }

    public String getDisciplina() { return disciplina; }

    public void setDisciplina(String disciplina) throws ValidacionNegocioException {
        List<String> validas = List.of("Spinning", "CrossFit", "Yoga", "Boxeo");
        if (disciplina == null || !validas.contains(disciplina)) {
            throw new ValidacionNegocioException("Disciplina no válida. Seleccione Spinning, CrossFit, Yoga o Boxeo.");
        }
        this.disciplina = disciplina;
    }

    public int getClasesSemana() { return clasesSemana; }

    public void setClasesSemana(int clasesSemana) throws ValidacionNegocioException {
        if (clasesSemana < 2 || clasesSemana > 6) {
            throw new ValidacionNegocioException("Las clases por semana deben estar entre 2 y 6.");
        }
        this.clasesSemana = clasesSemana;
    }
}