public enum EstadoPaciente {

    ROJO(1, "Crítico", 30000),
    AMARILLO(2, "Urgente", 15000),
    VERDE(3, "Leve", 60000),
    NEGRO(4, "Fallecido", -1);

    private final int nivelPrioridad;
    private final String etiqueta;
    private final long tiempoMaximoEsperaMs;

    EstadoPaciente(int nivel, String etiqueta, long tiempoMs) {
        this.nivelPrioridad = nivel;
        this.etiqueta = etiqueta;
        this.tiempoMaximoEsperaMs = tiempoMs;
    }

    public int getNivel() { return nivelPrioridad; }
    public String getEtiqueta() { return etiqueta; }
    public long getTiempoMaximoEsperaMs() { return tiempoMaximoEsperaMs; }

    public boolean puedeEmpeorar() {
        return this == AMARILLO || this == ROJO;
    }
}