import java.util.List;
import java.util.ArrayList;

public class GestorReportes {

    private static final int CAPACIDAD_MAXIMA = 100;

    private final ColaReportes cola;

    public GestorReportes() {
        this.cola = new ColaReportes();
    }

    private int obtenerTamano() {
        return cola.obtenerTamano();
    }

    private boolean existeReporteDuplicado(Reporte nuevoReporte) {
        List<Reporte> reportesActuales = cola.listar();

        for (Reporte existente : reportesActuales) {

            if (existente.getTipo().equals(nuevoReporte.getTipo()) &&
                    existente.getZona().equals(nuevoReporte.getZona()) &&
                    existente.getDescripcion().equals(nuevoReporte.getDescripcion()) &&
                    existente.getPrioridad() == nuevoReporte.getPrioridad()) {

                return true;
            }
        }
        return false;
    }

    public boolean crearReporte(String tipo, String zona, String descripcion, int prioridad, String fecha) {

        if (obtenerTamano() >= CAPACIDAD_MAXIMA) {
            return false;
        }

        Reporte nuevoReporte = new Reporte(tipo, zona, descripcion, prioridad, fecha);

        if (existeReporteDuplicado(nuevoReporte)) {
            Reporte.retrocederContadorId();
            return false;
        }

        cola.encolar(nuevoReporte);
        return true;
    }

    public Reporte atenderReporte() {
        return cola.desencolar();
    }

    public List<Reporte> obtenerListaReportes() {
        return cola.listar();
    }

    public Reporte buscarReportePorId(int id) {

        List<Reporte> listaReportes = cola.listar();

        for (Reporte r : listaReportes) {
            if (r.getId() == id) {
                return r;
            }
        }

        return null;
    }

    public boolean eliminarReporteManual(int id) {

        Reporte reporteAEncontrar = buscarReportePorId(id);

        if (reporteAEncontrar == null) {
            return false;
        }

        List<Reporte> listaTemporal = new ArrayList<>();
        Reporte elementoActual = cola.desencolar();

        boolean eliminado = false;

        while (elementoActual != null) {
            if (elementoActual.getId() == id && !eliminado) {
                eliminado = true;
            } else {
                listaTemporal.add(elementoActual);
            }
            elementoActual = cola.desencolar();
        }

        for (Reporte r : listaTemporal) {
            cola.encolar(r);
        }

        return eliminado;
    }

    public boolean actualizarReporte(int id, String nuevoTipo, String nuevaZona,
                                     String nuevaDescripcion, int nuevaPrioridad,
                                     String nuevaFecha) {

        Reporte reporteAActualizar = buscarReportePorId(id);

        if (reporteAActualizar == null) {
            return false;
        }

        List<Reporte> listaTemporal = new ArrayList<>();
        Reporte elementoActual = cola.desencolar();

        while (elementoActual != null) {
            if (elementoActual.getId() != id) {
                listaTemporal.add(elementoActual);
            }
            elementoActual = cola.desencolar();
        }

        reporteAActualizar.setTipo(nuevoTipo);
        reporteAActualizar.setZona(nuevaZona);
        reporteAActualizar.setDescripcion(nuevaDescripcion);
        reporteAActualizar.setPrioridad(nuevaPrioridad);
        reporteAActualizar.setFecha(nuevaFecha);

        for (Reporte r : listaTemporal) {
            cola.encolar(r);
        }

        cola.encolar(reporteAActualizar);

        return true;
    }
}