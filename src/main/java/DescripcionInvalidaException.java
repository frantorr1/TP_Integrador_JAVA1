/**
 * Excepción personalizada que indica que la descripción de una tarea
 * no es válida (nula o vacía).
 */
public class DescripcionInvalidaException extends Exception {
    public DescripcionInvalidaException(String mensaje) {
        super(mensaje);
    }
}
