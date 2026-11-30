package algoritmos;

public class Telemetria {

    private long inicioNano;
    private double tiempoMs;
    private long comparaciones;
    private long intercambios;

    public void iniciar() {
        this.comparaciones = 0;
        this.intercambios = 0;
        this.inicioNano = System.nanoTime();
    }

    public void detener() {
        this.tiempoMs = (System.nanoTime() - inicioNano) / 1_000_000.0;
    }

    public void contarComparacion() {
        this.comparaciones++;
    }

    public void contarIntercambio() {
        this.intercambios++;
    }

    public double getTiempoMs() {
        return tiempoMs;
    }

    public long getComparaciones() {
        return comparaciones;
    }

    public long getIntercambios() {
        return intercambios;
    }
}
