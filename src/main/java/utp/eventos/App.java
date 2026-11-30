package utp.eventos;

import utp.eventos.domain.*;
import utp.eventos.utils.IOUtils;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.function.Function;

/** Sistema de gestion de eventos academicos (consola). */
public class App {
    private static final Scanner IN = new Scanner(System.in);
    private static final List<Usuario> usuarios = new ArrayList<>();
    private static final List<Espacio> espacios = new ArrayList<>();
    private static final List<Categoria> categorias = new ArrayList<>();
    private static final Map<Integer, Reporte> reportes = new HashMap<>();
    private static int sigUsuario = 1, sigOrganizador = 1, sigEvento = 1, sigHorario = 1,
        sigEspacio = 1, sigCategoria = 1;

    public static void main(String[] args) {
        cargarDatosIniciales();
        IOUtils.mostrarMensaje("=== SISTEMA DE GESTION DE EVENTOS ACADEMICOS - UTP ===");
        IOUtils.mostrarMensaje("Usuario de ejemplo -> organizador: ana@utp.ac.pa / clave123");
        try {
            boolean salir = false;
            while (!salir) {
                IOUtils.mostrarMensaje("\n--- MENU PRINCIPAL ---\n  1) Iniciar sesion\n  2) Registrarse\n  0) Salir");
                switch (leerEntero("Opcion: ")) {
                    case 1: ejecutar(App::iniciarSesion); break;
                    case 2: ejecutar(App::registrarse); break;
                    case 0: salir = true; break;
                    default: IOUtils.mostrarMensaje("Opcion invalida.");
                }
            }
            IOUtils.mostrarMensaje("Hasta pronto.");
        } catch (NoSuchElementException fin) {
            IOUtils.mostrarMensaje("\nEntrada finalizada. Hasta pronto.");
        }
    }

    // ---------------------------------------------------------------- datos iniciales
    private static void cargarDatosIniciales() {
        usuarios.add(new Organizador(sigUsuario++, "Ana", "ana@utp.ac.pa", "clave123", true,
            sigOrganizador++, "Facultad de Sistemas"));
        espacios.add(new Espacio(sigEspacio++, "Aula 101", "Edificio A", 40, true));
        espacios.add(new Espacio(sigEspacio++, "Laboratorio 2", "Edificio B", 25, true));
        espacios.add(new Espacio(sigEspacio++, "Auditorio", "Edificio Central", 200, true));
        categorias.add(new Categoria(sigCategoria++, "Tecnologia", "Charlas y talleres tecnicos"));
        categorias.add(new Categoria(sigCategoria++, "Academico", "Eventos academicos"));
        categorias.add(new Categoria(sigCategoria++, "Cultural", "Eventos culturales"));
    }

    // ---------------------------------------------------------------- sesion y registro
    private static void iniciarSesion() {
        String correo = leerTexto("Correo: ");
        String clave = leerTexto("Contrasena: ");
        for (Usuario u : usuarios) {
            if (u.iniciarSesion(correo, clave)) {
                IOUtils.mostrarMensaje("\nBienvenido/a, " + u.getNombre() + " (" + u.getRol() + ")");
                if (u instanceof Organizador) menuOrganizador((Organizador) u);
                else menuParticipante((Participante) u);
                u.cerrarSesion();
                IOUtils.mostrarMensaje("Sesion cerrada.");
                return;
            }
        }
        IOUtils.mostrarMensaje("Correo o contrasena incorrectos.");
    }

    private static void registrarse() {
        IOUtils.mostrarMensaje("Tipo de cuenta:\n  1) Participante\n  2) Organizador");
        int tipo = leerEntero("Opcion: ");
        if (tipo != 1 && tipo != 2) { IOUtils.mostrarMensaje("Opcion invalida."); return; }
        String nombre = leerTexto("Nombre: ");
        String correo = leerTexto("Correo: ");
        if (correoUsado(correo, null)) { IOUtils.mostrarMensaje("Ese correo ya esta registrado."); return; }
        String clave = leerTexto("Contrasena: ");
        if (tipo == 1) {
            String matricula = leerTexto("Matricula/cedula: ");
            String carrera = leerTexto("Carrera: ");
            String telefono = leerTexto("Telefono: ");
            usuarios.add(new Participante(sigUsuario, nombre, correo, clave, true, matricula, carrera, telefono));
        } else {
            String dependencia = leerTexto("Dependencia: ");
            usuarios.add(new Organizador(sigUsuario, nombre, correo, clave, true, sigOrganizador++, dependencia));
        }
        sigUsuario++;
        IOUtils.mostrarMensaje("Cuenta creada. Ya puede iniciar sesion.");
    }

