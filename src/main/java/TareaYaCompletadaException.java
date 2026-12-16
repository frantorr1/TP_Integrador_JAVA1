/**
 * Excepción personalizada que indica que la tarea solicitada
 * ya estaba marcada como completada.
 */
public class TareaYaCompletadaException extends Exception {
    public TareaYaCompletadaException(int id) {
        super("La tarea con ID " + id + " ya estaba completada.");
    }
}
