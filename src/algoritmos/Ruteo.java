package algoritmos;

import estructuras.Grafo;
import modelo.Enlace;
import modelo.Nodo;
import modelo.Paquete;

public class Ruteo {

    public static class ResultadoRuta {

        public String camino;
        public double costoTotal;
        public double tiempoTotalMin;

        public ResultadoRuta(String camino, double costoTotal, double tiempoTotalMin) {
            this.camino = camino;
            this.costoTotal = costoTotal;
            this.tiempoTotalMin = tiempoTotalMin;
        }
    }

    public static ResultadoRuta calcularDijkstra(Grafo grafo, String origen, String destino, double pesoCargaKg) {
        int n = grafo.getTotalCentros();
        int idxOrigen = grafo.getIndiceCentro(origen);
        int idxDestino = grafo.getIndiceCentro(destino);

        if (idxOrigen == -1 || idxDestino == -1) {
            return new ResultadoRuta("Almacen origen o destino no valido", Double.POSITIVE_INFINITY, 0);
        }

        double[] costoMin = new double[n];
        double[] tiempoAcum = new double[n];
        int[] previo = new int[n];
        boolean[] visitado = new boolean[n];

        for (int i = 0; i < n; i++) {
            costoMin[i] = Double.POSITIVE_INFINITY;
            tiempoAcum[i] = 0;
            previo[i] = -1;
            visitado[i] = false;
        }

        costoMin[idxOrigen] = 0;

        for (int count = 0; count < n - 1; count++) {
            int u = obtenerMinimoNoVisitado(costoMin, visitado);
            if (u == -1) {
                break;
            }
            visitado[u] = true;

            Nodo centroU = grafo.getCentroPorIndice(u);
            Enlace arista = centroU.getCabezaAdyacencia();

            while (arista != null) {
                int v = grafo.getIndiceCentro(arista.getDestino());
                if (v != -1 && !visitado[v]) {
                    double factorPeso = 1.0 + (pesoCargaKg / 500.0);
                    double tiempoTramo = arista.getTiempoBase() * factorPeso;
                    double costoArista = tiempoTramo + (arista.getDistancia() * 0.15);

                    if (costoMin[u] + costoArista < costoMin[v]) {
                        costoMin[v] = costoMin[u] + costoArista;
                        tiempoAcum[v] = tiempoAcum[u] + tiempoTramo;
                        previo[v] = u;
                    }
                }
                arista = arista.getSiguiente();
            }
        }

        if (costoMin[idxDestino] == Double.POSITIVE_INFINITY) {
            return new ResultadoRuta("No existe ruta conectada entre esos almacenes", Double.POSITIVE_INFINITY, 0);
        }

        String camino = reconstruirCamino(grafo, previo, idxDestino);
        return new ResultadoRuta(camino, costoMin[idxDestino], tiempoAcum[idxDestino]);
    }

    private static int obtenerMinimoNoVisitado(double[] costos, boolean[] visitado) {
        double min = Double.POSITIVE_INFINITY;
        int minIdx = -1;
        for (int i = 0; i < costos.length; i++) {
            if (!visitado[i] && costos[i] < min) {
                min = costos[i];
                minIdx = i;
            }
        }
        return minIdx;
    }

    private static String reconstruirCamino(Grafo grafo, int[] previo, int destino) {
        if (previo[destino] == -1) {
            return grafo.getCentroPorIndice(destino).getNombre();
        }
        return reconstruirCamino(grafo, previo, previo[destino]) + " -> "
                + grafo.getCentroPorIndice(destino).getNombre();
    }