    private static boolean correoUsado(String correo, Usuario excepto) {
        for (Usuario u : usuarios)
            if (u != excepto && u.getCorreo().equalsIgnoreCase(correo.trim())) return true;
        return false;
    }

    // ---------------------------------------------------------------- organizador
    private static void menuOrganizador(Organizador org) {
        boolean salir = false;
        while (!salir) {
            IOUtils.mostrarMensaje("\n--- MENU ORGANIZADOR ---\n"
                + "  1) Crear evento\n  2) Modificar evento\n  3) Ver mis eventos\n"
                + "  4) Asignar espacio\n  5) Asignar horario\n  6) Clasificar en categoria\n"
                + "  7) Ver inscritos\n  8) Registrar asistencia\n  9) Reporte de asistencia\n"
                + " 10) Crear espacio\n 11) Crear categoria\n  0) Cerrar sesion");
            switch (leerEntero("Opcion: ")) {
                case 1: ejecutar(() -> crearEvento(org)); break;
                case 2: ejecutar(() -> modificarEvento(org)); break;
                case 3: ejecutar(() -> verEventos(org)); break;
                case 4: ejecutar(() -> asignarEspacio(org)); break;
                case 5: ejecutar(() -> asignarHorario(org)); break;
                case 6: ejecutar(() -> clasificar(org)); break;
                case 7: ejecutar(() -> verInscritos(org)); break;
                case 8: ejecutar(() -> registrarAsistencia(org)); break;
                case 9: ejecutar(() -> reporte(org)); break;
                case 10: ejecutar(App::crearEspacio); break;
                case 11: ejecutar(App::crearCategoria); break;
                case 0: salir = true; break;
                default: IOUtils.mostrarMensaje("Opcion invalida.");
            }
        }
    }

    private static void crearEvento(Organizador org) {
        String nombre = leerTexto("Nombre del evento: ");
        String descripcion = leerTexto("Descripcion: ");
        LocalDate fecha = leerFecha("Fecha (aaaa-mm-dd): ");
        int cupo = leerEntero("Cupo maximo: ");
        Evento e = new Evento(sigEvento, nombre, descripcion, fecha, cupo, "ABIERTO");
        org.crearEvento(e);
        sigEvento++;
        IOUtils.mostrarMensaje("Evento creado: " + describir(e));
    }

    private static void modificarEvento(Organizador org) {
        Evento e = elegirEvento(org);
        if (e == null) return;
        IOUtils.mostrarMensaje("(Deje vacio para conservar el valor actual)");
        String nombre = leerOpcional("Nombre [" + e.getNombre() + "]: ", e.getNombre());
        String descripcion = leerOpcional("Descripcion [" + e.getDescripcion() + "]: ", e.getDescripcion());
        LocalDate fecha = leerFechaOpcional("Fecha [" + e.getFecha() + "]: ", e.getFecha());
        int cupo = leerEnteroOpcional("Cupo [" + e.getCupoMaximo() + "]: ", e.getCupoMaximo());
        String estado = leerOpcional("Estado ABIERTO/CERRADO [" + e.getEstado() + "]: ", e.getEstado());
        org.modificarEvento(new Evento(e.getIdEvento(), nombre, descripcion, fecha, cupo, estado));
        IOUtils.mostrarMensaje("Evento actualizado: " + describir(e));
    }

    private static void verEventos(Organizador org) {
        if (org.getEventos().isEmpty()) { IOUtils.mostrarMensaje("No tiene eventos creados."); return; }
        for (Evento e : org.getEventos()) IOUtils.mostrarMensaje("  " + describir(e));
    }

