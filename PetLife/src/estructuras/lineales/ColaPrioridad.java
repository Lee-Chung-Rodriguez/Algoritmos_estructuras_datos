package estructuras.lineales;

import java.util.NoSuchElementException;

public class ColaPrioridad<T extends Comparable<T>> implements Cola<T> {

    private final ColaDinamica<T>[] niveles;

    public ColaPrioridad() {
        this(3);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public ColaPrioridad(int cantidadNiveles) {
        if (cantidadNiveles <= 0) {
            throw new IllegalArgumentException("Debe haber al menos un nivel");
        }
        niveles = new ColaDinamica[cantidadNiveles];
        for (int i = 0; i < cantidadNiveles; i++) {
            niveles[i] = new ColaDinamica<>();
        }
    }

    public void enqueue(T dato, int nivel) {
        if (nivel < 0 || nivel >= niveles.length) {
            throw new IllegalArgumentException("Nivel de prioridad inválido: " + nivel);
        }
        niveles[nivel].enqueue(dato);
    }

    @Override
    public void enqueue(T dato) {
        enqueue(dato, niveles.length - 1);
    }

    @Override
    public T dequeue() {
        for (ColaDinamica<T> nivel : niveles) {
            if (!nivel.estaVacia()) {
                return nivel.dequeue();
            }
        }
        throw new NoSuchElementException("La cola está vacía");
    }

    @Override
    public T peek() {
        for (ColaDinamica<T> nivel : niveles) {
            if (!nivel.estaVacia()) {
                return nivel.peek();
            }
        }
        throw new NoSuchElementException("La cola está vacía");
    }

    @Override
    public boolean estaVacia() {
        return tamanio() == 0;
    }

    @Override
    public int tamanio() {
        int total = 0;
        for (ColaDinamica<T> nivel : niveles) {
            total += nivel.tamanio();
        }
        return total;
    }

    public ListaEnlazadaSimple<T> listarPorPrioridad() {
        ListaEnlazadaSimple<T> resultado = new ListaEnlazadaSimple<>();
        for (ColaDinamica<T> nivel : niveles) {
            for (T dato : nivel) {
                resultado.insertarFinal(dato);
            }
        }
        return resultado;
    }
}
