package servicio;

import estructuras.arboles.ArbolAVL;
import estructuras.lineales.ListaEnlazadaSimple;
import excepciones.EntidadDuplicadaException;
import excepciones.NoEncontradoException;
import java.time.LocalDate;
import java.util.Objects;
import modelo.Dueno;
import modelo.Especie;
import modelo.Mascota;

public class GestorMascotas {

    private final ArbolAVL<Mascota> indice = new ArbolAVL<>();
    private final GestorDuenos duenos;
    private int contadorCodigo;

    public GestorMascotas(GestorDuenos duenos) {
        this.duenos = Objects.requireNonNull(duenos);
    }

    public void registrar(Dueno dueno, Mascota mascota) throws EntidadDuplicadaException {
        Objects.requireNonNull(dueno, "El dueño es obligatorio");
        Objects.requireNonNull(mascota, "La mascota es obligatoria");
        if (indice.buscar(mascota) != null) {
            throw new EntidadDuplicadaException(
                    "Ya existe una mascota con código " + mascota.getCodigo());
        }
        dueno.agregarMascota(mascota);
        indice.insertar(mascota);
    }

    public Mascota buscarPorCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }
        return indice.buscar(clave(codigo.trim().toUpperCase()));
    }

    public Mascota obtenerPorCodigo(String codigo) throws NoEncontradoException {
        Mascota mascota = buscarPorCodigo(codigo);
        if (mascota == null) {
            throw new NoEncontradoException("No existe una mascota con código " + codigo);
        }
        return mascota;
    }

    public ListaEnlazadaSimple<Mascota> buscarPorDniDueno(String dni) {
        Dueno dueno = duenos.buscarPorDni(dni);
        return dueno == null ? new ListaEnlazadaSimple<>() : dueno.getMascotas();
    }

    public boolean eliminar(String codigo) {
        Mascota mascota = buscarPorCodigo(codigo);
        if (mascota == null) {
            return false;
        }
        mascota.getDueno().eliminarMascota(mascota.getCodigo());
        indice.eliminar(mascota);
        return true;
    }

    public ListaEnlazadaSimple<Mascota> listarOrdenadas() {
        ListaEnlazadaSimple<Mascota> resultado = new ListaEnlazadaSimple<>();
        indice.inorden(resultado::insertarFinal);
        return resultado;
    }

    public ListaEnlazadaSimple<Mascota> recorridoPreorden() {
        ListaEnlazadaSimple<Mascota> resultado = new ListaEnlazadaSimple<>();
        indice.preorden(resultado::insertarFinal);
        return resultado;
    }

    public ListaEnlazadaSimple<Mascota> recorridoPostorden() {
        ListaEnlazadaSimple<Mascota> resultado = new ListaEnlazadaSimple<>();
        indice.postorden(resultado::insertarFinal);
        return resultado;
    }

    public int alturaIndice() {
        return indice.altura();
    }

    public Mascota primeraPorCodigo() {
        return indice.estaVacio() ? null : indice.minimo();
    }

    public Mascota ultimaPorCodigo() {
        return indice.estaVacio() ? null : indice.maximo();
    }

    public int cantidad() {
        return indice.contarNodos();
    }

    public String generarCodigo() {
        return String.format("M-%03d", ++contadorCodigo);
    }

    private static Mascota clave(String codigo) {
        return new Mascota(codigo, "clave", Especie.OTRO, "", 'M', LocalDate.now(), 1);
    }
}
