package modelo;

import java.time.LocalDate;
import java.util.Objects;

public abstract class RegistroClinico implements Comparable<RegistroClinico> {

    private final String idRegistro;
    private final LocalDate fecha;
    private final Veterinario veterinario;
    private String observaciones;

    protected RegistroClinico(String idRegistro, LocalDate fecha,
                              Veterinario veterinario, String observaciones) {
        this.idRegistro = Validacion.texto(idRegistro, "El id del registro es");
        this.fecha = Validacion.obligatorio(fecha, "La fecha");
        this.veterinario = Validacion.obligatorio(veterinario, "El veterinario");
        this.observaciones = Validacion.textoOpcional(observaciones);
    }

    public abstract String getTipo();

    public String getIdRegistro() {
        return idRegistro;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public Veterinario getVeterinario() {
        return veterinario;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = Validacion.textoOpcional(observaciones);
    }

    @Override
    public int compareTo(RegistroClinico otro) {
        int porFecha = fecha.compareTo(otro.fecha);
        return porFecha != 0 ? porFecha : idRegistro.compareTo(otro.idRegistro);
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof RegistroClinico r && compareTo(r) == 0);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fecha, idRegistro);
    }

    @Override
    public String toString() {
        return fecha + " - " + getTipo();
    }
}
