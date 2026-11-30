package estructuras.lineales;

import estructuras.nodos.Nodo;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

public class ListaEnlazadaSimple<T extends Comparable<T>> implements Lista<T> {

    private Nodo<T> cabeza;
    private Nodo<T> cola;
    private int tamanio;

    @Override
    public void insertarInicio(T dato) {
        Nodo<T> nuevo = new Nodo<>(Objects.requireNonNull(dato));
        nuevo.setSiguiente(cabeza);
        cabeza = nuevo;
        if (cola == null) {
            cola = nuevo;
        }
        tamanio++;
    }

    @Override
    public void insertarFinal(T dato) {
        Nodo<T> nuevo = new Nodo<>(Objects.requireNonNull(dato));
        if (cabeza == null) {
            cabeza = nuevo;
        } else {
            cola.setSiguiente(nuevo);
        }
        cola = nuevo;
        tamanio++;
    }

    public void insertarOrdenado(T dato) {
        Objects.requireNonNull(dato);
        if (cabeza == null || dato.compareTo(cabeza.getDato()) < 0) {
            insertarInicio(dato);
            return;
        }
        Nodo<T> actual = cabeza;
        while (actual.getSiguiente() != null
                && actual.getSiguiente().getDato().compareTo(dato) <= 0) {
            actual = actual.getSiguiente();
        }
        if (actual == cola) {
            insertarFinal(dato);
            return;
        }
        Nodo<T> nuevo = new Nodo<>(dato);
        nuevo.setSiguiente(actual.getSiguiente());
        actual.setSiguiente(nuevo);
        tamanio++;
    }

    @Override
    public boolean eliminar(T dato) {
        Nodo<T> anterior = null;
        Nodo<T> actual = cabeza;
        while (actual != null && actual.getDato().compareTo(dato) != 0) {
            anterior = actual;
            actual = actual.getSiguiente();
        }
        if (actual == null) {
            return false;
        }
        if (anterior == null) {
            cabeza = actual.getSiguiente();
        } else {
            anterior.setSiguiente(actual.getSiguiente());
        }
        if (actual == cola) {
            cola = anterior;
        }
        tamanio--;
        return true;
    }

    @Override
    public T buscar(T dato) {
        for (Nodo<T> actual = cabeza; actual != null; actual = actual.getSiguiente()) {
            if (actual.getDato().compareTo(dato) == 0) {
                return actual.getDato();
            }
        }
        return null;
    }

    public T obtener(int i) {
        if (i < 0 || i >= tamanio) {
            throw new IndexOutOfBoundsException("Índice " + i + ", tamaño " + tamanio);
        }
        Nodo<T> actual = cabeza;
        for (int k = 0; k < i; k++) {
            actual = actual.getSiguiente();
        }
        return actual.getDato();
    }

    public void ordenar() {
        ordenar(Comparator.<T>naturalOrder());
    }

    /** Ordenamiento por inserción (estable) con el criterio indicado. */
    public void ordenar(Comparator<? super T> criterio) {
        Nodo<T> ordenada = null;
        Nodo<T> actual = cabeza;
        while (actual != null) {
            Nodo<T> siguiente = actual.getSiguiente();
            if (ordenada == null || criterio.compare(actual.getDato(), ordenada.getDato()) < 0) {
                actual.setSiguiente(ordenada);
                ordenada = actual;
            } else {
                Nodo<T> p = ordenada;
                while (p.getSiguiente() != null
                        && criterio.compare(p.getSiguiente().getDato(), actual.getDato()) <= 0) {
                    p = p.getSiguiente();
                }
                actual.setSiguiente(p.getSiguiente());
                p.setSiguiente(actual);
            }
            actual = siguiente;
        }
        cabeza = ordenada;
        cola = cabeza;
        while (cola != null && cola.getSiguiente() != null) {
            cola = cola.getSiguiente();
        }
    }

    public void invertir() {
        Nodo<T> anterior = null;
        Nodo<T> actual = cabeza;
        cola = cabeza;
        while (actual != null) {
            Nodo<T> siguiente = actual.getSiguiente();
            actual.setSiguiente(anterior);
            anterior = actual;
            actual = siguiente;
        }
        cabeza = anterior;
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
            private Nodo<T> actual = cabeza;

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
