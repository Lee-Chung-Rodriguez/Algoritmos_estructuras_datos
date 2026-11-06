package servicio;

import estructuras.lineales.ListaEnlazadaSimple;
import java.time.LocalDate;
import java.util.Objects;
import modelo.Cita;
import modelo.EstadoCita;
import modelo.Mascota;
import modelo.RegistroClinico;
import modelo.Veterinario;

public class GestorReportes {

    private final GestorMascotas mascotas;
    private final GestorCitas citas;

    public GestorReportes(GestorMascotas mascotas, GestorCitas citas) {
        this.mascotas = Objects.requireNonNull(mascotas);
        this.citas = Objects.requireNonNull(citas);
    }

    public ListaEnlazadaSimple<Mascota> mascotasAtendidasPorFecha(LocalDate fecha) {
        ListaEnlazadaSimple<Mascota> resultado = new ListaEnlazadaSimple<>();
        for (Mascota m : mascotas.listarOrdenadas()) {
            if (!m.getHistorial().buscarPorFecha(fecha).estaVacia()) {
                resultado.insertarFinal(m);
            }
        }
        return resultado;
    }

    public ListaEnlazadaSimple<Mascota> mascotasAtendidasPorVeterinario(Veterinario veterinario) {
        ListaEnlazadaSimple<Mascota> resultado = new ListaEnlazadaSimple<>();
        for (Mascota m : mascotas.listarOrdenadas()) {
            for (RegistroClinico r : m.getHistorial().listarCronologico()) {
                if (r.getVeterinario().equals(veterinario)) {
                    resultado.insertarFinal(m);
                    break;
                }
            }
        }
        return resultado;
    }

    public ListaEnlazadaSimple<Cita> citasPorEstado(EstadoCita estado) {
        ListaEnlazadaSimple<Cita> resultado = new ListaEnlazadaSimple<>();
        for (Cita c : citas.todas()) {
            if (c.getEstado() == estado) {
                resultado.insertarOrdenado(c);
            }
        }
        return resultado;
    }
}
