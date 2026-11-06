package estructuras.lineales;

import estructuras.nodos.NodoDoble;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.Consumer;


public class ListaDoble<T> implements Lista<T> {

    private NodoDoble<T> cabeza;
    private NodoDoble<T> cola;
    private int tamanio;

    @Override
    public void insertarInicio(T dato) {
        NodoDoble<T> nuevo = new NodoDoble<>(Objects.requireNonNull(dato));
        nuevo.setSiguiente(cabeza);
        if (cabeza != null) {
            cabeza.setAnterior(nuevo);
        } else {
            cola = nuevo;
        }
        cabeza = nuevo;
        tamanio++;
    }

    @Override
    public void insertarFinal(T dato) {
        NodoDoble<T> nuevo = new NodoDoble<>(Objects.requireNonNull(dato));
        nuevo.setAnterior(cola);
        if (cola != null) {
            cola.setSiguiente(nuevo);
        } else {
            cabeza = nuevo;
        }
        cola = nuevo;
        tamanio++;
    }

    @Override
    public boolean eliminar(T dato) {
        NodoDoble<T> actual = localizar(dato);
        if (actual == null) {
            return false;
        }
        NodoDoble<T> anterior = actual.getAnterior();
        NodoDoble<T> siguiente = actual.getSiguiente();
        if (anterior == null) {
            cabeza = siguiente;
        } else {
            anterior.setSiguiente(siguiente);
        }
        if (siguiente == null) {
            cola = anterior;
        } else {
            siguiente.setAnterior(anterior);
        }
        tamanio--;
        return true;
    }

    @Override
    public T buscar(T dato) {
        NodoDoble<T> nodo = localizar(dato);
        return nodo == null ? null : nodo.getDato();
    }

    private NodoDoble<T> localizar(T dato) {
        for (NodoDoble<T> actual = cabeza; actual != null; actual = actual.getSiguiente()) {
            if (actual.getDato().equals(dato)) {
                return actual;
            }
        }
        return null;
    }

    public void recorrerAdelante(Consumer<T> accion) {
        for (NodoDoble<T> actual = cabeza; actual != null; actual = actual.getSiguiente()) {
            accion.accept(actual.getDato());
        }
    }

    public void recorrerAtras(Consumer<T> accion) {
        for (NodoDoble<T> actual = cola; actual != null; actual = actual.getAnterior()) {
            accion.accept(actual.getDato());
        }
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
            private NodoDoble<T> actual = cabeza;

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
