package modelo;

import java.time.LocalDate;

public class Consulta extends RegistroClinico {

    private final String motivo;
    private final String diagnostico;
    private final double pesoRegistradoKg;

    public Consulta(String idRegistro, LocalDate fecha, Veterinario veterinario,
                    String observaciones, String motivo, String diagnostico,
                    double pesoRegistradoKg) {
        super(idRegistro, fecha, veterinario, observaciones);
        this.motivo = Validacion.texto(motivo, "El motivo es");
        this.diagnostico = Validacion.textoOpcional(diagnostico);
        this.pesoRegistradoKg = Validacion.positivo(pesoRegistradoKg, "El peso");
    }

    public String getMotivo() {
        return motivo;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public double getPesoRegistradoKg() {
        return pesoRegistradoKg;
    }

    @Override
    public String getTipo() {
        return "Consulta";
    }

    @Override
    public String toString() {
        return super.toString() + ": " + motivo
                + (diagnostico.isEmpty() ? "" : " → " + diagnostico);
    }
}
