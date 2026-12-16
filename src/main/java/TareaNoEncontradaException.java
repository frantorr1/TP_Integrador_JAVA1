/**
 * Excepción personalizada que indica que no existe una tarea
 * con el ID solicitado.
 */
public class TareaNoEncontradaException extends Exception {
    public TareaNoEncontradaException(int id) {
        super("No existe una tarea con el ID " + id + ".");
    }
}
