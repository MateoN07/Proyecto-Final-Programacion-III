import java.util.List;
import java.util.ArrayList;

public class ZonaNodo {

    private final String nombre;
    private final double x;
    private final double y;
    private final List<Adyacencia> adyacentes;
    private double gScore;
    private double fScore;
    private ZonaNodo padre;
    private boolean visitado;

    public ZonaNodo(String nombre, double x, double y) {
        this.nombre = nombre;
        this.x = x;
        this.y = y;
        this.adyacentes = new ArrayList<>();
        this.reset();
    }

    public void agregarCamino(ZonaNodo destino, double peso) {
        this.adyacentes.add(new Adyacencia(destino, peso));
    }
    public void reset() {
        this.gScore = Double.POSITIVE_INFINITY;
        this.fScore = Double.POSITIVE_INFINITY;
        this.padre = null;
        this.visitado = false; // Marcamos como no visitado
    }

    public String getNombre() {
        return nombre;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public List<Adyacencia> getAdyacentes() {
        return adyacentes;
    }

    public double getGScore() {
        return gScore;
    }

    public void setGScore(double gScore) {
        this.gScore = gScore;
    }

    public double getFScore() {
        return fScore;
    }

    public void setFScore(double fScore) {
        this.fScore = fScore;
    }

    public ZonaNodo getPadre() {
        return padre;
    }

    public void setPadre(ZonaNodo padre) {
        this.padre = padre;
    }

    public boolean isVisitado() {
        return visitado;
    }

    public void setVisitado(boolean visitado) {
        this.visitado = visitado;
    }

    @Override
    public String toString() {
        return nombre;
    }
}