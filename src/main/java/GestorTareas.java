import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

/** Administra la colección de tareas y sus identificadores. */
public class GestorTareas {
    private final ArrayList<Tarea> tareas;
    private int proximoId;

    public GestorTareas(List<Tarea> tareasIniciales) {
        this(tareasIniciales, calcularProximoId(tareasIniciales));
    }

    public GestorTareas(List<Tarea> tareasIniciales, int proximoId) {
        tareas = new ArrayList<>(tareasIniciales);
        this.proximoId = Math.max(proximoId, calcularProximoId(tareasIniciales));
    }

    private static int calcularProximoId(List<Tarea> tareas) {
        return tareas.stream().mapToInt(Tarea::getId).max().orElse(0) + 1;
    }

    public Tarea agregarTarea(String descripcion, LocalDate fechaVencimiento)
            throws DescripcionInvalidaException {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new DescripcionInvalidaException("La descripción no puede estar vacía.");
        }
        Tarea nuevaTarea = new Tarea(proximoId++, descripcion.trim(), false, fechaVencimiento);
        tareas.add(nuevaTarea);
        return nuevaTarea;
    }

    public List<Tarea> listarTareas() {
        return ordenarTareas(tareas);
    }

    public List<Tarea> listarPorEstado(boolean completada) {
        return ordenarTareas(tareas.stream()
                .filter(tarea -> tarea.isCompletada() == completada)
                .toList());
    }

    private List<Tarea> ordenarTareas(List<Tarea> tareasAOrdenar) {
        Comparator<Tarea> porFecha = Comparator.comparing(
                Tarea::getFechaVencimiento,
                Comparator.nullsLast(Comparator.naturalOrder()));
        return tareasAOrdenar.stream()
                .sorted(porFecha.thenComparingInt(Tarea::getId))
                .toList();
    }

    public Tarea buscarPorId(int id) {
        Predicate<Tarea> coincideId = tarea -> tarea.getId() == id;
        return tareas.stream().filter(coincideId).findFirst().orElse(null);
    }

    public Tarea buscarPorIdOLanzar(int id) throws TareaNoEncontradaException {
        Tarea tarea = buscarPorId(id);
        if (tarea == null) {
            throw new TareaNoEncontradaException(id);
        }
        return tarea;
    }

    public void eliminarPorId(int id) throws TareaNoEncontradaException {
        tareas.remove(buscarPorIdOLanzar(id));
    }

    public void marcarComoCompletada(int id)
            throws TareaNoEncontradaException, TareaYaCompletadaException {
        Tarea tarea = buscarPorIdOLanzar(id);
        if (tarea.isCompletada()) {
            throw new TareaYaCompletadaException(id);
        }
        tarea.marcarComoCompletada();
    }

    public int getProximoId() { return proximoId; }
    public boolean hayTareas() { return !tareas.isEmpty(); }
}
