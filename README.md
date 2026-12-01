# Sistema de Gestión de Eventos Académicos

**Proyecto semestral de Programación I – Avance #3**  
Universidad Tecnológica de Panamá (UTP)

## Integrantes
- Christopher Alexis Coronel Cadiz
- Isaaid Caicedo Ebed Chavez
- Garriga Alexander

## Propósito
Sistema académico prototipo, de consola, para administrar eventos, participantes, inscripciones, categorías, espacios, horarios, notificaciones y reportes de asistencia con programación orientada a objetos en Java.

## Qué hay de nuevo en el Avance #3
- `App.java` pasó de ser una demostración a ser **el programa del sistema**: un menú interactivo con inicio de sesión, registro de cuentas y funciones separadas para organizador y participante.
- La verificación automática se separó de `App.java` y ahora vive en `src/test/java/utp/eventos/Pruebas.java`, que se ejecuta de forma independiente.
- Se agregaron getters de solo lectura en `Evento`, `Espacio` y `Categoria` para poder mostrar sus datos en el menú. La lógica de las clases no cambió.
- Se agregó `.gitignore` (excluye `out/` y los `reporte_evento_*.txt`).
- Ahora hay una alterantiva con UI de app.

## Estructura
- `src/main/java/utp/eventos/domain/`: 10 clases del diseño UML con atributos, constructores y métodos.
- `src/main/java/utp/eventos/App.java`: sistema de gestión de eventos por consola (punto de entrada).
- `src/main/java/utp/eventos/utils/IOUtils.java`: utilidad para mostrar mensajes (del Avance #1).
- `src/test/java/utp/eventos/Pruebas.java`: pruebas automáticas independientes, sin librerías externas.
- `docs/Tablas-semestral.docx`: tablas originales del Avance #1.
- `docs/uml/diagrama_clases_eventos.png` y `.dot`: UML original.
- `docs/uml/Diagrama_UML_actualizado.png` y `.dot`: UML actualizado del Avance #2.
- `docs/avance2/Tablas_actualizadas.docx`: Tabla 1 y Tabla 2 del Avance #2.
- `docs/avance2/Resultados_pruebas_paquete.txt`: resultados de compilación y pruebas del Avance #2.

## Clases y relaciones
Las clases son `Usuario`, `Participante`, `Organizador`, `Evento`, `Inscripcion`, `Horario`, `Espacio`, `Categoria`, `Reporte` y `Notificacion`. `Participante` y `Organizador` heredan de `Usuario`.

## Funcionalidades del sistema
**Cuentas:** registro de participantes y organizadores, inicio y cierre de sesión. Las contraseñas se guardan con PBKDF2 (no en texto plano).

**Organizador:**
- Crear y modificar eventos.
- Asignar espacio y horario. El sistema impide cruces de horario en una misma aula y respeta la capacidad del espacio.
- Clasificar eventos por categoría.
- Ver inscritos y registrar asistencia.
- Ver o exportar el reporte de asistencia.
- Crear espacios y categorías.

**Participante:**
- Ver los eventos publicados.
- Inscribirse, con código de acceso, control de cupo y prevención de inscripciones duplicadas.
- Cancelar inscripción, lo que libera el cupo.
- Ver notificaciones y pedir el recordatorio de un evento.
- Actualizar su perfil.

**Usuario de ejemplo (organizador):** `ana@utp.ac.pa` / `clave123`

## Cómo compilar y ejecutar
Requiere JDK 17 o superior. Desde la carpeta principal del repositorio:

**Windows (PowerShell / CMD):**
```bat
mkdir out
javac -encoding UTF-8 -d out src/main/java/utp/eventos/domain/*.java src/main/java/utp/eventos/utils/*.java src/main/java/utp/eventos/App.java src/test/java/utp/eventos/Pruebas.java
java -cp out utp.eventos.App
```

**macOS/Linux:**
```bash
mkdir -p out
javac -encoding UTF-8 -d out src/main/java/utp/eventos/domain/*.java src/main/java/utp/eventos/utils/*.java src/main/java/utp/eventos/App.java src/test/java/utp/eventos/Pruebas.java
java -cp out utp.eventos.App
```

Si en PowerShell el comodín `*.java` no se expande, usa:
```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
```

## Cómo ejecutar las pruebas
Después de compilar:
```
java -cp out utp.eventos.Pruebas
```
Resultado esperado: `Resultado: 6 pasan, 0 fallan.` (el programa termina con código 1 si alguna prueba falla). Las pruebas cubren sesión y permisos, modificación de eventos, cruce de horarios, inscripciones, reportes, cancelación y validaciones.

Al exportar un reporte se crea `reporte_evento_<id>.txt` en la carpeta de ejecución; no debe incluirse en el repositorio (ya está en `.gitignore`).

## Alcance
Prototipo en memoria, sin base de datos ni interfaz gráfica: los datos se pierden al cerrar el programa. Se implementan los escenarios principales del diseño UML para presentación académica. Las correcciones técnicas se infieren del diseño; no se cuenta con las observaciones verbales del profesor por escrito.
