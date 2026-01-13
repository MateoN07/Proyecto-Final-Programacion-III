public class Adyacencia {
    private final ZonaNodo destino;
    private final double peso;

    public Adyacencia(ZonaNodo destino, double peso) {
        this.destino = destino;
        this.peso = peso;
    }

    public ZonaNodo getDestino() { return destino; }
    public double getPeso() { return peso; }
}