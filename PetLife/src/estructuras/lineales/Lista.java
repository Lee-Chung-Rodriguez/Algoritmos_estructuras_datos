package estructuras.lineales;

import java.util.function.Consumer;

/**
 * TAD Lista (secuencia de elementos recorrible).
 *
 * <p>Especificación formal. Sea L una lista y e un elemento no nulo:
 * <ul>
 *   <li>insertarInicio(L, e) / insertarFinal(L, e): Post: e pertenece a L y tamanio aumenta en 1.</li>
 *   <li>eliminar(L, e): Post: si e estaba en L, se quita una ocurrencia, tamanio disminuye en 1
 *       y devuelve verdadero; si no, L no cambia y devuelve falso.</li>
 *   <li>buscar(L, e): devuelve el elemento almacenado equivalente a e, o null si no existe.</li>
 *   <li>estaVacia(L): devuelve verdadero si y solo si tamanio(L) = 0.</li>
 * </ul>
 */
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
