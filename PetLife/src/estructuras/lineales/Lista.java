package estructuras.lineales;

import java.util.function.Consumer;

public interface Lista<T> extends Iterable<T> {

    void insertarInicio(T dato);

    void insertarFinal(T dato);

    boolean eliminar(T dato);

    T buscar(T dato);

    int tamanio();

    boolean estaVacia();

    default void recorrer(Consumer<T> accion) {
        forEach(accion);
    }
}
