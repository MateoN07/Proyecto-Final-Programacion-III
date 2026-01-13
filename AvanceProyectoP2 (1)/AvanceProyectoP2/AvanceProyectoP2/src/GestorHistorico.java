import java.util.List;
import java.util.ArrayList;

public class GestorHistorico {

    private final PilaHistorico historico;
    private Reporte reporteAtendidoEnBuffer;

    private class NodoEstadistico {
        String nombre;
        int contadorIncidentes;
        int totalRojas, totalAmarillas, totalVerdes, totalNegras;
        NodoEstadistico izquierdo, derecho;

        NodoEstadistico(String nombre, int r, int a, int v, int n) {
            this.nombre = nombre;
            this.totalRojas = r;
            this.totalAmarillas = a;
            this.totalVerdes = v;
            this.totalNegras = n;
            this.contadorIncidentes = 1;
        }
    }

    public GestorHistorico() {
        this.historico = new PilaHistorico();
        this.reporteAtendidoEnBuffer = null;
    }

    public void guardarEnBuffer(Reporte r) {
        this.reporteAtendidoEnBuffer = r;
    }

    public Reporte verReporteEnBuffer() {
        return reporteAtendidoEnBuffer;
    }

    public void agregarAlHistorico() {

        if (this.reporteAtendidoEnBuffer != null) {
            this.historico.empilar(this.reporteAtendidoEnBuffer);
            this.reporteAtendidoEnBuffer = null;
        }
    }

    public Reporte deshacerUltimoRegistro() {
        return historico.desempilar();
    }

    public List<Reporte> obtenerHistorico() {
        return historico.listar();
    }

    public Reporte buscarRegistro(int id) {
        return historico.buscarReporte(id);
    }

    private NodoEstadistico insertarOActualizar(NodoEstadistico raiz, Reporte r, boolean porZona) {
        String criterio = porZona ? r.getZona() : r.getTipo();

        if (raiz == null) {
            return new NodoEstadistico(criterio, r.getVictimasRojas(),
                    r.getVictimasAmarillas(), r.getVictimasVerdes(),
                    r.getVictimasNegras());
        }

        int comparacion = criterio.compareToIgnoreCase(raiz.nombre);

        if (comparacion == 0) {
            raiz.contadorIncidentes++;
            raiz.totalRojas += r.getVictimasRojas();
            raiz.totalAmarillas += r.getVictimasAmarillas();
            raiz.totalVerdes += r.getVictimasVerdes();
            raiz.totalNegras += r.getVictimasNegras();
        } else if (comparacion < 0) {
            raiz.izquierdo = insertarOActualizar(raiz.izquierdo, r, porZona);
        } else {
            raiz.derecho = insertarOActualizar(raiz.derecho, r, porZona);
        }
        return raiz;
    }

    private void generarListaAnalitica(NodoEstadistico raiz, List<String> resultados) {
        if (raiz != null) {
            generarListaAnalitica(raiz.izquierdo, resultados);

            String info = String.format(
                    "[%s] -> Incidentes: %d | Impacto Humano: (R:%d, A:%d, V:%d, N:%d)",
                    raiz.nombre, raiz.contadorIncidentes,
                    raiz.totalRojas, raiz.totalAmarillas, raiz.totalVerdes, raiz.totalNegras
            );
            resultados.add(info);

            generarListaAnalitica(raiz.derecho, resultados);
        }
    }

    public List<String> obtenerEstadisticasPorZona() {
        NodoEstadistico raiz = null;
        for (Reporte r : historico.listar()) {
            raiz = insertarOActualizar(raiz, r, true);
        }
        List<String> resultados = new ArrayList<>();
        generarListaAnalitica(raiz, resultados);
        return resultados;
    }

    public String calcularResumenSupervivencia() {
        int tRojas = 0, tAmarillas = 0, tVerdes = 0, tNegras = 0;

        for (Reporte r : historico.listar()) {
            tRojas += r.getVictimasRojas();
            tAmarillas += r.getVictimasAmarillas();
            tVerdes += r.getVictimasVerdes();
            tNegras += r.getVictimasNegras();
        }

        int totalAfectados = tRojas + tAmarillas + tVerdes + tNegras;
        if (totalAfectados == 0) return "No hay datos de víctimas registrados.";

        double tasa = ((double) (tRojas + tAmarillas + tVerdes) / totalAfectados) * 100;

        return String.format("Análisis Global: Total Afectados: %d | Supervivencia: %.2f%%",
                totalAfectados, tasa);
    }
}