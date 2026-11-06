package estructuras.lineales;

import java.util.NoSuchElementException;
import java.util.Objects;

public class PilaArreglo<T> implements Pila<T> {

    private final T[] datos;
    private int tope = -1;

    @SuppressWarnings("unchecked")
    public PilaArreglo(int capacidad) {
        if (capacidad <= 0) {
            throw new IllegalArgumentException("La capacidad debe ser mayor que 0");
        }
        this.datos = (T[]) new Object[capacidad];
    }

    @Override
    public void push(T dato) {
        if (estaLlena()) {
            throw new IllegalStateException("La pila está llena");
        }
        datos[++tope] = Objects.requireNonNull(dato);
    }

    @Override
    public T pop() {
        T dato = peek();
        datos[tope--] = null;
        return dato;
    }

    @Override
    public T peek() {
        if (estaVacia()) {
            throw new NoSuchElementException("La pila está vacía");
        }
        return datos[tope];
    }

    @Override
    public boolean estaVacia() {
        return tope == -1;
    }

    public boolean estaLlena() {
        return tope == datos.length - 1;
    }

    @Override
    public int tamanio() {
        return tope + 1;
    }
}
