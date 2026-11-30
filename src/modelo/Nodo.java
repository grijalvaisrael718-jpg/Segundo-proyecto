package modelo;

import java.util.Random;

/**
 *
 * @author grija
 */
public class Nodo {

    private String nombre;
    private Enlace cabezaAdyacencia;
    private Paquete[] lotePaquete;

    public Nodo(String nombre) {
        this.nombre = nombre;
        this.cabezaAdyacencia = null;
        this.lotePaquete = null;
    }

    public void agregarAdyacencia(String destino, double tiempoBase, double distancia) {
        Enlace nueva = new Enlace(destino, tiempoBase, distancia);
        nueva.setSiguente(cabezaAdyacencia);
        cabezaAdyacencia = nueva;
    }

    public void generarLote(int n, String[] otrosDestinos) {
        this.lotePaquete = new Paquete[n];
        Random r = new Random();
        String prefijo = nombre.substring(0, Math.min(3, nombre.length()));
        for (int i = 0; i < n; i++) {
            String id = prefijo + " - " + (100 + i);
            double peso = Math.round((1.5 + r.nextDouble() * 48.5) * 100.0) / 100.0;
            int prioridad = r.nextInt(3) + 1;
            int tiempoEst = 30 + r.nextInt(241);
            String destino = otrosDestinos[r.nextInt(otrosDestinos.length)];
            lotePaquete[i] = new Paquete(id, peso, prioridad, tiempoEst, destino);
        }
    }

    public double getPesoTotalLote() {
        if (lotePaquete == null) {
            return 0.0;
        }
        double total = 0.0;
        for (Paquete p : lotePaquete) {
            if (p != null) {
                total += p.getPeso();
            }
        }
        return total;
    }

    public String getNombre() {
        return nombre;
    }

    public Enlace getCabezaAdyacencia() {
        return cabezaAdyacencia;
    }

    public Paquete[] getLotePaquetes() {
        return lotePaquete;
    }
}
