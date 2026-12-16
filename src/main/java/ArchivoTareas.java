import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/** Lee y escribe las tareas en el archivo de persistencia. */
public class ArchivoTareas {
    private static final String MARCA_PROXIMO_ID = "#PROXIMO_ID=";
    private final Path rutaArchivo;
    private int proximoIdCargado = 1;

    public ArchivoTareas(String nombreArchivo) {
        rutaArchivo = Path.of(nombreArchivo);
    }

    public ArrayList<Tarea> cargar() throws PersistenciaException {
        ArrayList<Tarea> tareas = new ArrayList<>();
        if (!Files.exists(rutaArchivo)) {
            proximoIdCargado = 1;
            return tareas;
        }
        try {
            List<String> lineas = Files.readAllLines(rutaArchivo, StandardCharsets.UTF_8);
            int mayorId = 0;
            Integer proximoIdGuardado = null;
            for (int numeroLinea = 0; numeroLinea < lineas.size(); numeroLinea++) {
                String linea = lineas.get(numeroLinea);
                if (linea.isBlank()) continue;
                if (linea.startsWith(MARCA_PROXIMO_ID)) {
                    if (proximoIdGuardado != null || numeroLinea != 0) {
                        throw new PersistenciaException("El contador de IDs está ubicado incorrectamente.", null);
                    }
                    proximoIdGuardado = Integer.parseInt(linea.substring(MARCA_PROXIMO_ID.length()));
                    if (proximoIdGuardado < 1) throw new NumberFormatException();
                    continue;
                }
                String[] campos = linea.split("\\t", -1);
                if (campos.length < 3 || campos.length > 4) {
                    throw new PersistenciaException("Formato inválido en la línea " + (numeroLinea + 1) + ".", null);
                }
                int id = Integer.parseInt(campos[0]);
                if (id < 1) throw new NumberFormatException();
                boolean completada;
                if ("true".equalsIgnoreCase(campos[1])) completada = true;
                else if ("false".equalsIgnoreCase(campos[1])) completada = false;
                else throw new IllegalArgumentException("estado inválido");
                String descripcion = new String(Base64.getDecoder().decode(campos[2]), StandardCharsets.UTF_8);
                LocalDate fecha = null;
                if (campos.length == 4 && !campos[3].isBlank()) fecha = LocalDate.parse(campos[3]);
                tareas.add(new Tarea(id, descripcion, completada, fecha));
                mayorId = Math.max(mayorId, id);
            }
            int calculado = mayorId + 1;
            proximoIdCargado = proximoIdGuardado == null ? calculado : Math.max(proximoIdGuardado, calculado);
            return tareas;
        } catch (IOException | IllegalArgumentException | DateTimeParseException excepcion) {
            throw new PersistenciaException("No se pudo interpretar el archivo " + rutaArchivo + ".", excepcion);
        }
    }

    public int getProximoIdCargado() { return proximoIdCargado; }

    public void guardar(List<Tarea> tareas, int proximoId) throws PersistenciaException {
        ArrayList<String> lineas = new ArrayList<>();
        lineas.add(MARCA_PROXIMO_ID + proximoId);
        for (Tarea tarea : tareas) {
            String descripcion = Base64.getEncoder().encodeToString(
                    tarea.getDescripcion().getBytes(StandardCharsets.UTF_8));
            String fecha = tarea.getFechaVencimiento() == null ? "" : tarea.getFechaVencimiento().toString();
            lineas.add(tarea.getId() + "\t" + tarea.isCompletada() + "\t" + descripcion + "\t" + fecha);
        }
        try {
            Files.write(rutaArchivo, lineas, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException excepcion) {
            throw new PersistenciaException("No se pudo escribir el archivo " + rutaArchivo + ".", excepcion);
        }
    }

    public void exportarCSV(List<Tarea> tareas, String nombreArchivo) throws PersistenciaException {
        ArrayList<String> lineas = new ArrayList<>();
        lineas.add("id,descripcion,fecha_vencimiento,estado");
        for (Tarea tarea : tareas) {
            String descripcion = tarea.getDescripcion().replace("\"", "\"\"");
            String fecha = tarea.getFechaVencimiento() == null ? "" : tarea.getFechaVencimiento().toString();
            String estado = tarea.isCompletada() ? "COMPLETADA" : "PENDIENTE";
            lineas.add(tarea.getId() + ",\"" + descripcion + "\"," + fecha + "," + estado);
        }
        try {
            Files.write(Path.of(nombreArchivo), lineas, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException excepcion) {
            throw new PersistenciaException("No se pudo exportar el archivo " + nombreArchivo + ".", excepcion);
        }
    }
}
