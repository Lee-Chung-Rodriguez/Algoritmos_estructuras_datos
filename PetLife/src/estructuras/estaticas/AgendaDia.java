package estructuras.estaticas;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import modelo.Cita;

public class AgendaDia implements Comparable<AgendaDia> {

    private final LocalDate fecha;
    private final Cita[][] matriz;
    private final LocalTime horaInicio;
    private final int minutosPorFranja;

    public AgendaDia(LocalDate fecha, int cantidadVeterinarios,
                     LocalTime horaInicio, LocalTime horaFin, int minutosPorFranja) {
        if (cantidadVeterinarios <= 0 || minutosPorFranja <= 0 || !horaInicio.isBefore(horaFin)) {
            throw new IllegalArgumentException("Parámetros de agenda inválidos");
        }
        int franjas = (int) (Duration.between(horaInicio, horaFin).toMinutes() / minutosPorFranja);
        if (franjas == 0) {
            throw new IllegalArgumentException("El horario no alcanza para una franja");
        }
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.minutosPorFranja = minutosPorFranja;
        this.matriz = new Cita[cantidadVeterinarios][franjas];
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public boolean estaLibre(int vet, LocalTime hora) {
        return matriz[validarVeterinario(vet)][indiceFranja(hora)] == null;
    }

    public boolean reservar(int vet, Cita cita) {
        int franja = indiceFranja(cita.getHora());
        if (matriz[validarVeterinario(vet)][franja] != null) {
            return false;
        }
        matriz[vet][franja] = cita;
        return true;
    }

    public void liberar(int vet, LocalTime hora) {
        matriz[validarVeterinario(vet)][indiceFranja(hora)] = null;
    }

    public Cita[] citasDeVeterinario(int vet) {
        Cita[] fila = matriz[validarVeterinario(vet)];
        int cantidad = 0;
        for (Cita c : fila) {
            if (c != null) {
                cantidad++;
            }
        }
        Cita[] resultado = new Cita[cantidad];
        int k = 0;
        for (Cita c : fila) {
            if (c != null) {
                resultado[k++] = c;
            }
        }
        return resultado;
    }

    @Override
    public int compareTo(AgendaDia otra) {
        return fecha.compareTo(otra.fecha);
    }

    private int validarVeterinario(int vet) {
        if (vet < 0 || vet >= matriz.length) {
            throw new IllegalArgumentException("Veterinario inexistente: " + vet);
        }
        return vet;
    }

    private int indiceFranja(LocalTime hora) {
        long minutos = Duration.between(horaInicio, hora).toMinutes();
        int franja = (int) (minutos / minutosPorFranja);
        if (minutos < 0 || franja >= matriz[0].length) {
            throw new IllegalArgumentException("Hora fuera del horario de atención: " + hora);
        }
        return franja;
    }

    public int cantidadVeterinarios() {
        return matriz.length;
    }

    public int cantidadFranjas() {
        return matriz[0].length;
    }

    public LocalTime horaDeFranja(int franja) {
        return horaInicio.plusMinutes((long) franja * minutosPorFranja);
    }

    /** Copia de la matriz de citas [veterinario][franja] (las celdas libres son null). */
    public Cita[][] copiaMatriz() {
        Cita[][] copia = new Cita[matriz.length][];
        for (int i = 0; i < matriz.length; i++) {
            copia[i] = estructuras.estaticas.OperacionesArreglo.copiar(matriz[i], matriz[i].length);
        }
        return copia;
    }
}
