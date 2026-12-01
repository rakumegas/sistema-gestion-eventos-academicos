package utp.eventos;

import utp.eventos.domain.*;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Verificacion automatica independiente de App.java (sin librerias externas).
 * Ejecutar: java -cp out utp.eventos.Pruebas   (termina con codigo 1 si algo falla)
 */
public class Pruebas {
    private static final LocalDate FECHA = LocalDate.of(2026, 11, 15);
    private static int ok = 0, fallos = 0;

    interface Prueba { void run() throws Exception; }

    static void check(boolean c, String m) { if (!c) throw new AssertionError(m); }
    static void lanza(Class<? extends Throwable> t, Prueba p, String m) {
        try { p.run(); }
        catch (Throwable ex) { if (t.isInstance(ex)) return; throw new AssertionError(m + " (lanzo " + ex + ")"); }
        throw new AssertionError(m + " (no lanzo " + t.getSimpleName() + ")");
    }
    static void ejecutar(String nombre, Prueba p) {
        try { p.run(); ok++; System.out.println("PASA  - " + nombre); }
        catch (Throwable ex) { fallos++; System.out.println("FALLA - " + nombre + ": " + ex.getMessage()); }
    }

    static Organizador organizador() {
        return new Organizador(1, "Ana", "ana@utp.ac.pa", "clave123", true, 101, "Sistemas");
    }
    static Participante participante(int id) {
        return new Participante(id, "Luis", "luis" + id + "@utp.ac.pa", "abc123", true,
            "8-123", "Ciberseguridad", "6000-0000");
    }
    static Horario horario(int id, int hi, int hf) {
        return new Horario(id, FECHA, LocalTime.of(hi, 0), LocalTime.of(hf, 0));
    }

    public static void main(String[] args) {
        ejecutar("Sesion y permisos", () -> {
            Organizador o = organizador();
            check(!o.iniciarSesion("ana@utp.ac.pa", "mala"), "clave incorrecta aceptada");
            check(o.iniciarSesion("ana@utp.ac.pa", "clave123"), "login");
            check(o.tieneAcceso(), "acceso");
            o.cerrarSesion();
            check(!o.tieneAcceso(), "cierre de sesion");
        });
        ejecutar("Clasificacion y modificacion de evento", () -> {
            Organizador o = organizador();
            Categoria c = new Categoria(1, "Tecnologia", "Charlas");
            Evento e = new Evento(100, "Charla Java", "POO", FECHA, 2, "ABIERTO");
            o.crearEvento(e);
            c.clasificarEvento(e);
            check(c.obtenerEventos().contains(e), "clasificacion");
            o.modificarEvento(new Evento(100, "Charla nueva", "POO2", FECHA, 2, "ABIERTO"));
            check("Charla nueva".equals(e.getNombre()), "modificacion");
        });
        ejecutar("Espacio: reutilizable sin solapamiento y conflicto detectado", () -> {
            Organizador o = organizador();
            Espacio aula = new Espacio(1, "Aula", "A", 40, true);
            Evento e1 = new Evento(110, "E1", "d", FECHA, 2, "ABIERTO");
            Evento e2 = new Evento(111, "E2", "d", FECHA, 2, "ABIERTO");
            Evento e3 = new Evento(112, "E3", "d", FECHA, 2, "ABIERTO");
            o.crearEvento(e1); o.asignarEspacio(aula); o.asignarHorario(horario(1, 9, 11));
            o.crearEvento(e2); o.asignarHorario(horario(2, 11, 12)); o.asignarEspacio(aula);
            check(e2.getEspacio() == aula, "reutilizar aula");
            o.crearEvento(e3); o.asignarHorario(horario(3, 10, 11));
            lanza(IllegalStateException.class, () -> o.asignarEspacio(aula), "cruce no detectado");
            lanza(IllegalStateException.class,
                () -> e1.getHorario().modificarHorario(LocalTime.of(10, 0), LocalTime.of(12, 0)),
                "cambio de horario con choque");
        });
        ejecutar("Inscripcion: confirma, notifica, evita duplicados y cupo lleno", () -> {
            Organizador o = organizador();
            Evento e = new Evento(120, "E", "d", FECHA, 1, "ABIERTO");
            o.crearEvento(e);
            Participante p = participante(20);
            check(p.consultarEventos().contains(e), "catalogo");
            Inscripcion i = p.inscribirse(e);
            check(i.estaConfirmada() && i.getCodigoAcceso() != null, "confirmacion");
            check(i.getNotificaciones().size() == 1
                && i.getNotificaciones().get(0).getFechaEnvio() != null, "notificacion");
            lanza(IllegalStateException.class, () -> p.inscribirse(e), "duplicado");
            lanza(IllegalStateException.class, () -> participante(21).inscribirse(e), "cupo lleno");
        });
        ejecutar("Reporte y cancelacion", () -> {
            Organizador o = organizador();
            Evento e = new Evento(130, "E", "d", FECHA, 2, "ABIERTO");
            o.crearEvento(e);
            Participante p = participante(30);
            Inscripcion i = p.inscribirse(e);
            Reporte r = e.generarReporte();
            r.registrarAsistencia(p);
            check(r.calcularPorcentajeAsistencia() == 100.0, "porcentaje");
            lanza(IllegalArgumentException.class, () -> r.registrarAsistencia(participante(31)),
                "asistencia sin inscripcion");
            check(r.generarReporteAsistencia(e).contains("Asistentes: 1"), "texto del reporte");
            p.cancelarInscripcion(i);
            check(i.estaCancelada() && e.validarCupo(), "cancelacion");
            check(i.getNotificaciones().size() == 2, "notificacion de cancelacion");
        });
        ejecutar("Validaciones de constructores", () -> {
            lanza(IllegalArgumentException.class, () -> new Evento(1, " ", "d", FECHA, 1, "ABIERTO"), "nombre vacio");
            lanza(IllegalArgumentException.class, () -> new Evento(1, "n", "d", FECHA, 0, "ABIERTO"), "cupo 0");
            lanza(IllegalArgumentException.class, () -> new Espacio(1, "a", "b", 0, true), "capacidad 0");
            lanza(IllegalArgumentException.class,
                () -> new Horario(1, FECHA, LocalTime.of(12, 0), LocalTime.of(10, 0)), "horas invertidas");
        });
        System.out.println("\nResultado: " + ok + " pasan, " + fallos + " fallan.");
        if (fallos > 0) System.exit(1);
    }
}
