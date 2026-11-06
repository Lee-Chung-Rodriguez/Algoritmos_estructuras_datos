package estructuras.arboles;

import estructuras.nodos.NodoArbol;


public class ArbolAVL<T extends Comparable<T>> extends ABB<T> {

    @Override
    protected NodoArbol<T> insertar(NodoArbol<T> nodo, T dato) {
        return balancear(super.insertar(nodo, dato));
    }

    @Override
    protected NodoArbol<T> eliminar(NodoArbol<T> nodo, T dato) {
        return balancear(super.eliminar(nodo, dato));
    }

    private int altura(NodoArbol<T> nodo) {
        return nodo == null ? 0 : nodo.getAltura();
    }

    private void actualizarAltura(NodoArbol<T> nodo) {
        nodo.setAltura(1 + Math.max(altura(nodo.getIzquierdo()), altura(nodo.getDerecho())));
    }

    private int factorBalance(NodoArbol<T> nodo) {
        return nodo == null ? 0 : altura(nodo.getIzquierdo()) - altura(nodo.getDerecho());
    }

    private NodoArbol<T> rotarDerecha(NodoArbol<T> y) {
        NodoArbol<T> x = y.getIzquierdo();
        y.setIzquierdo(x.getDerecho());
        x.setDerecho(y);
        actualizarAltura(y);
        actualizarAltura(x);
        return x;
    }

    private NodoArbol<T> rotarIzquierda(NodoArbol<T> x) {
        NodoArbol<T> y = x.getDerecho();
        x.setDerecho(y.getIzquierdo());
        y.setIzquierdo(x);
        actualizarAltura(x);
        actualizarAltura(y);
        return y;
    }

    private NodoArbol<T> balancear(NodoArbol<T> nodo) {
        if (nodo == null) {
            return null;
        }
        actualizarAltura(nodo);
        int balance = factorBalance(nodo);

        if (balance > 1) {                                   
            if (factorBalance(nodo.getIzquierdo()) < 0) {   
                nodo.setIzquierdo(rotarIzquierda(nodo.getIzquierdo()));
            }
            return rotarDerecha(nodo);
        }
        if (balance < -1) {                                  
            if (factorBalance(nodo.getDerecho()) > 0) {      
                nodo.setDerecho(rotarDerecha(nodo.getDerecho()));
            }
            return rotarIzquierda(nodo);
        }
        return nodo;
    }
}
