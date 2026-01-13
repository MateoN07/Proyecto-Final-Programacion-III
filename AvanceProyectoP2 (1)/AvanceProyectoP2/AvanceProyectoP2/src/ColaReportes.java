import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

public class ColaReportes {

    private final PriorityQueue<Reporte> colaPrioridad;

    public ColaReportes() {
        this.colaPrioridad = new PriorityQueue<>();
    }

    public void encolar(Reporte r) {
        colaPrioridad.offer(r);
    }

    public Reporte desencolar() {
        return colaPrioridad.poll();
    }

    public boolean estaVacia() {
        return colaPrioridad.isEmpty();
    }

    public List<Reporte> listar() {
        return new ArrayList<>(colaPrioridad);
    }

    public int obtenerTamano() {
        return colaPrioridad.size();
    }
}