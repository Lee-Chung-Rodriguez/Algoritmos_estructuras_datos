package servicio;

import estructuras.lineales.ColaArreglo;
import estructuras.lineales.ColaPrioridad;
import estructuras.lineales.ListaEnlazadaSimple;
import java.time.LocalDate;
import java.util.Objects;
import modelo.Cita;
import modelo.Mascota;
import modelo.Prioridad;
import modelo.Turno;

public class GestorFilaEspera {

    public static final int CAPACIDAD_RECIENTES = 5;

    private final ColaPrioridad<Turno> fila = new ColaPrioridad<>();
    private final ColaArreglo<Turno> recientes = new ColaArreglo<>(CAPACIDAD_RECIENTES);
    private int contadorTurnos;

    public Turno registrarLlegada(Mascota mascota, Prioridad prioridad, String motivo) {
        Objects.requireNonNull(mascota, "La mascota es obligatoria");
        exigirQueNoEsteEnFila(mascota);
        Turno turno = new Turno(contadorTurnos + 1, mascota, prioridad, motivo);
        contadorTurnos++;
        fila.enqueue(turno, prioridad.getNivel());
        return turno;
    }

    public Turno registrarLlegadaConCita(Cita cita) {
        Objects.requireNonNull(cita, "La cita es obligatoria");
        if (!cita.getFecha().equals(LocalDate.now())) {
            throw new IllegalArgumentException("La cita no es para hoy (" + cita.getFecha() + ")");
        }
        exigirQueNoEsteEnFila(cita.getMascota());
        Turno turno = new Turno(contadorTurnos + 1, cita.getMascota(), Prioridad.NORMAL, cita.getMotivo());
        cita.marcarEnEspera();
        turno.vincularCita(cita);
        contadorTurnos++;
        fila.enqueue(turno, turno.getPrioridad().getNivel());
        return turno;
    }

    public Turno atenderSiguiente() {
        if (fila.estaVacia()) {
            return null;
        }
        Turno turno = fila.dequeue();
        if (turno.getCita() != null) {
            turno.getCita().marcarAtendida();
        }
        if (recientes.estaLlena()) {
            recientes.dequeue();
        }
        recientes.enqueue(turno);
        return turno;
    }

    /** Últimos turnos atendidos (máximo 5), del más antiguo al más reciente. */
    public ListaEnlazadaSimple<Turno> ultimosAtendidos() {
        ListaEnlazadaSimple<Turno> resultado = new ListaEnlazadaSimple<>();
        for (Turno t : recientes) {
            resultado.insertarFinal(t);
        }
        return resultado;
    }

    public Turno verSiguiente() {
        return fila.estaVacia() ? null : fila.peek();
    }

    public ListaEnlazadaSimple<Turno> listarFila() {
        return fila.listarPorPrioridad();
    }

    public int cantidadEnEspera() {
        return fila.tamanio();
    }

    private void exigirQueNoEsteEnFila(Mascota mascota) {
        for (Turno t : fila.listarPorPrioridad()) {
            if (t.getMascota().equals(mascota)) {
                throw new IllegalStateException(mascota.getNombre() + " ya está en la fila de espera");
            }
        }
    }
}
