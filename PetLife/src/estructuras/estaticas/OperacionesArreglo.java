package estructuras.estaticas;

import java.lang.reflect.Array;

/**
 * Operaciones sobre arreglos unidimensionales (sílabo, semanas 3 a 6):
 * copia, comparación y fusión de dos arreglos ordenados.
 */
public final class OperacionesArreglo {

    private OperacionesArreglo() {
    }

    /** Copia manual de los primeros {@code cantidad} elementos de {@code origen}. */
    @SuppressWarnings("unchecked")
    public static <T> T[] copiar(T[] origen, int cantidad) {
        if (cantidad < 0 || cantidad > origen.length) {
            throw new IllegalArgumentException("Cantidad inválida: " + cantidad);
        }
        T[] copia = (T[]) Array.newInstance(origen.getClass().getComponentType(), cantidad);
        for (int i = 0; i < cantidad; i++) {
            copia[i] = origen[i];
        }
        return copia;
    }

    /** Dos arreglos son iguales si tienen la misma longitud y los mismos elementos en el mismo orden. */
    public static <T> boolean sonIguales(T[] a, T[] b) {
        if (a == b) {
            return true;
        }
        if (a == null || b == null || a.length != b.length) {
            return false;
        }
        for (int i = 0; i < a.length; i++) {
            if (a[i] == null ? b[i] != null : !a[i].equals(b[i])) {
                return false;
            }
        }
        return true;
    }

    /** Fusiona dos arreglos ya ordenados en uno nuevo ordenado (recorrido con dos índices). */
    @SuppressWarnings("unchecked")
    public static <T extends Comparable<? super T>> T[] fusionar(T[] a, T[] b) {
        T[] resultado = (T[]) Array.newInstance(a.getClass().getComponentType(), a.length + b.length);
        int i = 0;
        int j = 0;
        int k = 0;
        while (i < a.length && j < b.length) {
            resultado[k++] = a[i].compareTo(b[j]) <= 0 ? a[i++] : b[j++];
        }
        while (i < a.length) {
            resultado[k++] = a[i++];
        }
        while (j < b.length) {
            resultado[k++] = b[j++];
        }
        return resultado;
    }
}
