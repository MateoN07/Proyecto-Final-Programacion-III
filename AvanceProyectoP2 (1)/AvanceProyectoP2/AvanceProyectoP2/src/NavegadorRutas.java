import java.util.PriorityQueue;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class NavegadorRutas {

    private List<ZonaNodo> grafo;

    public NavegadorRutas() {
        this.grafo = new ArrayList<>();
    }
    public void agregarZona(ZonaNodo zona) {
        if (buscarZona(zona.getNombre()) == null) {
            grafo.add(zona);
        }
    }

    public ZonaNodo buscarZona(String nombre) {
        for (ZonaNodo z : grafo) {
            if (z.getNombre().equalsIgnoreCase(nombre)) {
                return z;
            }
        }
        return null;
    }

    public List<ZonaNodo> obtenerTodasLasZonas() {
        return grafo;
    }
    public boolean reportarBloqueoDeCarretera(String origen, String destino) {
        return modificarPesoCamino(origen, destino, Double.POSITIVE_INFINITY);
    }

    public boolean modificarPesoCamino(String nombreOrigen, String nombreDestino, double nuevoPeso) {
        ZonaNodo nodoOrigen = buscarZona(nombreOrigen);
        ZonaNodo nodoDestino = buscarZona(nombreDestino);

        if (nodoOrigen != null && nodoDestino != null) {
            for (Adyacencia ady : nodoOrigen.getAdyacentes()) {
                if (ady.getDestino().equals(nodoDestino)) {
                    nodoOrigen.getAdyacentes().remove(ady);
                    nodoOrigen.agregarCamino(nodoDestino, nuevoPeso);
                    return true;
                }
            }
        }
        return false;
    }

    public List<ZonaNodo> buscarRutaAEstrella(ZonaNodo inicio, ZonaNodo fin) {
        if (!grafo.contains(inicio) || !grafo.contains(fin)) return new ArrayList<>();

        for (ZonaNodo z : grafo) z.reset();

        inicio.setGScore(0);
        inicio.setFScore(calcularHeuristica(inicio, fin));

        PriorityQueue<ZonaNodo> listaAbierta = new PriorityQueue<>(
                Comparator.comparingDouble(ZonaNodo::getFScore)
        );
        listaAbierta.add(inicio);

        while (!listaAbierta.isEmpty()) {
            ZonaNodo actual = listaAbierta.poll();

            if (actual.equals(fin)) return reconstruirCamino(fin);

            actual.setVisitado(true);

            for (Adyacencia ady : actual.getAdyacentes()) {
                ZonaNodo vecino = ady.getDestino();

                if (vecino.isVisitado() || Double.isInfinite(ady.getPeso())) continue;

                double gScoreTentativo = actual.getGScore() + ady.getPeso();

                if (gScoreTentativo < vecino.getGScore()) {
                    vecino.setPadre(actual);
                    vecino.setGScore(gScoreTentativo);
                    vecino.setFScore(gScoreTentativo + calcularHeuristica(vecino, fin));

                    if (!listaAbierta.contains(vecino)) {
                        listaAbierta.add(vecino);
                    }
                }
            }
        }
        return new ArrayList<>();
    }

    private double calcularHeuristica(ZonaNodo a, ZonaNodo b) {
        return Math.sqrt(Math.pow(a.getX() - b.getX(), 2) + Math.pow(a.getY() - b.getY(), 2));
    }

    private List<ZonaNodo> reconstruirCamino(ZonaNodo fin) {
        List<ZonaNodo> camino = new ArrayList<>();
        ZonaNodo actual = fin;
        while (actual != null) {
            camino.add(actual);
            actual = actual.getPadre();
        }
        Collections.reverse(camino);
        return camino;
    }
}