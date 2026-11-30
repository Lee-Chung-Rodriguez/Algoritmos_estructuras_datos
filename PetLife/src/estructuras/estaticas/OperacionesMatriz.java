package estructuras.estaticas;

import java.lang.reflect.Array;

/** Operaciones sobre arreglos bidimensionales (sílabo, semanas 7 y 8). */
public final class OperacionesMatriz {

    private OperacionesMatriz() {
    }

    /** Devuelve la transpuesta: el elemento [i][j] pasa a la posición [j][i]. */
    @SuppressWarnings("unchecked")
    public static <T> T[][] transponer(T[][] matriz, Class<T> tipo) {
        int filas = matriz.length;
        int columnas = filas == 0 ? 0 : matriz[0].length;
        T[][] resultado = (T[][]) Array.newInstance(tipo, columnas, filas);
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                resultado[j][i] = matriz[i][j];
            }
        }
        return resultado;
    }
}
