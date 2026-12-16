import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;

/** Punto de entrada de la aplicación de consola. */
public class AppTareas {
    private static final String ARCHIVO_TAREAS = "tareas.txt";
    private static final String ARCHIVO_CSV = "tareas.csv";
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    public static void main(String[] args) {
        ArchivoTareas archivo = new ArchivoTareas(ARCHIVO_TAREAS);
        List<Tarea> tareasCargadas = List.of();
        boolean cargaValida = true;
        try {
            tareasCargadas = archivo.cargar();
        } catch (PersistenciaException excepcion) {
            System.out.println("No se pudieron cargar las tareas: " + excepcion.getMessage());
            System.out.println("El archivo original se conservará y no se sobrescribirá.");
            cargaValida = false;
        }

        GestorTareas gestor = new GestorTareas(tareasCargadas, archivo.getProximoIdCargado());
        try (java.util.Scanner scanner = new java.util.Scanner(System.in)) {
            ejecutarMenu(scanner, gestor, archivo, cargaValida);
        }
    }

    private static void ejecutarMenu(java.util.Scanner scanner, GestorTareas gestor,
                                     ArchivoTareas archivo, boolean cargaValida) {
        boolean continuar = true;
        while (continuar) {
            mostrarMenu();
            Integer opcion = leerEntero(scanner, "Seleccione una opción: ");
            if (opcion == null) continue;
            switch (opcion) {
                case 1 -> agregarTarea(scanner, gestor);
                case 2 -> listarTareas(gestor.listarTareas(), "Todas las tareas");
                case 3 -> eliminarTarea(scanner, gestor);
                case 4 -> completarTarea(scanner, gestor);
                case 5 -> filtrarTareas(scanner, gestor);
                case 6 -> exportarCSV(gestor, archivo);
                case 0 -> {
                    if (cargaValida) continuar = !guardarYSalir(scanner, gestor, archivo);
                    else {
                        System.out.println("No se guardaron cambios porque el archivo original no pudo cargarse.");
                        continuar = false;
                    }
                }
                default -> System.out.println("Opción inexistente. Intente nuevamente.");
            }
        }
    }

    private static void mostrarMenu() {
        System.out.println("\n================================");
        System.out.println("   GESTOR DE TAREAS - BBVA");
        System.out.println("================================");
        System.out.println("1. Agregar nueva tarea");
        System.out.println("2. Listar todas las tareas");
        System.out.println("3. Eliminar tarea por ID");
        System.out.println("4. Marcar tarea como completada");
        System.out.println("5. Filtrar tareas pendientes/completadas");
        System.out.println("6. Exportar tareas a CSV");
        System.out.println("0. Salir");
        System.out.println("================================");
    }

    private static void agregarTarea(java.util.Scanner scanner, GestorTareas gestor) {
        System.out.print("Ingrese la descripción: ");
        String descripcion = scanner.nextLine();
        LocalDate fecha = leerFecha(scanner);
        if (fecha == null && !confirmarSinFecha(scanner)) return;
        try {
            Tarea tarea = gestor.agregarTarea(descripcion, fecha);
            System.out.println("Tarea agregada correctamente con ID " + tarea.getId() + ".");
        } catch (DescripcionInvalidaException excepcion) {
            System.out.println(excepcion.getMessage());
        }
    }

    private static LocalDate leerFecha(java.util.Scanner scanner) {
        while (true) {
            System.out.print("Ingrese la fecha de vencimiento (dd/MM/yyyy) o deje vacío para sin vencimiento: ");
            String entrada = scanner.nextLine().trim();
            if (entrada.isEmpty()) return null;
            try {
                return LocalDate.parse(entrada, FORMATO_FECHA);
            } catch (DateTimeParseException excepcion) {
                System.out.println("Fecha inválida. Use el formato dd/MM/yyyy y una fecha existente.");
            }
        }
    }

    private static boolean confirmarSinFecha(java.util.Scanner scanner) {
        System.out.println("La fecha no fue indicada.");
        System.out.print("¿Desea crear la tarea sin vencimiento? (s/n): ");
        return scanner.nextLine().trim().equalsIgnoreCase("s");
    }

    private static void listarTareas(List<Tarea> tareas, String titulo) {
        System.out.println("\n" + titulo + ":");
        if (tareas.isEmpty()) {
            System.out.println("No hay tareas para mostrar.");
            return;
        }
        for (Tarea tarea : tareas) System.out.println(tarea);
    }

    private static void eliminarTarea(java.util.Scanner scanner, GestorTareas gestor) {
        Integer id = leerEntero(scanner, "Ingrese el ID a eliminar: ");
        if (id == null) return;
        try {
            gestor.eliminarPorId(id);
            System.out.println("Tarea eliminada correctamente.");
        } catch (TareaNoEncontradaException excepcion) {
            System.out.println(excepcion.getMessage());
        }
    }

    private static void completarTarea(java.util.Scanner scanner, GestorTareas gestor) {
        Integer id = leerEntero(scanner, "Ingrese el ID a completar: ");
        if (id == null) return;
        try {
            gestor.marcarComoCompletada(id);
            System.out.println("Tarea marcada como completada.");
        } catch (TareaNoEncontradaException | TareaYaCompletadaException excepcion) {
            System.out.println(excepcion.getMessage());
        }
    }

    private static void filtrarTareas(java.util.Scanner scanner, GestorTareas gestor) {
        System.out.println("1. Pendientes");
        System.out.println("2. Completadas");
        Integer filtro = leerEntero(scanner, "Seleccione un filtro: ");
        if (filtro == null || (filtro != 1 && filtro != 2)) {
            System.out.println("Filtro inexistente.");
            return;
        }
        listarTareas(gestor.listarPorEstado(filtro == 2),
                filtro == 2 ? "Tareas completadas" : "Tareas pendientes");
    }

    private static void exportarCSV(GestorTareas gestor, ArchivoTareas archivo) {
        try {
            archivo.exportarCSV(gestor.listarTareas(), ARCHIVO_CSV);
            System.out.println("Tareas exportadas correctamente a " + ARCHIVO_CSV + ".");
        } catch (PersistenciaException excepcion) {
            System.out.println("No se pudo exportar el archivo CSV: " + excepcion.getMessage());
        }
    }

    private static boolean guardarYSalir(java.util.Scanner scanner, GestorTareas gestor, ArchivoTareas archivo) {
        while (true) {
            try {
                archivo.guardar(gestor.listarTareas(), gestor.getProximoId());
                System.out.println("Tareas guardadas. ¡Hasta luego!");
                return true;
            } catch (PersistenciaException excepcion) {
                System.out.println("No se pudieron guardar las tareas: " + excepcion.getMessage());
                System.out.print("¿Desea reintentar el guardado? (s/n): ");
                if (!scanner.nextLine().trim().equalsIgnoreCase("s")) {
                    System.out.println("La aplicación continuará abierta para no perder los cambios.");
                    return false;
                }
            }
        }
    }

    private static Integer leerEntero(java.util.Scanner scanner, String mensaje) {
        System.out.print(mensaje);
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException excepcion) {
            System.out.println("Debe ingresar un número entero válido.");
            return null;
        }
    }
}