    public static String resolverTSPSubconjunto(Grafo grafo, String origen, String[] subconjuntoDestinos) {
        Nodo centroOrigen = grafo.buscarCentro(origen);
        if (centroOrigen == null) {
            return "Error: Centro origen no encontrado.";
        }

        int k = subconjuntoDestinos.length;
        boolean[] visitado = new boolean[k];
        String actual = origen;
        double costoTotal = 0;
        double tiempoTotal = 0;
        double pesoVehiculo = centroOrigen.getPesoTotalLote();

        StringBuilder reporte = new StringBuilder();
        reporte.append("RECORRIDO TSP DESDE: ").append(origen.toUpperCase()).append("\n");
        reporte.append(String.format("Carga inicial del manifiesto: %.2f kg%n", pesoVehiculo));
        reporte.append("------------------------------------------------------------\n");

        for (int paso = 0; paso < k; paso++) {
            int mejorIdx = -1;
            double mejorPuntaje = Double.POSITIVE_INFINITY;
            ResultadoRuta mejorTramo = null;

            for (int i = 0; i < k; i++) {
                if (!visitado[i]) {
                    String candidato = subconjuntoDestinos[i];
                    ResultadoRuta tramo = calcularDijkstra(grafo, actual, candidato, pesoVehiculo);
                    double factorUrgencia = calcularFactorUrgencia(centroOrigen, candidato);
                    double puntaje = tramo.costoTotal * factorUrgencia;

                    if (puntaje < mejorPuntaje) {
                        mejorPuntaje = puntaje;
                        mejorIdx = i;
                        mejorTramo = tramo;
                    }
                }
            }

            if (mejorIdx != -1 && mejorTramo != null && mejorTramo.costoTotal != Double.POSITIVE_INFINITY) {
                visitado[mejorIdx] = true;
                String siguienteNodo = subconjuntoDestinos[mejorIdx];

                reporte.append(String.format("Parada %d: %s  |  Costo: %.2f  |  Tiempo: %.1f min%n",
                        (paso + 1), mejorTramo.camino, mejorTramo.costoTotal, mejorTramo.tiempoTotalMin));

                costoTotal += mejorTramo.costoTotal;
                tiempoTotal += mejorTramo.tiempoTotalMin;
                actual = siguienteNodo;
                pesoVehiculo *= 0.75;
            } else {
                reporte.append("Advertencia: No hay ruta disponible hacia los destinos restantes.\n");
                break;
            }
        }

        ResultadoRuta regreso = calcularDijkstra(grafo, actual, origen, pesoVehiculo);
        if (regreso.costoTotal == Double.POSITIVE_INFINITY) {
            reporte.append("Retorno : Sin ruta de regreso disponible hacia ").append(origen).append("\n");
        } else {
            reporte.append(String.format("Retorno : %s  |  Costo: %.2f  |  Tiempo: %.1f min%n",
                    regreso.camino, regreso.costoTotal, regreso.tiempoTotalMin));
            costoTotal += regreso.costoTotal;
            tiempoTotal += regreso.tiempoTotalMin;
        }

        reporte.append("------------------------------------------------------------\n");
        reporte.append(String.format("TOTAL CIRCUITO -> Costo: %.2f  |  Tiempo acumulado: %.1f min",
                costoTotal, tiempoTotal));

        return reporte.toString();
    }

    private static double calcularFactorUrgencia(Nodo origen, String destino) {
        Paquete[] paquetes = origen.getLotePaquetes();
        if (paquetes == null) {
            return 1.0;
        }

        int prioridadMinima = 3;
        int entregaMinima = 300;
        boolean hayPaquetes = false;

        for (Paquete p : paquetes) {
            if (p != null && p.getDestino().equalsIgnoreCase(destino)) {
                hayPaquetes = true;
                if (p.getPrioridad() < prioridadMinima) {
                    prioridadMinima = p.getPrioridad();
                }
                if (p.getEntregaEstimada() < entregaMinima) {
                    entregaMinima = p.getEntregaEstimada();
                }
            }
        }

        if (!hayPaquetes) {
            return 1.0;
        }
        return (prioridadMinima * 0.30) + (entregaMinima / 1000.0);
    }
}
