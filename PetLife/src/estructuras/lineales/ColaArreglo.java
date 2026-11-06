package estructuras.lineales;

import java.util.NoSuchElementException;
import java.util.Objects;


public class ColaArreglo<T> implements Cola<T> {

    private final T[] datos;
    private int frente = 0;
    private int fin = 0;
    private int cantidad = 0;

    @SuppressWarnings("unchecked")
    public ColaArreglo(int capacidad) {
        if (capacidad <= 0) {
            throw new IllegalArgumentException("La capacidad debe ser mayor que 0");
        }
        this.datos = (T[]) new Object[capacidad];
    }

    @Override
    public void enqueue(T dato) {
        if (estaLlena()) {
            throw new IllegalStateException("La cola está llena");
        }
        datos[fin] = Objects.requireNonNull(dato);
        fin = (fin + 1) % datos.length;
        cantidad++;
    }

    @Override
    public T dequeue() {
        T dato = peek();
        datos[frente] = null;
        frente = (frente + 1) % datos.length;
        cantidad--;
        return dato;
    }

    @Override
    public T peek() {
        if (estaVacia()) {
            throw new NoSuchElementException("La cola está vacía");
        }
        return datos[frente];
    }

    @Override
    public boolean estaVacia() {
        return cantidad == 0;
    }

    public boolean estaLlena() {
        return cantidad == datos.length;
    }

    @Override
    public int tamanio() {
        return cantidad;
    }
}