    private static void asignarEspacio(Organizador org) {
        Evento e = elegirEvento(org);
        if (e == null) return;
        Espacio esp = elegir("Espacios:", espacios,
            s -> s.getNombre() + " - " + s.getUbicacion() + " (capacidad " + s.getCapacidad() + ")");
        if (esp == null) return;
        seleccionar(org, e);
        org.asignarEspacio(esp);
        IOUtils.mostrarMensaje("Espacio asignado: " + esp.getNombre());
    }

    private static void asignarHorario(Organizador org) {
        Evento e = elegirEvento(org);
        if (e == null) return;
        IOUtils.mostrarMensaje("Fecha del evento: " + e.getFecha());
        LocalTime ini = leerHora("Hora de inicio (hh:mm): ");
        LocalTime fin = leerHora("Hora de fin (hh:mm): ");
        Horario h = new Horario(sigHorario, e.getFecha(), ini, fin);
        seleccionar(org, e);
        org.asignarHorario(h);
        sigHorario++;
        IOUtils.mostrarMensaje("Horario asignado: " + ini + " - " + fin);
    }

    private static void clasificar(Organizador org) {
        Evento e = elegirEvento(org);
        if (e == null) return;
        Categoria c = elegir("Categorias:", categorias, Categoria::getNombre);
        if (c == null) return;
        c.clasificarEvento(e);
        IOUtils.mostrarMensaje("Evento clasificado en: " + c.getNombre());
    }

    private static void verInscritos(Organizador org) {
        Evento e = elegirEvento(org);
        if (e == null) return;
        if (e.getInscripciones().isEmpty()) { IOUtils.mostrarMensaje("Sin inscripciones."); return; }
        for (Inscripcion i : e.getInscripciones())
            IOUtils.mostrarMensaje("  " + i.getParticipante().getNombre() + " | " + i.getEstado()
                + " | codigo: " + (i.getCodigoAcceso() == null ? "-" : i.getCodigoAcceso()));
    }

    private static void registrarAsistencia(Organizador org) {
        Evento e = elegirEvento(org);
        if (e == null) return;
        List<Participante> confirmados = new ArrayList<>();
        for (Inscripcion i : e.getInscripciones())
            if (i.estaConfirmada()) confirmados.add((Participante) i.getParticipante());
        Participante p = elegir("Inscritos confirmados:", confirmados, Participante::getNombre);
        if (p == null) return;
        reporteDe(e).registrarAsistencia(p);
        IOUtils.mostrarMensaje("Asistencia registrada para " + p.getNombre());
    }

    private static void reporte(Organizador org) {
        Evento e = elegirEvento(org);
        if (e == null) return;
        Reporte r = reporteDe(e);
        IOUtils.mostrarMensaje(r.generarReporteAsistencia(e));
        if (leerTexto("Exportar a archivo? (s/n): ").equalsIgnoreCase("s")) {
            r.exportar();
            IOUtils.mostrarMensaje("Reporte guardado en reporte_evento_" + e.getIdEvento() + ".txt");
        }
    }

    private static void crearEspacio() {
        String nombre = leerTexto("Nombre del espacio: ");
        String ubicacion = leerTexto("Ubicacion: ");
        int capacidad = leerEntero("Capacidad: ");
        espacios.add(new Espacio(sigEspacio++, nombre, ubicacion, capacidad, true));
        IOUtils.mostrarMensaje("Espacio creado.");
    }

    private static void crearCategoria() {
        String nombre = leerTexto("Nombre de la categoria: ");
        String descripcion = leerTexto("Descripcion: ");
        categorias.add(new Categoria(sigCategoria++, nombre, descripcion));
        IOUtils.mostrarMensaje("Categoria creada.");
    }

    private static Reporte reporteDe(Evento e) {
        return reportes.computeIfAbsent(e.getIdEvento(), k -> e.generarReporte());
    }

    /** modificarEvento con el mismo objeto solo lo deja como evento seleccionado. */
    private static void seleccionar(Organizador org, Evento e) { org.modificarEvento(e); }

