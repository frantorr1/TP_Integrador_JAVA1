# Trabajo Práctico Integrador Final – JAVA Nivel 1 – Aplicación de Gestión de Tareas

## Descripción

Aplicación de consola para gestionar tareas personales. Permite crear, consultar, completar y eliminar tareas, conservar los datos entre ejecuciones y exportarlos a CSV.

## Tecnologías y requisitos

- Java 17 o superior.
- Maven.
- Bibliotecas estándar de Java, sin dependencias externas.

## Estructura de clases

- `Tarea`: modelo encapsulado con ID, descripción, estado y fecha opcional de vencimiento.
- `GestorTareas`: administra el `ArrayList`, genera IDs, valida tareas y ordena los listados.
- `ArchivoTareas`: carga y guarda `tareas.txt` y exporta `tareas.csv`.
- `AppTareas`: menú de consola, lectura de entradas y manejo de excepciones.
- Excepciones personalizadas: controlan descripciones inválidas, IDs inexistentes, tareas ya completadas y errores de persistencia.

## Ejecución en IntelliJ IDEA

1. Abrir la carpeta del proyecto como proyecto Maven.
2. Esperar la sincronización de Maven.
3. Abrir `src/main/java/AppTareas.java`.
4. Ejecutar el método `main`.

## Ejecución desde terminal

Desde la raíz del proyecto:

```text
mvn clean package
java -cp target/classes AppTareas
```

También se puede compilar directamente:

```text
javac -encoding UTF-8 -d out src/main/java/*.java
java -cp out AppTareas
```

## Opciones del menú

1. Agregar una tarea con descripción y fecha opcional en formato `dd/MM/yyyy`.
2. Listar todas las tareas ordenadas por fecha de vencimiento.
3. Eliminar una tarea por ID.
4. Marcar una tarea como completada.
5. Filtrar tareas pendientes o completadas, manteniendo el orden cronológico.
6. Exportar las tareas a `tareas.csv`.
0. Guardar y salir.

## Persistencia en `tareas.txt`

El archivo utiliza texto UTF-8. La primera línea nueva contiene el próximo ID:

```text
#PROXIMO_ID=4
```

Cada tarea se guarda en una línea con campos separados por tabulaciones:

```text
id estado descripcion-en-Base64 fecha-ISO
```

La fecha se guarda como `yyyy-MM-dd`. Un campo vacío representa una tarea sin vencimiento. El formato anterior, con tres campos y sin fecha ni contador, también se puede cargar; en ese caso se calcula inicialmente el mayor ID más uno.

El contador se guarda aunque se eliminen tareas, por lo que un ID nunca se reutiliza. Si la carga falla, el archivo original no se sobrescribe.

## Fechas y orden cronológico

La aplicación valida las fechas con `LocalDate`, `DateTimeFormatter` y `DateTimeParseException`, usando validación estricta del calendario. Las tareas con fecha se ordenan de la más próxima a la más lejana y, ante igualdad, por ID. Las tareas sin fecha aparecen al final y se muestran como `Sin vencimiento`.

## Exportación CSV

La opción 6 genera `tareas.csv` con las columnas `id`, `descripcion`, `fecha_vencimiento` y `estado`. La fecha se exporta en formato ISO y las descripciones se escapan correctamente.

## Validaciones y excepciones

Se controlan números inválidos, opciones inexistentes, descripciones vacías, fechas incorrectas, fechas inexistentes, IDs inexistentes, tareas ya completadas y errores de lectura, escritura o formato del archivo. Las excepciones personalizadas se capturan en la interfaz de consola para evitar cierres inesperados.

Si ocurre un error al guardar, se ofrece reintentar. Si la carga inicial falla, se evita sobrescribir el archivo original.

## Decisiones técnicas

Se utilizaron únicamente clases estándar para mantener el proyecto simple y acorde al nivel del curso. Base64 permite conservar caracteres especiales en las descripciones. El contador de IDs y la fecha se almacenan en el mismo archivo para mantener una persistencia fácil de interpretar y compatible con la entrega anterior.
