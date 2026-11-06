package modelo;

import java.time.LocalTime;

public class Turno implements Comparable<Turno> {

    private final int numero;
    private final Mascota mascota;
    private final Prioridad prioridad;
    private final String motivo;
    private final LocalTime horaLlegada = LocalTime.now();
    private Cita cita;

    public Turno(int numero, Mascota mascota, Prioridad prioridad, String motivo) {
        if (numero <= 0) {
            throw new IllegalArgumentException("El número de turno debe ser mayor que 0");
        }
        this.numero = numero;
        this.mascota = Validacion.obligatorio(mascota, "La mascota");
        this.prioridad = Validacion.obligatorio(prioridad, "La prioridad");
        this.motivo = Validacion.texto(motivo, "El motivo es");
    }

    public int getNumero() {
        return numero;
    }

    public Mascota getMascota() {
        return mascota;
    }

    public Prioridad getPrioridad() {
        return prioridad;
    }

    public String getMotivo() {
        return motivo;
    }

    public LocalTime getHoraLlegada() {
        return horaLlegada;
    }

    public Cita getCita() {
        return cita;
    }

    public void vincularCita(Cita cita) {
        this.cita = cita;
    }

    @Override
    public int compareTo(Turno otro) {
        int porPrioridad = prioridad.compareTo(otro.prioridad);
        return porPrioridad != 0 ? porPrioridad : Integer.compare(numero, otro.numero);
    }

    @Override
    public String toString() {
        return "#" + numero + " " + mascota.getNombre() + " [" + prioridad + "] - " + motivo;
    }
}
