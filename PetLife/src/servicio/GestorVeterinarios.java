package servicio;

import estructuras.lineales.ListaCircular;
import excepciones.EntidadDuplicadaException;
import excepciones.NoEncontradoException;
import estructuras.estaticas.OperacionesArreglo;
import java.util.Objects;
import modelo.Veterinario;

public class GestorVeterinarios {

    public static final int MAX_VETERINARIOS = 10;

    private final Veterinario[] lista = new Veterinario[MAX_VETERINARIOS];
    private int cantidad;
    private final ListaCircular<Veterinario> rotacion = new ListaCircular<>();

    public void registrar(Veterinario veterinario) throws EntidadDuplicadaException {
        Objects.requireNonNull(veterinario, "El veterinario es obligatorio");
        if (cantidad == MAX_VETERINARIOS) {
            throw new IllegalStateException(
                    "Se alcanzó el máximo de " + MAX_VETERINARIOS + " veterinarios");
        }
        for (int i = 0; i < cantidad; i++) {
            if (lista[i].getDni().equals(veterinario.getDni())) {
                throw new EntidadDuplicadaException(
                        "Ya existe un veterinario con DNI " + veterinario.getDni());
            }
            if (lista[i].getCodigo().equals(veterinario.getCodigo())) {
                throw new EntidadDuplicadaException(
                        "Ya existe un veterinario con código " + veterinario.getCodigo());
            }
        }
        veterinario.setIndiceAgenda(cantidad);
        lista[cantidad++] = veterinario;
        rotacion.insertarFinal(veterinario);
    }

    public Veterinario buscarPorCodigo(String codigo) {
        for (int i = 0; i < cantidad; i++) {
            if (lista[i].getCodigo().equalsIgnoreCase(codigo)) {
                return lista[i];
            }
        }
        return null;
    }

    public Veterinario obtenerPorCodigo(String codigo) throws NoEncontradoException {
        Veterinario veterinario = buscarPorCodigo(codigo);
        if (veterinario == null) {
            throw new NoEncontradoException("No existe un veterinario con código " + codigo);
        }
        return veterinario;
    }

    public Veterinario obtener(int posicion) {
        if (posicion < 0 || posicion >= cantidad) {
            throw new IndexOutOfBoundsException("Posición inválida: " + posicion);
        }
        return lista[posicion];
    }

    public Veterinario asignarSiguiente() throws NoEncontradoException {
        if (rotacion.estaVacia()) {
            throw new NoEncontradoException("No hay veterinarios registrados");
        }
        return rotacion.siguienteTurno();
    }

    public Veterinario[] listar() {
        return OperacionesArreglo.copiar(lista, cantidad);
    }

    public int cantidad() {
        return cantidad;
    }

    public String generarCodigo() {
        return String.format("V-%02d", cantidad + 1);
    }
}
