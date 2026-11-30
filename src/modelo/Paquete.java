package modelo;

public class Paquete {

    private String id;
    private double peso;
    private int prioridad;
    private int entregaEstimada;
    private String destino;

    public Paquete(String id, double peso, int prioridad, int entregaEstimada, String destino) {
        this.id = id;
        this.peso = peso;
        this.prioridad = prioridad;
        this.entregaEstimada = entregaEstimada;
        this.destino = destino;
    }

    public String getId() {
        return id;
    }

    public double getPeso() {
        return peso;
    }

    public int getPrioridad() {
        return prioridad;
    }

    public int getEntregaEstimada() {
        return entregaEstimada;
    }

    public String getDestino() {
        return destino;
    }

    public String getPrioridadCase() {
        return switch (prioridad) {
            case 1 ->
                "Alta";
            case 2 ->
                "Media";
            case 3 ->
                "Baja";
            default ->
                "Desconocidad";
        };
    }

    @Override
    public String toString() {
        return id + " | " + peso + " kg | Prio: " + prioridad + " | " + entregaEstimada + " min -> " + destino;
    }
}
