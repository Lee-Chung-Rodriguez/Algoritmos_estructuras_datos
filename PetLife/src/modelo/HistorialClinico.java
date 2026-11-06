package modelo;

import estructuras.arboles.ABB;
import estructuras.lineales.ListaEnlazadaSimple;
import java.time.LocalDate;

public class HistorialClinico {

    private final ABB<RegistroClinico> registros = new ABB<>();

    public void agregarRegistro(RegistroClinico registro) {
        Validacion.obligatorio(registro, "El registro");
        if (!registros.insertar(registro)) {
            throw new IllegalArgumentException(
                    "Ya existe el registro " + registro.getIdRegistro() + " en esa fecha");
        }
    }

    public boolean eliminarRegistro(RegistroClinico registro) {
        return registros.eliminar(registro);
    }

    public ListaEnlazadaSimple<RegistroClinico> buscarPorFecha(LocalDate fecha) {
        ListaEnlazadaSimple<RegistroClinico> resultado = new ListaEnlazadaSimple<>();
        registros.inorden(r -> {
            if (r.getFecha().equals(fecha)) {
                resultado.insertarFinal(r);
            }
        });
        return resultado;
    }

    public ListaEnlazadaSimple<RegistroClinico> listarCronologico() {
        ListaEnlazadaSimple<RegistroClinico> resultado = new ListaEnlazadaSimple<>();
        registros.inorden(resultado::insertarFinal);
        return resultado;
    }

    public RegistroClinico ultimoRegistro() {
        return registros.estaVacio() ? null : registros.maximo();
    }

    public int totalRegistros() {
        return registros.contarNodos();
    }
}
