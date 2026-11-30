package modelo;

/**
 *
 * @author grija
 */
public class Enlace {

    private String destino;
    private double tiempoBase;
    private double distancia;
    private Enlace siguente;

    public Enlace(String destino, double tiempoBase, double distancia) {
        this.destino = destino;
        this.tiempoBase = tiempoBase;
        this.distancia = distancia;
        this.siguente = null;
    }

    public double getDistancia() {
        return distancia;
    }

    public String getDestino() {
        return destino;
    }

    public double getTiempoBase() {
        return tiempoBase;
    }

    public Enlace getSiguiente() {
        return siguente;
    }

    public void setSiguente(Enlace siguente) {
        this.siguente = siguente;
    }

}
