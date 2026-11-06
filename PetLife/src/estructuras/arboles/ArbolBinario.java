package estructuras.arboles;

import estructuras.nodos.NodoArbol;
import java.util.function.Consumer;


public class ArbolBinario<T> {

    protected NodoArbol<T> raiz;

    public boolean estaVacio() {
        return raiz == null;
    }

    public int altura() {
        return altura(raiz);
    }

    private int altura(NodoArbol<T> nodo) {
        if (nodo == null) {
            return 0;
        }
        return 1 + Math.max(altura(nodo.getIzquierdo()), altura(nodo.getDerecho()));
    }

    public int contarNodos() {
        return contarNodos(raiz);
    }

    private int contarNodos(NodoArbol<T> nodo) {
        if (nodo == null) {
            return 0;
        }
        return 1 + contarNodos(nodo.getIzquierdo()) + contarNodos(nodo.getDerecho());
    }


    public void preorden(Consumer<T> accion) {
        preorden(raiz, accion);
    }

    private void preorden(NodoArbol<T> nodo, Consumer<T> accion) {
        if (nodo == null) {
            return;
        }
        accion.accept(nodo.getDato());
        preorden(nodo.getIzquierdo(), accion);
        preorden(nodo.getDerecho(), accion);
    }

    public void inorden(Consumer<T> accion) {
        inorden(raiz, accion);
    }

    private void inorden(NodoArbol<T> nodo, Consumer<T> accion) {
        if (nodo == null) {
            return;
        }
        inorden(nodo.getIzquierdo(), accion);
        accion.accept(nodo.getDato());
        inorden(nodo.getDerecho(), accion);
    }

    public void postorden(Consumer<T> accion) {
        postorden(raiz, accion);
    }

    private void postorden(NodoArbol<T> nodo, Consumer<T> accion) {
        if (nodo == null) {
            return;
        }
        postorden(nodo.getIzquierdo(), accion);
        postorden(nodo.getDerecho(), accion);
        accion.accept(nodo.getDato());
    }
}
