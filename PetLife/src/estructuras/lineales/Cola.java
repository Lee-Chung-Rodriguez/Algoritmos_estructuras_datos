package estructuras.lineales;

/**
 * TAD Cola (FIFO).
 *
 * <p>Especificación formal. Sea C una cola y e un elemento:
 * <ul>
 *   <li>enqueue(C, e): modifica C. Post: e queda al final y tamanio aumenta en 1.</li>
 *   <li>dequeue(C): Pre: C no vacía. Post: devuelve el elemento del frente y tamanio disminuye en 1.</li>
 *   <li>peek(C): Pre: C no vacía. Post: devuelve el frente sin modificar C.</li>
 *   <li>estaVacia(C): devuelve verdadero si y solo si tamanio(C) = 0.</li>
 * </ul>
 * Invariante: los elementos salen en el mismo orden en que entraron.
 */
public interface Cola<T> {

    void enqueue(T dato);

    T dequeue();

    T peek();

    boolean estaVacia();

    int tamanio();
}
