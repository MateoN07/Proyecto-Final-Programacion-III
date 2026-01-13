import java.util.LinkedList;
import java.util.Queue;
import java.util.List;
import java.util.ArrayList;

public class ControladorTriage {

    private LinkedList<Paciente> colaRojos;
    private LinkedList<Paciente> colaAmarillos;
    private LinkedList<Paciente> colaVerdes;
    private List<Paciente> listaNegros;

    private int contadorRojos = 0;
    private int contadorAmarillos = 0;
    private int contadorVerdes = 0;
    private int contadorNegros = 0;

    public ControladorTriage() {
        this.colaRojos = new LinkedList<>();
        this.colaAmarillos = new LinkedList<>();
        this.colaVerdes = new LinkedList<>();
        this.listaNegros = new ArrayList<>();
    }


    public void ingresarPaciente(Paciente p) {
        agregarAColaCorrespondiente(p);
        System.out.println("C: Paciente #" + p.getId() + " registrado como " + p.getEstado());
    }


    public Paciente buscarPaciente(int id) {
        Paciente p = buscarEnLista(colaRojos, id);
        if (p != null) return p;

        p = buscarEnLista(colaAmarillos, id);
        if (p != null) return p;

        p = buscarEnLista(colaVerdes, id);
        if (p != null) return p;

        return buscarEnLista(listaNegros, id);
    }


    public boolean cambiarEstadoManual(int id, EstadoPaciente nuevoEstado) {
        Paciente p = buscarPaciente(id);

        if (p == null) return false;
        if (p.getEstado() == nuevoEstado) return false;
        retirarPacienteDeColas(p);

        p.setEstado(nuevoEstado);

        agregarAColaCorrespondiente(p);

        System.out.println("U: Paciente #" + id + " re-evaluado a " + nuevoEstado);
        return true;
    }

    public boolean retirarPaciente(int id) {
        Paciente p = buscarPaciente(id);
        if (p != null) {
            retirarPacienteDeColas(p);
            System.out.println("D: Paciente #" + id + " retirado del sistema.");
            return true;
        }
        return false;
    }

    public Paciente atenderSiguiente() {
        if (!colaRojos.isEmpty()) {
            contadorRojos++;
            return colaRojos.poll();
        } else if (!colaAmarillos.isEmpty()) {
            contadorAmarillos++;
            return colaAmarillos.poll();
        } else if (!colaVerdes.isEmpty()) {
            contadorVerdes++;
            return colaVerdes.poll();
        }
        return null;
    }

    public int actualizarEnvejecimiento() {
        int cambios = 0;
        long ahora = System.currentTimeMillis();

        List<Paciente> paraRojo = new ArrayList<>();
        for (Paciente p : colaAmarillos) {
            if (ahora - p.getTiempoEntrada() > EstadoPaciente.AMARILLO.getTiempoMaximoEsperaMs()) {
                paraRojo.add(p);
            }
        }
        for (Paciente p : paraRojo) {
            cambiarEstadoManual(p.getId(), EstadoPaciente.ROJO);
            cambios++;
        }

        List<Paciente> paraNegro = new ArrayList<>();
        for (Paciente p : colaRojos) {
            if (ahora - p.getTiempoEntrada() > EstadoPaciente.ROJO.getTiempoMaximoEsperaMs()) {
                if (Math.random() < 0.20) {
                    paraNegro.add(p);
                }
            }
        }
        for (Paciente p : paraNegro) {
            cambiarEstadoManual(p.getId(), EstadoPaciente.NEGRO);
            cambios++;
        }

        return cambios;
    }

    public void finalizarAtencion(Reporte reporte) {
        reporte.setVictimasRojas(colaRojos.size());
        reporte.setVictimasAmarillas(colaAmarillos.size());
        reporte.setVictimasVerdes(colaVerdes.size());
        reporte.setVictimasNegras(listaNegros.size());
    }

    private void agregarAColaCorrespondiente(Paciente p) {
        switch (p.getEstado()) {
            case ROJO: colaRojos.add(p); break;
            case AMARILLO: colaAmarillos.add(p); break;
            case VERDE: colaVerdes.add(p); break;
            case NEGRO:
                listaNegros.add(p);
                contadorNegros++;
                break;
        }
    }

    private void retirarPacienteDeColas(Paciente p) {
        colaRojos.remove(p);
        colaAmarillos.remove(p);
        colaVerdes.remove(p);
        listaNegros.remove(p);
    }

    private Paciente buscarEnLista(List<Paciente> lista, int id) {
        for (Paciente p : lista) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    public void limpiarPacientes() {
        colaRojos.clear();
        colaAmarillos.clear();
        colaVerdes.clear();
        listaNegros.clear();
    }

    public String[] obtenerNombresRojos() {
        return colaRojos.stream().map(p -> "Paciente #" + p.getId()).toArray(String[]::new);
    }

    public String[] obtenerNombresAmarillos() {
        return colaAmarillos.stream().map(p -> "Paciente #" + p.getId()).toArray(String[]::new);
    }

    public String[] obtenerNombresVerdes() {
        return colaVerdes.stream().map(p -> "Paciente #" + p.getId()).toArray(String[]::new);
    }

    public String[] obtenerNombresNegros() {
        return listaNegros.stream().map(p -> "Fallecido #" + p.getId()).toArray(String[]::new);
    }

    public String getResumenColas() {
        return String.format("Rojos: %d | Amarillos: %d | Verdes: %d",
                colaRojos.size(), colaAmarillos.size(), colaVerdes.size());
    }
}