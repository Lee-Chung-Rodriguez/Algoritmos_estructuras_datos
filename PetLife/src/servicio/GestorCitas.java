package servicio;

import estructuras.estaticas.AgendaDia;
import estructuras.lineales.ListaDoble;
import estructuras.lineales.ListaEnlazadaSimple;
import excepciones.CruceHorarioException;
import excepciones.NoEncontradoException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;
import modelo.Cita;
import modelo.EstadoCita;
import modelo.Veterinario;

public class GestorCitas {

    public static final LocalTime HORA_INICIO = LocalTime.of(8, 0);
    public static final LocalTime HORA_FIN = LocalTime.of(18, 0);
    public static final int MINUTOS_POR_FRANJA = 30;

    private final ListaEnlazadaSimple<AgendaDia> agendas = new ListaEnlazadaSimple<>();
    private final ListaDoble<Cita> historialCitas = new ListaDoble<>();
    private int contadorId;

    public void programar(Cita cita) throws CruceHorarioException {
        Objects.requireNonNull(cita, "La cita es obligatoria");
        if (cita.getFecha().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("No se puede programar una cita en una fecha pasada");
        }
        int fila = indiceDe(cita.getVeterinario());
        AgendaDia agenda = obtenerOCrearAgenda(cita.getFecha());
        if (!agenda.reservar(fila, cita)) {
            throw cruce(cita.getVeterinario(), cita.getFecha(), cita.getHora());
        }
        historialCitas.insertarFinal(cita);
    }

    public void reprogramar(String idCita, LocalDate fecha, LocalTime hora)
            throws NoEncontradoException, CruceHorarioException {
        Cita cita = obtenerPorId(idCita);
        if (cita.getEstado() != EstadoCita.PROGRAMADA) {
            throw new IllegalStateException(
                    "Solo se puede reprogramar una cita en estado " + EstadoCita.PROGRAMADA);
        }
        if (fecha.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("No se puede reprogramar a una fecha pasada");
        }
        int fila = indiceDe(cita.getVeterinario());
        AgendaDia nueva = obtenerOCrearAgenda(fecha);
        if (!nueva.estaLibre(fila, hora)) {
            throw cruce(cita.getVeterinario(), fecha, hora);
        }
        buscarAgenda(cita.getFecha()).liberar(fila, cita.getHora());
        cita.reprogramar(fecha, hora);
        nueva.reservar(fila, cita);
    }

    public void cancelar(String idCita) throws NoEncontradoException {
        Cita cita = obtenerPorId(idCita);
        cita.cancelar();
        buscarAgenda(cita.getFecha()).liberar(indiceDe(cita.getVeterinario()), cita.getHora());
    }

    public boolean hayCruce(Veterinario veterinario, LocalDate fecha, LocalTime hora) {
        AgendaDia agenda = buscarAgenda(fecha);
        return agenda != null && !agenda.estaLibre(indiceDe(veterinario), hora);
    }

    public ListaEnlazadaSimple<Cita> citasDelDia(LocalDate fecha) {
        ListaEnlazadaSimple<Cita> resultado = new ListaEnlazadaSimple<>();
        for (Cita c : historialCitas) {
            if (c.getFecha().equals(fecha) && c.getEstado() != EstadoCita.CANCELADA) {
                resultado.insertarOrdenado(c);
            }
        }
        return resultado;
    }

    public ListaEnlazadaSimple<Cita> citasPorVeterinario(Veterinario veterinario) {
        ListaEnlazadaSimple<Cita> resultado = new ListaEnlazadaSimple<>();
        for (Cita c : historialCitas) {
            if (c.getVeterinario().equals(veterinario) && c.getEstado() != EstadoCita.CANCELADA) {
                resultado.insertarOrdenado(c);
            }
        }
        return resultado;
    }

    public AgendaDia agendaDe(LocalDate fecha) {
        return buscarAgenda(fecha);
    }

    /** Citas activas del veterinario en la fecha, ordenadas por hora (orden natural de la agenda). */
    public Cita[] citasDeVeterinarioEnFecha(Veterinario veterinario, LocalDate fecha) {
        AgendaDia agenda = buscarAgenda(fecha);
        if (agenda == null) {
            return new Cita[0];
        }
        return agenda.citasDeVeterinario(indiceDe(veterinario));
    }

    public ListaEnlazadaSimple<Cita> ultimasCitas(int cantidad) {
        ListaEnlazadaSimple<Cita> resultado = new ListaEnlazadaSimple<>();
        int[] agregadas = {0};
        historialCitas.recorrerAtras(c -> {
            if (agregadas[0] < cantidad) {
                resultado.insertarFinal(c);
                agregadas[0]++;
            }
        });
        return resultado;
    }

    public Cita buscarPorId(String idCita) {
        for (Cita c : historialCitas) {
            if (c.getIdCita().equalsIgnoreCase(idCita)) {
                return c;
            }
        }
        return null;
    }

    public Cita obtenerPorId(String idCita) throws NoEncontradoException {
        Cita cita = buscarPorId(idCita == null ? "" : idCita.trim());
        if (cita == null) {
            throw new NoEncontradoException("No existe una cita con id " + idCita);
        }
        return cita;
    }

    public ListaDoble<Cita> todas() {
        return historialCitas;
    }

    public String generarId() {
        return String.format("CT-%04d", ++contadorId);
    }

    private AgendaDia buscarAgenda(LocalDate fecha) {
        for (AgendaDia a : agendas) {
            if (a.getFecha().equals(fecha)) {
                return a;
            }
        }
        return null;
    }

    private AgendaDia obtenerOCrearAgenda(LocalDate fecha) {
        AgendaDia agenda = buscarAgenda(fecha);
        if (agenda == null) {
            agenda = new AgendaDia(fecha, GestorVeterinarios.MAX_VETERINARIOS,
                    HORA_INICIO, HORA_FIN, MINUTOS_POR_FRANJA);
            agendas.insertarOrdenado(agenda);
        }
        return agenda;
    }

    private int indiceDe(Veterinario veterinario) {
        int indice = veterinario.getIndiceAgenda();
        if (indice < 0) {
            throw new IllegalArgumentException("El veterinario no está registrado en el sistema");
        }
        return indice;
    }

    private CruceHorarioException cruce(Veterinario veterinario, LocalDate fecha, LocalTime hora) {
        return new CruceHorarioException(veterinario + " ya tiene una cita en la franja de las "
                + hora + " del " + fecha);
    }
}
