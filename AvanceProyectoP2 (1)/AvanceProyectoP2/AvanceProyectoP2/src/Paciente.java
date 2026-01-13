public class Paciente {
    private static int contadorGlobal = 1;

    private final int id;
    private EstadoPaciente estado;
    private final long tiempoEntrada;

    public Paciente(EstadoPaciente estadoInicial) {
        this.id = contadorGlobal++;
        this.estado = estadoInicial;
        this.tiempoEntrada = System.currentTimeMillis();
    }

    public int getId() { return id; }

    public EstadoPaciente getEstado() { return estado; }

    public void setEstado(EstadoPaciente nuevoEstado) {
        this.estado = nuevoEstado;
    }

    public long getTiempoEntrada() { return tiempoEntrada; }

    @Override
    public String toString() {
        return String.format("Paciente #%d [%s]", id, estado.getEtiqueta());
    }
}