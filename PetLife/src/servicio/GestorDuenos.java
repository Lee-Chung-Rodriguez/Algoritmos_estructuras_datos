package servicio;

import estructuras.lineales.ListaEnlazadaSimple;
import excepciones.EntidadDuplicadaException;
import excepciones.NoEncontradoException;
import java.util.Objects;
import modelo.Dueno;

public class GestorDuenos {

    private final ListaEnlazadaSimple<Dueno> duenos = new ListaEnlazadaSimple<>();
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
    }

    public Dueno buscarPorDni(String dni) {
        for (Dueno d : duenos) {
            if (d.getDni().equals(dni)) {
                return d;
            }
        }
        return null;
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
        return duenos.eliminar(dueno);
    }

    public ListaEnlazadaSimple<Dueno> listar() {
        return duenos;
    }

    public ListaEnlazadaSimple<Dueno> listarOrdenadosPorApellido() {
        Dueno[] arreglo = new Dueno[duenos.tamanio()];
        int n = 0;
        for (Dueno d : duenos) {
            arreglo[n++] = d;
        }
        for (int i = 1; i < n; i++) {
            Dueno actual = arreglo[i];
            int j = i - 1;
            while (j >= 0 && compararPorApellido(arreglo[j], actual) > 0) {
                arreglo[j + 1] = arreglo[j];
                j--;
            }
            arreglo[j + 1] = actual;
        }
        ListaEnlazadaSimple<Dueno> resultado = new ListaEnlazadaSimple<>();
        for (Dueno d : arreglo) {
            resultado.insertarFinal(d);
        }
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
}
