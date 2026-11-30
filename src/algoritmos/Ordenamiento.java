package algoritmos;

import modelo.Paquete;

public class Ordenamiento {

    public static Paquete[] quicksortPorPrioridad(Paquete[] original, Telemetria tel) {
        Paquete[] copia = clonar(original);
        tel.iniciar();
        if (copia.length > 1) {
            quicksort(copia, 0, copia.length - 1, tel);
        }
        tel.detener();
        return copia;
    }

    private static void quicksort(Paquete[] arr, int bajo, int alto, Telemetria tel) {
        if (bajo < alto) {
            int p = particionar(arr, bajo, alto, tel);
            quicksort(arr, bajo, p - 1, tel);
            quicksort(arr, p + 1, alto, tel);
        }
    }

    private static int particionar(Paquete[] arr, int bajo, int alto, Telemetria tel) {
        Paquete pivote = arr[alto];
        int i = bajo - 1;

        for (int j = bajo; j < alto; j++) {
            tel.contarComparacion();
            if (arr[j].getPrioridad() < pivote.getPrioridad()
                    || (arr[j].getPrioridad() == pivote.getPrioridad()
                    && arr[j].getEntregaEstimada() <= pivote.getEntregaEstimada())) {
                i++;
                intercambiar(arr, i, j, tel);
            }
        }
        intercambiar(arr, i + 1, alto, tel);
        return i + 1;
    }

    public static Paquete[] shellsortPorTiempo(Paquete[] original, Telemetria tel) {
        Paquete[] copia = clonar(original);
        int n = copia.length;
        tel.iniciar();

        for (int brecha = n / 2; brecha > 0; brecha /= 2) {
            for (int i = brecha; i < n; i++) {
                Paquete temp = copia[i];
                int j = i;
                while (j >= brecha) {
                    tel.contarComparacion();
                    if (copia[j - brecha].getEntregaEstimada() > temp.getEntregaEstimada()) {
                        copia[j] = copia[j - brecha];
                        tel.contarIntercambio();
                        j -= brecha;
                    } else {
                        break;
                    }
                }
                copia[j] = temp;
            }
        }
        tel.detener();
        return copia;
    }

    public static Paquete[] shellsortPorPeso(Paquete[] original, Telemetria tel) {
        Paquete[] copia = clonar(original);
        int n = copia.length;
        tel.iniciar();

        for (int brecha = n / 2; brecha > 0; brecha /= 2) {
            for (int i = brecha; i < n; i++) {
                Paquete temp = copia[i];
                int j = i;
                while (j >= brecha) {
                    tel.contarComparacion();
                    if (copia[j - brecha].getPeso() > temp.getPeso()) {
                        copia[j] = copia[j - brecha];
                        tel.contarIntercambio();
                        j -= brecha;
                    } else {
                        break;
                    }
                }
                copia[j] = temp;
            }
        }
        tel.detener();
        return copia;
    }

    private static void intercambiar(Paquete[] arr, int i, int j, Telemetria tel) {
        if (i != j) {
            Paquete aux = arr[i];
            arr[i] = arr[j];
            arr[j] = aux;
            tel.contarIntercambio();
        }
    }

    private static Paquete[] clonar(Paquete[] original) {
        Paquete[] copia = new Paquete[original.length];
        System.arraycopy(original, 0, copia, 0, original.length);
        return copia;
    }
}
