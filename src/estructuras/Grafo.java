package estructuras;

import modelo.Enlace;
import modelo.Nodo;
import modelo.Paquete;

public class Grafo {

    private static class NodoCentro {

        Nodo centro;
        NodoCentro siguiente;

        NodoCentro(Nodo centro) {
            this.centro = centro;
            this.siguiente = null;
        }
    }

    private NodoCentro cabezaCentros;
    private int totalCentros;

    public Grafo() {
        this.cabezaCentros = null;
        this.totalCentros = 0;
    }

    public void agregarCentro(String nombre) {
        if (buscarCentro(nombre) != null) {
            return;
        }
        NodoCentro nuevo = new NodoCentro(new Nodo(nombre));
        if (cabezaCentros == null) {
            cabezaCentros = nuevo;
        } else {
            NodoCentro actual = cabezaCentros;
            while (actual.siguiente != null) {
                actual = actual.siguiente;
            }
            actual.siguiente = nuevo;
        }
        totalCentros++;
    }

    public Nodo buscarCentro(String nombre) {
        NodoCentro actual = cabezaCentros;
        while (actual != null) {
            if (actual.centro.getNombre().equalsIgnoreCase(nombre)) {
                return actual.centro;
            }
            actual = actual.siguiente;
        }
        return null;
    }

    public void agregarRuta(String origen, String destino, double tiempoBase, double distancia) {
        Nodo cOrigen = buscarCentro(origen);
        Nodo cDestino = buscarCentro(destino);
        if (cOrigen != null && cDestino != null) {
            cOrigen.agregarAdyacencia(cDestino.getNombre(), tiempoBase, distancia);
            cDestino.agregarAdyacencia(cOrigen.getNombre(), tiempoBase, distancia);
        }
    }

    public String[] obtenerNombresCentros() {
        String[] nombres = new String[totalCentros];
        NodoCentro actual = cabezaCentros;
        int i = 0;
        while (actual != null) {
            nombres[i++] = actual.centro.getNombre();
            actual = actual.siguiente;
        }
        return nombres;
    }

    public int getIndiceCentro(String nombre) {
        NodoCentro actual = cabezaCentros;
        int idx = 0;
        while (actual != null) {
            if (actual.centro.getNombre().equalsIgnoreCase(nombre)) {
                return idx;
            }
            idx++;
            actual = actual.siguiente;
        }
        return -1;
    }

    public Nodo getCentroPorIndice(int indice) {
        NodoCentro actual = cabezaCentros;
        int idx = 0;
        while (actual != null) {
            if (idx == indice) {
                return actual.centro;
            }
            idx++;
            actual = actual.siguiente;
        }
        return null;
    }

    public int getTotalCentros() {
        return totalCentros;
    }

    public Paquete buscarPaquetePorId(String idPaquete, String[] centroEncontradoOut) {
        NodoCentro actual = cabezaCentros;
        while (actual != null) {
            for (Paquete p : actual.centro.getLotePaquetes()) {
                if (p.getId().equalsIgnoreCase(idPaquete)) {
                    if (centroEncontradoOut != null && centroEncontradoOut.length > 0) {
                        centroEncontradoOut[0] = actual.centro.getNombre();
                    }
                    return p;
                }
            }
            actual = actual.siguiente;
        }
        return null;
    }
}
