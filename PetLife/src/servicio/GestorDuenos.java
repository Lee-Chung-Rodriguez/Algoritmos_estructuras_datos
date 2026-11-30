package servicio;

import estructuras.arboles.ArbolAVL;
import estructuras.lineales.ListaEnlazadaSimple;
import excepciones.EntidadDuplicadaException;
import excepciones.NoEncontradoException;
import java.util.Objects;
import modelo.Dueno;

public class GestorDuenos {

    private final ListaEnlazadaSimple<Dueno> duenos = new ListaEnlazadaSimple<>();
    private final ArbolAVL<EntradaDni> indicePorDni = new ArbolAVL<>();
    private int contadorCodigo;

    public void registrar(Dueno dueno) throws EntidadDuplicadaException {
        Objects.requireNonNull(dueno, "El dueño es obligatorio");
        for (Dueno d : duenos) {
            if (d.getDni().equals(dueno.getDni())) {
                throw new EntidadDuplicadaException("Ya existe un dueño con DNI " + dueno.getDni());
            }
            if (d.getCodigoCliente().equals(dueno.getCodigoCliente())) {
                throw new EntidadDuplicadaException(
                        "Ya existe un dueño con código " + dueno.getCodigoCliente());
            }
        }
        duenos.insertarOrdenado(dueno);
        indicePorDni.insertar(new EntradaDni(dueno.getDni(), dueno));
    }

    public Dueno buscarPorDni(String dni) {
        if (dni == null) {
            return null;
        }
        EntradaDni entrada = indicePorDni.buscar(new EntradaDni(dni, null));
        return entrada == null ? null : entrada.dueno;
    }

    public Dueno obtenerPorDni(String dni) throws NoEncontradoException {
        Dueno dueno = buscarPorDni(dni == null ? null : dni.trim());
        if (dueno == null) {
            throw new NoEncontradoException("No existe un dueño con DNI " + dni);
        }
        return dueno;
    }

    public void actualizarContacto(String dni, String telefono, String direccion, String email)
            throws NoEncontradoException {
        Dueno dueno = obtenerPorDni(dni);
        dueno.setEmail(email);
        dueno.setTelefono(telefono);
        dueno.setDireccion(direccion);
    }

    public boolean eliminar(String dni) {
        Dueno dueno = buscarPorDni(dni);
        if (dueno == null) {
            return false;
        }
        if (dueno.cantidadMascotas() > 0) {
            throw new IllegalStateException(
                    "El dueño tiene mascotas registradas; elimínelas primero");
        }
        indicePorDni.eliminar(new EntradaDni(dueno.getDni(), dueno));
        return duenos.eliminar(dueno);
    }

    public ListaEnlazadaSimple<Dueno> listar() {
        return duenos;
    }

    public ListaEnlazadaSimple<Dueno> listarOrdenadosPorApellido() {
        ListaEnlazadaSimple<Dueno> resultado = new ListaEnlazadaSimple<>();
        for (Dueno d : duenos) {
            resultado.insertarFinal(d);
        }
        resultado.ordenar(this::compararPorApellido);
        return resultado;
    }

    private int compararPorApellido(Dueno a, Dueno b) {
        int porApellido = a.getApellidos().compareToIgnoreCase(b.getApellidos());
        return porApellido != 0 ? porApellido : a.getNombres().compareToIgnoreCase(b.getNombres());
    }

    public int cantidad() {
        return duenos.tamanio();
    }

    public String generarCodigo() {
        return String.format("C-%03d", ++contadorCodigo);
    }

    /** Clave de búsqueda del índice AVL: se compara únicamente por DNI. */
    private static final class EntradaDni implements Comparable<EntradaDni> {

        private final String dni;
        private final Dueno dueno;

        private EntradaDni(String dni, Dueno dueno) {
            this.dni = dni;
            this.dueno = dueno;
        }

        @Override
        public int compareTo(EntradaDni otra) {
            return dni.compareTo(otra.dni);
        }
    }
}
