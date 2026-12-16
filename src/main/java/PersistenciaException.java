/**
 * Excepción personalizada que encapsula los errores de lectura o
 * escritura ocurridos al persistir las tareas en disco.
 */
public class PersistenciaException extends Exception {
    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
