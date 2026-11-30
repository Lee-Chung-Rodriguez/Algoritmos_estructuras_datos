package estructuras.arboles;

import estructuras.lineales.ColaDinamica;
import estructuras.lineales.ListaDoble;
import java.util.Objects;
import java.util.function.BiConsumer;

/**
 * Árbol general (cada nodo puede tener cualquier cantidad de hijos).
 * Sílabo, semana 13: árboles generales, terminología y recorridos.
 */
public class ArbolGeneral<T> {

    public static final class Nodo<T> {

        private final T dato;
        private final ListaDoble<Nodo<T>> hijos = new ListaDoble<>();

        private Nodo(T dato) {
            this.dato = dato;
        }

        public T getDato() {
            return dato;
        }

        public int grado() {
            return hijos.tamanio();
        }
    }

    private final Nodo<T> raiz;
    private int cantidad = 1;

    public ArbolGeneral(T datoRaiz) {
        this.raiz = new Nodo<>(Objects.requireNonNull(datoRaiz));
    }

    public Nodo<T> getRaiz() {
        return raiz;
    }

    public Nodo<T> agregarHijo(Nodo<T> padre, T dato) {
        Nodo<T> nuevo = new Nodo<>(Objects.requireNonNull(dato));
        padre.hijos.insertarFinal(nuevo);
        cantidad++;
        return nuevo;
    }

    /** Devuelve el hijo directo de {@code padre} cuyo dato es igual a {@code dato}, o null. */
    public Nodo<T> buscarHijo(Nodo<T> padre, T dato) {
        for (Nodo<T> h : padre.hijos) {
            if (h.dato.equals(dato)) {
                return h;
            }
        }
        return null;
    }

    public int contarNodos() {
        return cantidad;
    }

    public int altura() {
        return altura(raiz);
    }

    private int altura(Nodo<T> nodo) {
        int max = 0;
        for (Nodo<T> h : nodo.hijos) {
            max = Math.max(max, altura(h));
        }
        return 1 + max;
    }

    /** Recorrido en profundidad (preorden): visita el nodo y luego cada subárbol. El nivel de la raíz es 0. */
    public void recorrerProfundidad(BiConsumer<T, Integer> accion) {
        profundidad(raiz, 0, accion);
    }

    private void profundidad(Nodo<T> nodo, int nivel, BiConsumer<T, Integer> accion) {
        accion.accept(nodo.dato, nivel);
        for (Nodo<T> h : nodo.hijos) {
            profundidad(h, nivel + 1, accion);
        }
    }

    /** Recorrido en anchura (por niveles) usando una cola. */
    public void recorrerAnchura(BiConsumer<T, Integer> accion) {
        ColaDinamica<Nodo<T>> cola = new ColaDinamica<>();
        ColaDinamica<Integer> niveles = new ColaDinamica<>();
        cola.enqueue(raiz);
        niveles.enqueue(0);
        while (!cola.estaVacia()) {
            Nodo<T> actual = cola.dequeue();
            int nivel = niveles.dequeue();
            accion.accept(actual.dato, nivel);
            for (Nodo<T> h : actual.hijos) {
                cola.enqueue(h);
                niveles.enqueue(nivel + 1);
            }
        }
    }
}
