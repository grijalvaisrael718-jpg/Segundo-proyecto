package bitacora;

import algoritmos.Busqueda;
import algoritmos.Ordenamiento;
import algoritmos.Ruteo;
import algoritmos.Telemetria;
import estructuras.Grafo;
import java.io.PrintWriter;
import java.util.Random;
import modelo.Enlace;
import modelo.Nodo;
import modelo.Paquete;

public class Bitacora {

    private static StringBuilder log = new StringBuilder();

    private static void p(String s) {
        System.out.println(s);
        log.append(s).append("\n");
    }

    private static Paquete[] lote(int n, Random r) {
        Paquete[] a = new Paquete[n];
        for (int i = 0; i < n; i++) {
            a[i] = new Paquete("PAQ-" + (100 + i), 1.5 + r.nextDouble() * 48.5,
                    r.nextInt(3) + 1, 30 + r.nextInt(241), "X");
        }
        return a;
    }

    public static String ejecutarYGenerar() {
        log.setLength(0); // Limpia ejecuciones anteriores si vuelves a presionar el botón
        p("=== BITACORA DE EJECUCION - Motor de Redes Logisticas ===");
        p("Java " + System.getProperty("java.version") + " | " + new java.util.Date());
        p("");
        ordenamientos();
        busquedas();
        caminosMinimos();
        try (PrintWriter w = new PrintWriter("bitacora.txt", "UTF-8")) {
            w.print(log);
        } catch (Exception e) {
            p("\n[Error al guardar archivo]: " + e.getMessage());
        }
        return log.toString();
    }

    public static void main(String[] args) {
        ejecutarYGenerar();
        System.out.println("\n(bitacora.txt guardada en la carpeta del proyecto)");
    }

    private static void ordenamientos() {
        p("1) ORDENAMIENTO (promedio de 5 corridas, datos aleatorios, semilla fija)");
        p(String.format("%-9s | %-26s | %-26s", "N", "Quicksort (prioridad)", "Shellsort (tiempo)"));
        p(String.format("%-9s | %-12s %-13s | %-12s %-13s", "", "ms", "comparac.", "ms", "comparac."));
        int[] ns = {1000, 10000, 100000};
        Paquete[] w = lote(5000, new Random(1));
        for (int i = 0; i < 5; i++) {
            Ordenamiento.quicksortPorPrioridad(w, new Telemetria());
            Ordenamiento.shellsortPorTiempo(w, new Telemetria());
        }
        for (int n : ns) {
            Paquete[] datos = lote(n, new Random(42));
            double qMs = 0, sMs = 0;
            long qC = 0, sC = 0;
            for (int rep = 0; rep < 5; rep++) {
                Telemetria q = new Telemetria();
                Telemetria s = new Telemetria();
                Ordenamiento.quicksortPorPrioridad(datos, q);
                Ordenamiento.shellsortPorTiempo(datos, s);
                qMs += q.getTiempoMs();
                sMs += s.getTiempoMs();
                qC = q.getComparaciones();
                sC = s.getComparaciones();
            }
            p(String.format("%-9d | %-12.3f %-13d | %-12.3f %-13d", n, qMs / 5, qC, sMs / 5, sC));
        }
        int n = 5000;
        Paquete[] alea = lote(n, new Random(7));
        Paquete[] ordenado = Ordenamiento.quicksortPorPrioridad(alea, new Telemetria());
        Telemetria tA = new Telemetria();
        Telemetria tO = new Telemetria();
        Ordenamiento.quicksortPorPrioridad(alea, tA);
        Ordenamiento.quicksortPorPrioridad(ordenado, tO);
        p("");
        p("Quicksort, N=5000: caso promedio (aleatorio) vs peor caso (ya ordenado)");
        p(String.format("  aleatorio: %.3f ms, %d comparaciones", tA.getTiempoMs(), tA.getComparaciones()));
        p(String.format("  ordenado : %.3f ms, %d comparaciones  (n(n-1)/2 = %d)",
                tO.getTiempoMs(), tO.getComparaciones(), (long) n * (n - 1) / 2));
        p("");
    }

