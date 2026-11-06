package estructuras.arboles;

import estructuras.nodos.NodoArbol;
import java.util.NoSuchElementException;
import java.util.Objects;

public class ABB<T extends Comparable<T>> extends ArbolBinario<T> {

    private boolean modificado;

    public boolean insertar(T dato) {
        Objects.requireNonNull(dato);
        modificado = false;
        raiz = insertar(raiz, dato);
        return modificado;
    }

    protected NodoArbol<T> insertar(NodoArbol<T> nodo, T dato) {
        if (nodo == null) {
            modificado = true;
            return new NodoArbol<>(dato);
        }
        int comparacion = dato.compareTo(nodo.getDato());
        if (comparacion < 0) {
            nodo.setIzquierdo(insertar(nodo.getIzquierdo(), dato));
        } else if (comparacion > 0) {
            nodo.setDerecho(insertar(nodo.getDerecho(), dato));
        }
        return nodo;
    }

    public boolean eliminar(T dato) {
        Objects.requireNonNull(dato);
        modificado = false;
        raiz = eliminar(raiz, dato);
        return modificado;
    }

    protected NodoArbol<T> eliminar(NodoArbol<T> nodo, T dato) {
        if (nodo == null) {
            return null;
        }
        int comparacion = dato.compareTo(nodo.getDato());
        if (comparacion < 0) {
            nodo.setIzquierdo(eliminar(nodo.getIzquierdo(), dato));
        } else if (comparacion > 0) {
            nodo.setDerecho(eliminar(nodo.getDerecho(), dato));
        } else {
            modificado = true;
            if (nodo.getIzquierdo() == null) {
                return nodo.getDerecho();
            }
            if (nodo.getDerecho() == null) {
                return nodo.getIzquierdo();
            }
            NodoArbol<T> sucesor = nodoMinimo(nodo.getDerecho());
            nodo.setDato(sucesor.getDato());
            nodo.setDerecho(eliminar(nodo.getDerecho(), sucesor.getDato()));
        }
        return nodo;
    }

    public T buscar(T dato) {
        NodoArbol<T> actual = raiz;
        while (actual != null) {
            int comparacion = dato.compareTo(actual.getDato());
            if (comparacion == 0) {
                return actual.getDato();
            }
            actual = comparacion < 0 ? actual.getIzquierdo() : actual.getDerecho();
        }
        return null;
    }

    public T minimo() {
        if (raiz == null) {
            throw new NoSuchElementException("El árbol está vacío");
        }
        return nodoMinimo(raiz).getDato();
    }

    public T maximo() {
        if (raiz == null) {
            throw new NoSuchElementException("El árbol está vacío");
        }
        NodoArbol<T> actual = raiz;
        while (actual.getDerecho() != null) {
            actual = actual.getDerecho();
        }
        return actual.getDato();
    }

    private NodoArbol<T> nodoMinimo(NodoArbol<T> nodo) {
        while (nodo.getIzquierdo() != null) {
            nodo = nodo.getIzquierdo();
        }
        return nodo;
    }
}
