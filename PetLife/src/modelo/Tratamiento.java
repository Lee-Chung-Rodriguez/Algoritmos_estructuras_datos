package modelo;

import java.time.LocalDate;

public class Tratamiento extends RegistroClinico {

    private final String medicamento;
    private final String dosis;
    private final int duracionDias;

    public Tratamiento(String idRegistro, LocalDate fecha, Veterinario veterinario,
                       String observaciones, String medicamento, String dosis,
                       int duracionDias) {
        super(idRegistro, fecha, veterinario, observaciones);
        this.medicamento = Validacion.texto(medicamento, "El medicamento es");
        this.dosis = Validacion.texto(dosis, "La dosis es");
        if (duracionDias <= 0) {
            throw new IllegalArgumentException("La duración debe ser de al menos 1 día");
        }
        this.duracionDias = duracionDias;
    }

    public String getMedicamento() {
        return medicamento;
    }

    public String getDosis() {
        return dosis;
    }

    public int getDuracionDias() {
        return duracionDias;
    }

    public LocalDate getFechaFin() {
        return getFecha().plusDays(duracionDias);
    }

    @Override
    public String getTipo() {
        return "Tratamiento";
    }

    @Override
    public String toString() {
        return super.toString() + ": " + medicamento + " (" + dosis + ", " + duracionDias + " días)";
    }
}
