package servicio;

import estructuras.arboles.ArbolGeneral;
import estructuras.estaticas.AgendaDia;
import estructuras.estaticas.OperacionesArreglo;
import estructuras.estaticas.OperacionesMatriz;
import estructuras.lineales.ListaEnlazadaSimple;
import java.time.LocalDate;
import java.time.LocalTime;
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

    /** Compara y fusiona (por hora) las agendas de dos veterinarios en una fecha. */
    public String compararVeterinarios(Veterinario a, Veterinario b, LocalDate fecha) {
        Cita[] citasA = citas.citasDeVeterinarioEnFecha(a, fecha);
        Cita[] citasB = citas.citasDeVeterinarioEnFecha(b, fecha);
        LocalTime[] horasA = horasDe(citasA);
        LocalTime[] horasB = horasDe(citasB);
        Cita[] combinada = OperacionesArreglo.fusionar(citasA, citasB);

        StringBuilder sb = new StringBuilder("=== COMPARACIÓN DE AGENDAS EL " + fecha + " ===\n");
        sb.append(a).append(": ").append(citasA.length).append(" cita(s)\n");
        sb.append(b).append(": ").append(citasB.length).append(" cita(s)\n");
        sb.append("Mismos horarios ocupados: ")
          .append(OperacionesArreglo.sonIguales(horasA, horasB) ? "sí" : "no").append("\n\n");
        sb.append("--- Agenda combinada (fusión ordenada por hora) ---\n");
        if (combinada.length == 0) {
            sb.append("Ninguno tiene citas ese día.\n");
        }
        for (Cita c : combinada) {
            sb.append(String.format(" %s | %s | %s con %s | %s%n", c.getHora(), c.getIdCita(),
                    c.getMascota().getNombre(), c.getVeterinario(), c.getEstado()));
        }
        return sb.toString();
    }

    private static LocalTime[] horasDe(Cita[] citasDia) {
        LocalTime[] horas = new LocalTime[citasDia.length];
        for (int i = 0; i < citasDia.length; i++) {
            horas[i] = citasDia[i].getHora();
        }
        return horas;
    }

    /** Matriz de ocupación del día: se transpone [veterinario][franja] para mostrar franjas en filas. */
    public String ocupacionDelDia(LocalDate fecha, Veterinario[] veterinarios) {
        StringBuilder sb = new StringBuilder("=== OCUPACIÓN DEL " + fecha + " (X = ocupado, . = libre) ===\n");
        AgendaDia agenda = citas.agendaDe(fecha);
        if (agenda == null) {
            return sb.append("No hay citas programadas ese día.\n").toString();
        }
        Cita[][] porFranja = OperacionesMatriz.transponer(agenda.copiaMatriz(), Cita.class);
        sb.append("Hora ");
        for (Veterinario v : veterinarios) {
            sb.append(String.format(" %-5s", v.getCodigo()));
        }
        sb.append("\n");
        for (int f = 0; f < porFranja.length; f++) {
            sb.append(String.format("%s", agenda.horaDeFranja(f)));
            for (Veterinario v : veterinarios) {
                Cita c = porFranja[f][v.getIndiceAgenda()];
                sb.append(String.format(" %-5s", c == null || c.getEstado() == EstadoCita.CANCELADA ? "." : "X"));
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    /** Árbol general Clínica → Especie → Raza → Mascota, con recorridos en profundidad y anchura. */
    public String taxonomiaDeMascotas() {
        ArbolGeneral<String> arbol = new ArbolGeneral<>("Pacientes de PetLife");
        for (Mascota m : mascotas.listarOrdenadas()) {
            ArbolGeneral.Nodo<String> especie = hijoOCrear(arbol, arbol.getRaiz(), m.getEspecie().toString());
            String raza = m.getRaza() == null || m.getRaza().isBlank() ? "(sin raza)" : m.getRaza();
            ArbolGeneral.Nodo<String> nodoRaza = hijoOCrear(arbol, especie, raza);
            arbol.agregarHijo(nodoRaza, m.getCodigo() + " " + m.getNombre());
        }
        StringBuilder sb = new StringBuilder("=== TAXONOMÍA DE PACIENTES ===\n");
        arbol.recorrerProfundidad((dato, nivel) -> sb.append("  ".repeat(nivel))
                .append(nivel == 0 ? "" : "- ").append(dato).append("\n"));
        int[] porNivel = new int[arbol.altura()];
        arbol.recorrerAnchura((dato, nivel) -> porNivel[nivel]++);
        sb.append("\nNodos: ").append(arbol.contarNodos()).append(" | Altura: ").append(arbol.altura())
          .append("\nNodos por nivel (recorrido por anchura): ");
        for (int i = 0; i < porNivel.length; i++) {
            sb.append(i == 0 ? "" : ", ").append("N").append(i).append("=").append(porNivel[i]);
        }
        return sb.append("\n").toString();
    }

    private static ArbolGeneral.Nodo<String> hijoOCrear(ArbolGeneral<String> arbol,
                                                        ArbolGeneral.Nodo<String> padre, String dato) {
        ArbolGeneral.Nodo<String> hijo = arbol.buscarHijo(padre, dato);
        return hijo != null ? hijo : arbol.agregarHijo(padre, dato);
    }

    /** Estado del índice AVL de mascotas con sus tres recorridos. */
    public String indiceMascotasAVL() {
        StringBuilder sb = new StringBuilder("=== ÍNDICE DE MASCOTAS (ÁRBOL AVL POR CÓDIGO) ===\n");
        int n = mascotas.cantidad();
        if (n == 0) {
            return sb.append("El índice está vacío.\n").toString();
        }
        sb.append("Mascotas: ").append(n).append(" | Altura: ").append(mascotas.alturaIndice())
          .append(" | Mínimo: ").append(mascotas.primeraPorCodigo().getCodigo())
          .append(" | Máximo: ").append(mascotas.ultimaPorCodigo().getCodigo()).append("\n\n");
        sb.append("Preorden : ").append(codigos(mascotas.recorridoPreorden())).append("\n");
        sb.append("Inorden  : ").append(codigos(mascotas.listarOrdenadas())).append("\n");
        sb.append("Postorden: ").append(codigos(mascotas.recorridoPostorden())).append("\n");
        return sb.toString();
    }

    private static String codigos(ListaEnlazadaSimple<Mascota> lista) {
        StringBuilder sb = new StringBuilder();
        for (Mascota m : lista) {
            sb.append(sb.length() == 0 ? "" : " ").append(m.getCodigo());
        }
        return sb.toString();
    }
}
