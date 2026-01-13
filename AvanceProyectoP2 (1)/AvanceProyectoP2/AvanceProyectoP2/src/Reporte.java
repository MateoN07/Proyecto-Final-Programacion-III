import java.util.Objects;

public class Reporte implements Comparable<Reporte> {

    private static int nextId = 1;

    private final int id;
    private String tipo;
    private String zona;
    private String descripcion;
    private int prioridad;
    private String fecha;

    private int victimasRojas;
    private int victimasAmarillas;
    private int victimasVerdes;
    private int victimasNegras;

    public Reporte(String tipo, String zona, String descripcion, int prioridad, String fecha) {
        this.id = nextId++;
        this.tipo = tipo;
        this.zona = zona;
        this.descripcion = descripcion;
        this.prioridad = prioridad;
        this.fecha = fecha;
        this.victimasRojas = 0;
        this.victimasAmarillas = 0;
        this.victimasVerdes = 0;
        this.victimasNegras = 0;
    }

    public int getId() { return id; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getZona() { return zona; }
    public void setZona(String zona) { this.zona = zona; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public int getPrioridad() { return prioridad; }
    public void setPrioridad(int prioridad) { this.prioridad = prioridad; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public int getVictimasRojas() { return victimasRojas; }
    public void setVictimasRojas(int vr) { this.victimasRojas = vr; }
    public int getVictimasAmarillas() { return victimasAmarillas; }
    public void setVictimasAmarillas(int va) { this.victimasAmarillas = va; }
    public int getVictimasVerdes() { return victimasVerdes; }
    public void setVictimasVerdes(int vv) { this.victimasVerdes = vv; }
    public int getVictimasNegras() { return victimasNegras; }
    public void setVictimasNegras(int vn) { this.victimasNegras = vn; }


    public static void retrocederContadorId() {
        nextId--;
    }

    @Override
    public int compareTo(Reporte otro) {
        return Integer.compare(this.prioridad, otro.prioridad);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Reporte reporte = (Reporte) o;
        return id == reporte.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format(
                "ID: %d | %s | Zona: %s | Prioridad: %d | Fecha: %s\n" +
                        "Impacto: [R:%d, A:%d, V:%d, N:%d] | Descripción: %s",
                id, tipo, zona, prioridad, fecha,
                victimasRojas, victimasAmarillas, victimasVerdes, victimasNegras,
                descripcion
        );
    }
}