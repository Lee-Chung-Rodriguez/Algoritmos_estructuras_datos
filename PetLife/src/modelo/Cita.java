package modelo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

public class Cita implements Comparable<Cita> {

    private final String idCita;
    private LocalDate fecha;
    private LocalTime hora;
    private final Mascota mascota;
    private final Veterinario veterinario;
    private final String motivo;
    private EstadoCita estado = EstadoCita.PROGRAMADA;

    public Cita(String idCita, LocalDate fecha, LocalTime hora,
                Mascota mascota, Veterinario veterinario, String motivo) {
        this.idCita = Validacion.texto(idCita, "El id de la cita es");
        this.fecha = Validacion.obligatorio(fecha, "La fecha");
        this.hora = Validacion.obligatorio(hora, "La hora");
        this.mascota = Validacion.obligatorio(mascota, "La mascota");
        this.veterinario = Validacion.obligatorio(veterinario, "El veterinario");
        this.motivo = Validacion.texto(motivo, "El motivo es");
    }

    public String getIdCita() {
        return idCita;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public LocalTime getHora() {
        return hora;
    }

    public Mascota getMascota() {
        return mascota;
    }

    public Veterinario getVeterinario() {
        return veterinario;
    }

    public String getMotivo() {
        return motivo;
    }

    public EstadoCita getEstado() {
        return estado;
    }

    public void reprogramar(LocalDate nuevaFecha, LocalTime nuevaHora) {
        exigirEstado("reprogramar", EstadoCita.PROGRAMADA);
        this.fecha = Validacion.obligatorio(nuevaFecha, "La fecha");
        this.hora = Validacion.obligatorio(nuevaHora, "La hora");
    }

    public void marcarEnEspera() {
        exigirEstado("marcar en espera", EstadoCita.PROGRAMADA);
        estado = EstadoCita.EN_ESPERA;
    }

    public void marcarAtendida() {
        exigirEstado("marcar como atendida", EstadoCita.PROGRAMADA, EstadoCita.EN_ESPERA);
        estado = EstadoCita.ATENDIDA;
    }

    public void cancelar() {
        exigirEstado("cancelar", EstadoCita.PROGRAMADA, EstadoCita.EN_ESPERA);
        estado = EstadoCita.CANCELADA;
    }

    private void exigirEstado(String accion, EstadoCita... permitidos) {
        for (EstadoCita e : permitidos) {
            if (estado == e) {
                return;
            }
        }
        throw new IllegalStateException(
                "No se puede " + accion + " una cita en estado " + estado);
    }

    @Override
    public int compareTo(Cita otra) {
        int porFecha = fecha.compareTo(otra.fecha);
        if (porFecha != 0) {
            return porFecha;
        }
        int porHora = hora.compareTo(otra.hora);
        return porHora != 0 ? porHora : idCita.compareTo(otra.idCita);
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Cita c && idCita.equals(c.idCita));
    }

    @Override
    public int hashCode() {
        return Objects.hash(idCita);
    }

    @Override
    public String toString() {
        return fecha + " " + hora + " - " + mascota.getNombre() + " con " + veterinario;
    }
}