    private static Evento elegirEvento(Organizador org) {
        return elegir("Sus eventos:", org.getEventos(), App::describir);
    }

    // ---------------------------------------------------------------- participante
    private static void menuParticipante(Participante p) {
        boolean salir = false;
        while (!salir) {
            IOUtils.mostrarMensaje("\n--- MENU PARTICIPANTE ---\n"
                + "  1) Ver eventos disponibles\n  2) Inscribirme a un evento\n  3) Mis inscripciones\n"
                + "  4) Cancelar inscripcion\n  5) Mis notificaciones\n  6) Recordatorio de un evento\n"
                + "  7) Actualizar perfil\n  0) Cerrar sesion");
            switch (leerEntero("Opcion: ")) {
                case 1: ejecutar(() -> listarEventos(p)); break;
                case 2: ejecutar(() -> inscribirse(p)); break;
                case 3: ejecutar(() -> misInscripciones(p)); break;
                case 4: ejecutar(() -> cancelar(p)); break;
                case 5: ejecutar(() -> notificaciones(p)); break;
                case 6: ejecutar(() -> recordatorio(p)); break;
                case 7: ejecutar(() -> actualizarPerfil(p)); break;
                case 0: salir = true; break;
                default: IOUtils.mostrarMensaje("Opcion invalida.");
            }
        }
    }

    private static void listarEventos(Participante p) {
        if (p.consultarEventos().isEmpty()) { IOUtils.mostrarMensaje("No hay eventos publicados."); return; }
        for (Evento e : p.consultarEventos()) IOUtils.mostrarMensaje("  " + describir(e));
    }

    private static void inscribirse(Participante p) {
        Evento e = elegir("Eventos:", p.consultarEventos(), App::describir);
        if (e == null) return;
        Inscripcion i = p.inscribirse(e);
        IOUtils.mostrarMensaje("Inscripcion confirmada. Codigo de acceso: " + i.getCodigoAcceso());
    }

    private static List<Inscripcion> inscripcionesDe(Participante p) {
        List<Inscripcion> lista = new ArrayList<>();
        for (Evento e : p.consultarEventos())
            for (Inscripcion i : e.getInscripciones())
                if (i.getParticipante().getId() == p.getId()) lista.add(i);
        return lista;
    }

    private static void misInscripciones(Participante p) {
        List<Inscripcion> lista = inscripcionesDe(p);
        if (lista.isEmpty()) { IOUtils.mostrarMensaje("No tiene inscripciones."); return; }
        for (Inscripcion i : lista)
            IOUtils.mostrarMensaje("  " + i.getEvento().getNombre() + " | " + i.getEstado()
                + " | codigo: " + (i.getCodigoAcceso() == null ? "-" : i.getCodigoAcceso()));
    }

    private static void cancelar(Participante p) {
        List<Inscripcion> activas = new ArrayList<>();
        for (Inscripcion i : inscripcionesDe(p)) if (i.estaConfirmada()) activas.add(i);
        Inscripcion i = elegir("Inscripciones activas:", activas, x -> x.getEvento().getNombre());
        if (i == null) return;
        p.cancelarInscripcion(i);
        IOUtils.mostrarMensaje("Inscripcion cancelada.");
    }

    private static void notificaciones(Participante p) {
        boolean hay = false;
        for (Inscripcion i : inscripcionesDe(p)) {
            for (Notificacion n : i.getNotificaciones()) {
                hay = true;
                IOUtils.mostrarMensaje("  " + (n.isLeida() ? "" : "[NUEVA] ") + n.getFechaEnvio() + " - " + n.getMensaje());
                n.marcarComoLeida();
            }
        }
        if (!hay) IOUtils.mostrarMensaje("No tiene notificaciones.");
    }

    private static void recordatorio(Participante p) {
        List<Evento> mios = new ArrayList<>();
        for (Inscripcion i : inscripcionesDe(p)) if (i.estaConfirmada()) mios.add(i.getEvento());
        Evento e = elegir("Sus eventos confirmados:", mios, App::describir);
        if (e == null) return;
        Notificacion n = new Notificacion(0, "-", "RECORDATORIO");
        n.generarAlertaEventoProximo(e);
        IOUtils.mostrarMensaje("  " + n.getMensaje());
    }

