package estructuras.lineales;

import estructuras.nodos.Nodo;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

public class ListaCircular<T> implements Lista<T> {

    private Nodo<T> ultimo;
    private int tamanio;

    @Override
    public void insertarInicio(T dato) {
        Nodo<T> nuevo = new Nodo<>(Objects.requireNonNull(dato));
        if (ultimo == null) {
            nuevo.setSiguiente(nuevo);
            ultimo = nuevo;
        } else {
            nuevo.setSiguiente(ultimo.getSiguiente());
            ultimo.setSiguiente(nuevo);
        }
        tamanio++;
    }

    @Override
    public void insertarFinal(T dato) {
        insertarInicio(dato);
        ultimo = ultimo.getSiguiente();
    }

    @Override
    public boolean eliminar(T dato) {
        if (ultimo == null) {
            return false;
        }
        Nodo<T> anterior = ultimo;
        Nodo<T> actual = ultimo.getSiguiente();
        for (int i = 0; i < tamanio; i++) {
            if (actual.getDato().equals(dato)) {
                if (tamanio == 1) {
                    ultimo = null;
                } else {
                    anterior.setSiguiente(actual.getSiguiente());
                    if (actual == ultimo) {
                        ultimo = anterior;
                    }
                }
                tamanio--;
                return true;
            }
            anterior = actual;
            actual = actual.getSiguiente();
        }
        return false;
    }

    @Override
    public T buscar(T dato) {
        if (ultimo == null) {
            return null;
        }
        Nodo<T> actual = ultimo.getSiguiente();
        for (int i = 0; i < tamanio; i++) {
            if (actual.getDato().equals(dato)) {
                return actual.getDato();
            }
            actual = actual.getSiguiente();
        }
        return null;
    }

    public T siguienteTurno() {
        if (ultimo == null) {
            throw new NoSuchElementException("La lista circular está vacía");
        }
        ultimo = ultimo.getSiguiente();
        return ultimo.getDato();
    }

    @Override
    public int tamanio() {
        return tamanio;
    }

    @Override
    public boolean estaVacia() {
        return tamanio == 0;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            private Nodo<T> actual = ultimo == null ? null : ultimo.getSiguiente();
            private int recorridos = 0;

            @Override
            public boolean hasNext() {
                return recorridos < tamanio;
            }

            @Override
            public T next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                T dato = actual.getDato();
                actual = actual.getSiguiente();
                recorridos++;
                return dato;
            }
        };
    }
}
