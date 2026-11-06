package modelo;

import java.time.LocalDate;

public class Vacunacion extends RegistroClinico {

    private final String nombreVacuna;
    private final String lote;
    private final LocalDate fechaProximaDosis;

    public Vacunacion(String idRegistro, LocalDate fecha, Veterinario veterinario,
                      String observaciones, String nombreVacuna, String lote,
                      LocalDate fechaProximaDosis) {
        super(idRegistro, fecha, veterinario, observaciones);
        this.nombreVacuna = Validacion.texto(nombreVacuna, "El nombre de la vacuna es");
        this.lote = Validacion.textoOpcional(lote);
        if (fechaProximaDosis != null && !fechaProximaDosis.isAfter(fecha)) {
            throw new IllegalArgumentException("La próxima dosis debe ser posterior a la aplicación");
        }
        this.fechaProximaDosis = fechaProximaDosis;
    }

    public String getNombreVacuna() {
        return nombreVacuna;
    }

    public String getLote() {
        return lote;
    }

    public LocalDate getFechaProximaDosis() {
        return fechaProximaDosis;
    }

    @Override
    public String getTipo() {
        return "Vacunación";
    }

    @Override
    public String toString() {
        return super.toString() + ": " + nombreVacuna
                + (fechaProximaDosis == null ? "" : " (próxima dosis: " + fechaProximaDosis + ")");
    }
}