    private static void busquedas() {
        p("2) BUSQUEDA DE PAQUETES POR ID (1000 consultas con IDs al azar por tamano)");
        p(String.format("%-9s | %-22s | %-22s | %-14s", "N", "Lineal (comp. prom/ms)", "Binaria (comp. prom/ms)", "Ordenar por ID"));
        int[] ns = {1000, 10000, 100000};

        Paquete[] cal = lote(2000, new Random(3));
        Paquete[] calOrd = Busqueda.ordenarPorId(cal);
        for (int i = 0; i < 20000; i++) {
            Busqueda.lineal(cal, "PAQ-" + (100 + i % 2000), new Telemetria());
            Busqueda.binaria(calOrd, "PAQ-" + (100 + i % 2000), new Telemetria());
        }
        for (int n : ns) {
            Random r = new Random(5);
            Paquete[] datos = lote(n, r);

            for (int i = n - 1; i > 0; i--) {
                int j = r.nextInt(i + 1);
                Paquete t = datos[i];
                datos[i] = datos[j];
                datos[j] = t;
            }
            long ini = System.nanoTime();
            Paquete[] porId = Busqueda.ordenarPorId(datos);
            double msOrden = (System.nanoTime() - ini) / 1e6;

            long compL = 0, compB = 0;
            double msL = 0, msB = 0;
            int consultas = 1000;
            for (int k = 0; k < consultas; k++) {
                String id = "PAQ-" + (100 + r.nextInt(n));
                Telemetria a = new Telemetria();
                Telemetria b = new Telemetria();
                int x = Busqueda.lineal(datos, id, a);
                int y = Busqueda.binaria(porId, id, b);
                if (x < 0 || y < 0) {
                    p("ERROR: no se encontro " + id);
                }
                compL += a.getComparaciones();
                compB += b.getComparaciones();
                msL += a.getTiempoMs();
                msB += b.getTiempoMs();
            }
            p(String.format("%-9d | %-10d / %-9.4f | %-10d / %-9.4f | %-10.3f ms", n,
                    compL / consultas, msL, compB / consultas, msB, msOrden));
        }
        p("(los ms de busqueda son el total de las 1000 consultas)");
        p("");
    }

    private static Grafo red() {
        Grafo g = new Grafo();
        String[] nodos = {"Tampico", "Altamira", "Victoria", "Monterrey", "Reynosa", "Matamoros"};
        for (String n : nodos) {
            g.agregarCentro(n);
        }
        g.agregarRuta("Tampico", "Altamira", 35, 28);
        g.agregarRuta("Altamira", "Victoria", 190, 225);
        g.agregarRuta("Tampico", "Victoria", 215, 245);
        g.agregarRuta("Victoria", "Monterrey", 210, 285);
        g.agregarRuta("Victoria", "Reynosa", 240, 315);
        g.agregarRuta("Victoria", "Matamoros", 235, 310);
        g.agregarRuta("Monterrey", "Reynosa", 165, 220);
        g.agregarRuta("Reynosa", "Matamoros", 75, 92);
        return g;
    }

    private static void caminosMinimos() {
        p("3) VALIDACION DE CAMINOS MINIMOS (Dijkstra vs Floyd-Warshall, carga = 0 kg)");
        Grafo g = red();
        int n = g.getTotalCentros();
        double[][] d = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                d[i][j] = (i == j) ? 0 : Double.POSITIVE_INFINITY;
            }
            for (Enlace e = g.getCentroPorIndice(i).getCabezaAdyacencia(); e != null; e = e.getSiguiente()) {
                int j = g.getIndiceCentro(e.getDestino());
                d[i][j] = e.getTiempoBase() + e.getDistancia() * 0.15;
            }
        }
        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if (d[i][k] + d[k][j] < d[i][j]) {
                        d[i][j] = d[i][k] + d[k][j];
                    }
                }
            }
        }
        String[] nom = g.obtenerNombresCentros();
        int pares = 0, ok = 0;
        p(String.format("%-10s %-10s | %-9s | %-9s | %-3s | %s", "Origen", "Destino", "Dijkstra", "Floyd", "OK", "Camino"));
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                Ruteo.ResultadoRuta r = Ruteo.calcularDijkstra(g, nom[i], nom[j], 0);
                boolean igual = Math.abs(r.costoTotal - d[i][j]) < 1e-9;
                pares++;
                if (igual) {
                    ok++;
                }
                p(String.format("%-10s %-10s | %-9.2f | %-9.2f | %-3s | %s", nom[i], nom[j],
                        r.costoTotal, d[i][j], igual ? "si" : "NO", r.camino));
            }
        }
        p("Resultado: " + ok + " de " + pares + " pares coinciden.");
        p("");
        p("Comparativa de tiempo (1000 corridas de Dijkstra Tampico -> Matamoros, ms totales):");
        long ini = System.nanoTime();
        for (int k = 0; k < 1000; k++) {
            Ruteo.calcularDijkstra(g, "Tampico", "Matamoros", 0);
        }
        p(String.format("  %.3f ms", (System.nanoTime() - ini) / 1e6));
        p("");
        p("4) TSP (origen Tampico, subconjunto Victoria, Monterrey, Reynosa)");
        Nodo t = g.buscarCentro("Tampico");
        String[] destinos = {"Altamira", "Victoria", "Monterrey", "Reynosa", "Matamoros"};
        t.generarLote(8, destinos);
        p(Ruteo.resolverTSPSubconjunto(g, "Tampico", new String[]{"Victoria", "Monterrey", "Reynosa"}));
    }
}
