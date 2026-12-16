import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Representa una tarea personal. */
public class Tarea {
    private int id;
    private String descripcion;
    private boolean completada;
    private LocalDate fechaVencimiento;

    public Tarea(int id, String descripcion, boolean completada) {
        this(id, descripcion, completada, null);
    }

    public Tarea(int id, String descripcion, boolean completada, LocalDate fechaVencimiento) {
        this.id = id;
        this.descripcion = descripcion;
        this.completada = completada;
        this.fechaVencimiento = fechaVencimiento;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public boolean isCompletada() { return completada; }
    public void setCompletada(boolean completada) { this.completada = completada; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }
    public void marcarComoCompletada() { completada = true; }

    @Override
    public String toString() {
        String estado = completada ? "COMPLETADA" : "PENDIENTE";
        String fecha = fechaVencimiento == null
                ? "Sin vencimiento"
                : fechaVencimiento.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        return String.format("[%d] %s - Vencimiento: %s - %s", id, descripcion, fecha, estado);
    }
}
