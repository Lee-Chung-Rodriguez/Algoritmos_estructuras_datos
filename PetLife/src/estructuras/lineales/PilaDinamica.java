package estructuras.lineales;

import estructuras.nodos.Nodo;
import java.util.NoSuchElementException;
import java.util.Objects;

public class PilaDinamica<T> implements Pila<T> {

    private Nodo<T> cima;
    private int tamanio;

    @Override
    public void push(T dato) {
        Nodo<T> nuevo = new Nodo<>(Objects.requireNonNull(dato));
        nuevo.setSiguiente(cima);
        cima = nuevo;
        tamanio++;
    }

    @Override
    public T pop() {
        T dato = peek();
        cima = cima.getSiguiente();
        tamanio--;
        return dato;
    }

    @Override
    public T peek() {
        if (cima == null) {
            throw new NoSuchElementException("La pila está vacía");
        }
        return cima.getDato();
    }

    @Override
    public boolean estaVacia() {
        return cima == null;
    }

    @Override
    public int tamanio() {
        return tamanio;
    }
}
