package estructuras.lineales;

/**
 * TAD Pila (LIFO).
 *
 * <p>Especificación formal. Sea P una pila y e un elemento:
 * <ul>
 *   <li>push(P, e): modifica P. Post: tope(P) = e y tamanio(P) = tamanio(P_antes) + 1.</li>
 *   <li>pop(P): Pre: P no vacía. Post: devuelve el tope anterior y tamanio disminuye en 1.</li>
 *   <li>peek(P): Pre: P no vacía. Post: devuelve el tope sin modificar P.</li>
 *   <li>estaVacia(P): devuelve verdadero si y solo si tamanio(P) = 0.</li>
 * </ul>
 * Invariante: pop(push(P, e)) devuelve e y deja P como estaba.
 */
public interface Pila<T> {

    void push(T dato);

    T pop();

    T peek();

    boolean estaVacia();

    int tamanio();
}
