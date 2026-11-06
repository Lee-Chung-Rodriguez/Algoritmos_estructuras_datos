package estructuras.lineales;

import estructuras.nodos.Nodo;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

public class ColaDinamica<T> implements Cola<T>, Iterable<T> {

    private Nodo<T> frente;
    private Nodo<T> fin;
    private int tamanio;

    @Override
    public void enqueue(T dato) {
        Nodo<T> nuevo = new Nodo<>(Objects.requireNonNull(dato));
        if (fin == null) {
            frente = nuevo;
        } else {
            fin.setSiguiente(nuevo);
        }
        fin = nuevo;
        tamanio++;
    }

    @Override
    public T dequeue() {
        T dato = peek();
        frente = frente.getSiguiente();
        if (frente == null) {
            fin = null;
        }
        tamanio--;
        return dato;
    }

    @Override
    public T peek() {
        if (frente == null) {
            throw new NoSuchElementException("La cola está vacía");
        }
        return frente.getDato();
    }

    @Override
    public boolean estaVacia() {
        return frente == null;
    }

    @Override
    public int tamanio() {
        return tamanio;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            private Nodo<T> actual = frente;

            @Override
            public boolean hasNext() {
                return actual != null;
            }

            @Override
            public T next() {
                if (actual == null) {
                    throw new NoSuchElementException();
                }
                T dato = actual.getDato();
                actual = actual.getSiguiente();
                return dato;
            }
        };
    }
}
