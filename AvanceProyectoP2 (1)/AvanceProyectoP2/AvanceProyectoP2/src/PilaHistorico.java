import java.util.ArrayList;
import java.util.List;

public class PilaHistorico {
    private NodoPila cima;

    private class NodoPila {
        Reporte reporte;
        NodoPila siguiente;

        NodoPila(Reporte r) {
            this.reporte = r;
            this.siguiente = null;
        }
    }

    public void empilar(Reporte r) {
        NodoPila nuevo = new NodoPila(r);
        nuevo.siguiente = cima;
        cima = nuevo;
    }

    public Reporte desempilar() {
        if (cima == null) return null;
        Reporte r = cima.reporte;
        cima = cima.siguiente;
        return r;
    }

    public List<Reporte> listar() {
        List<Reporte> lista = new ArrayList<>();
        NodoPila actual = cima;
        while (actual != null) {
            lista.add(actual.reporte);
            actual = actual.siguiente;
        }
        return lista;
    }

    public Reporte buscarReporte(int id) {
        NodoPila actual = cima;
        while (actual != null) {
            if (actual.reporte.getId() == id) return actual.reporte;
            actual = actual.siguiente;
        }
        return null;
    }
}