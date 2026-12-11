package cl.ironmuscle.ironmusclebase.model;

import cl.ironmuscle.ironmusclebase.exception.PersistenciaException;

public class PlanClasesGrupales extends PlanContratado {

    public static final String TIPO = "Clases Grupales";
    private static final double TARIFA_BASE = 30000;
    private static final double VALOR_CLASE_SEMANAL = 3500;
    private static final double RECARGO_DISCIPLINA = 4000;

    private String disciplina;
    private int clasesSemana;

    public PlanClasesGrupales(int id, String rutSocio, String codigoContrato, int duracionMeses, String estado,
                              String disciplina, int clasesSemana) throws PersistenciaException {
        super(id, rutSocio, codigoContrato, duracionMeses, estado);
        setDisciplina(disciplina);
        setClasesSemana(clasesSemana);
    }

    public String getDisciplina() {
        return disciplina;
    }

    public void setDisciplina(String disciplina) throws PersistenciaException {
        if (disciplina == null || disciplina.trim().isEmpty()) {
            throw new PersistenciaException("La disciplina es obligatoria.");
        }
        this.disciplina = disciplina.trim();
    }

    public int getClasesSemana() {
        return clasesSemana;
    }

    public void setClasesSemana(int clasesSemana) throws PersistenciaException {
        if (clasesSemana < 2 || clasesSemana > 6) {
            throw new PersistenciaException("Las clases por semana deben estar entre 2 y 6.");
        }
        this.clasesSemana = clasesSemana;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularValorMensual() {
        double total = TARIFA_BASE + (clasesSemana * VALOR_CLASE_SEMANAL);
        if ("CrossFit".equals(disciplina) || "Boxeo".equals(disciplina)) {
            total += RECARGO_DISCIPLINA;
        }
        return total;
    }
}