    private static void actualizarPerfil(Participante p) {
        IOUtils.mostrarMensaje("(Deje vacio para conservar el valor actual)");
        String nombre = leerOpcional("Nombre [" + p.getNombre() + "]: ", p.getNombre());
        String correo = leerOpcional("Correo [" + p.getCorreo() + "]: ", p.getCorreo());
        if (correoUsado(correo, p)) { IOUtils.mostrarMensaje("Ese correo ya esta registrado."); return; }
        p.actualizarPerfil(nombre, correo);
        IOUtils.mostrarMensaje("Perfil actualizado.");
    }

    // ---------------------------------------------------------------- presentacion
    private static String describir(Evento e) {
        return "[" + e.getIdEvento() + "] " + e.getNombre() + " | " + e.getFecha()
            + " | " + e.getEstado()
            + " | cupos " + e.contarConfirmadas() + "/" + e.getCupoMaximo()
            + " | espacio: " + (e.getEspacio() == null ? "sin asignar" : e.getEspacio().getNombre())
            + " | horario: " + (e.getHorario() == null ? "sin asignar"
                : e.getHorario().getHoraInicio() + "-" + e.getHorario().getHoraFin())
            + " | categoria: " + (e.getCategoria() == null ? "-" : e.getCategoria().getNombre());
    }

    private static <T> T elegir(String titulo, List<T> lista, Function<T, String> texto) {
        if (lista.isEmpty()) { IOUtils.mostrarMensaje("No hay elementos disponibles."); return null; }
        IOUtils.mostrarMensaje(titulo);
        for (int i = 0; i < lista.size(); i++)
            IOUtils.mostrarMensaje("  " + (i + 1) + ") " + texto.apply(lista.get(i)));
        int n = leerEntero("Numero (0 para cancelar): ");
        return (n < 1 || n > lista.size()) ? null : lista.get(n - 1);
    }

    /** Ejecuta una accion mostrando los errores de validacion sin cerrar el programa. */
    private static void ejecutar(Runnable accion) {
        try { accion.run(); }
        catch (NoSuchElementException fin) { throw fin; }
        catch (RuntimeException ex) { IOUtils.mostrarMensaje("Error: " + ex.getMessage()); }
    }

    // ---------------------------------------------------------------- lectura de datos
    private static String leerTexto(String msg) {
        System.out.print(msg);
        return IN.nextLine().trim();
    }
    private static String leerOpcional(String msg, String actual) {
        String t = leerTexto(msg);
        return t.isEmpty() ? actual : t;
    }
    private static int leerEntero(String msg) {
        while (true) {
            try { return Integer.parseInt(leerTexto(msg)); }
            catch (NumberFormatException ex) { IOUtils.mostrarMensaje("Ingrese un numero valido."); }
        }
    }
    private static int leerEnteroOpcional(String msg, int actual) {
        while (true) {
            String t = leerTexto(msg);
            if (t.isEmpty()) return actual;
            try { return Integer.parseInt(t); }
            catch (NumberFormatException ex) { IOUtils.mostrarMensaje("Ingrese un numero valido."); }
        }
    }
    private static LocalDate leerFecha(String msg) {
        while (true) {
            try { return LocalDate.parse(leerTexto(msg)); }
            catch (DateTimeParseException ex) { IOUtils.mostrarMensaje("Formato invalido. Ejemplo: 2026-12-15"); }
        }
    }
    private static LocalDate leerFechaOpcional(String msg, LocalDate actual) {
        while (true) {
            String t = leerTexto(msg);
            if (t.isEmpty()) return actual;
            try { return LocalDate.parse(t); }
            catch (DateTimeParseException ex) { IOUtils.mostrarMensaje("Formato invalido. Ejemplo: 2026-12-15"); }
        }
    }
    private static LocalTime leerHora(String msg) {
        while (true) {
            try { return LocalTime.parse(leerTexto(msg)); }
            catch (DateTimeParseException ex) { IOUtils.mostrarMensaje("Formato invalido. Ejemplo: 09:30"); }
        }
    }
}
