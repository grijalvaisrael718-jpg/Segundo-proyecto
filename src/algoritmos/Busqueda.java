package algoritmos;

import modelo.Paquete;

public class Busqueda {

    public static int lineal(Paquete[] arr, String idBuscado, Telemetria tel) {
        tel.iniciar();
        for (int i = 0; i < arr.length; i++) {
            tel.contarComparacion();
            if (arr[i].getId().equalsIgnoreCase(idBuscado)) {
                tel.detener();
                return i;
            }
        }
        tel.detener();
        return -1;
    }

    public static int binaria(Paquete[] arrOrdenado, String idBuscado, Telemetria tel) {
        tel.iniciar();
        int izquierda = 0;
        int derecha = arrOrdenado.length - 1;

        while (izquierda <= derecha) {
            int medio = izquierda + (derecha - izquierda) / 2;
            tel.contarComparacion();
            int cmp = arrOrdenado[medio].getId().compareToIgnoreCase(idBuscado);

            if (cmp == 0) {
                tel.detener();
                return medio;
            } else if (cmp < 0) {
                izquierda = medio + 1;
            } else {
                derecha = medio - 1;
            }
        }
        tel.detener();
        return -1;
    }

    public static Paquete[] ordenarPorId(Paquete[] original) {
        Paquete[] copia = new Paquete[original.length];
        System.arraycopy(original, 0, copia, 0, original.length);
        if (copia.length > 1) {
            mergeSortId(copia, 0, copia.length - 1);
        }
        return copia;
    }

    private static void mergeSortId(Paquete[] arr, int izq, int der) {
        if (izq < der) {
            int med = izq + (der - izq) / 2;
            mergeSortId(arr, izq, med);
            mergeSortId(arr, med + 1, der);
            mezclar(arr, izq, med, der);
        }
    }

    private static void mezclar(Paquete[] arr, int izq, int med, int der) {
        int n1 = med - izq + 1;
        int n2 = der - med;
        Paquete[] L = new Paquete[n1];
        Paquete[] R = new Paquete[n2];

        System.arraycopy(arr, izq, L, 0, n1);
        System.arraycopy(arr, med + 1, R, 0, n2);

        int i = 0, j = 0, k = izq;
        while (i < n1 && j < n2) {
            if (L[i].getId().compareToIgnoreCase(R[j].getId()) <= 0) {
                arr[k++] = L[i++];
            } else {
                arr[k++] = R[j++];
            }
        }
        while (i < n1) {
            arr[k++] = L[i++];
        }
        while (j < n2) {
            arr[k++] = R[j++];
        }
    }
}
