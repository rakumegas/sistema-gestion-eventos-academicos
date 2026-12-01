package utp.eventos;

import utp.eventos.domain.*;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Interfaz grafica (Swing) del sistema de eventos academicos.
 * Es independiente de App.java (la version de consola): tiene su propio main.
 * Ejecutar: java -cp out utp.eventos.Main
 */
public class Main extends JFrame {
    // ---------------------------------------------------------- datos propios de la interfaz
    private static final List<Usuario> usuarios = new ArrayList<>();
    private static final List<Espacio> espacios = new ArrayList<>();
    private static final List<Categoria> categorias = new ArrayList<>();
    private static final Map<Integer, Reporte> reportes = new HashMap<>();
    private static int sigUsuario = 1, sigOrganizador = 1, sigEvento = 1, sigHorario = 1,
        sigEspacio = 1, sigCategoria = 1;

    public static void main(String[] args) {
        cargarDatosIniciales();
        SwingUtilities.invokeLater(Main::iniciar);
    }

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

    // ---------------------------------------------------------- reglas de negocio de la interfaz
    private static boolean correoUsado(String correo, Usuario excepto) {
        for (Usuario u : usuarios)
            if (u != excepto && u.getCorreo().equalsIgnoreCase(correo.trim())) return true;
        return false;
    }

    /** La fecha no puede ser anterior a hoy y no puede repetirse el mismo evento (nombre + fecha). */
    private static void validarEvento(String nombre, LocalDate fecha, Evento actual) {
        if ((actual == null || !fecha.equals(actual.getFecha())) && fecha.isBefore(LocalDate.now()))
            throw new IllegalArgumentException("La fecha no puede ser anterior a hoy (" + LocalDate.now() + ").");
        for (Usuario u : usuarios) {
            if (!(u instanceof Organizador)) continue;
            for (Evento e : ((Organizador) u).getEventos())
                if (e != actual && e.getNombre().equalsIgnoreCase(nombre.trim()) && e.getFecha().equals(fecha))
                    throw new IllegalArgumentException("Ya existe un evento con ese nombre en esa fecha.");
        }
    }

    private static void validarEspacio(String nombre) {
        for (Espacio e : espacios)
            if (e.getNombre().equalsIgnoreCase(nombre.trim()))
                throw new IllegalArgumentException("Ya existe un espacio con ese nombre.");
    }

    private static void validarCategoria(String nombre) {
        for (Categoria c : categorias)
            if (c.getNombre().equalsIgnoreCase(nombre.trim()))
                throw new IllegalArgumentException("Ya existe una categoria con ese nombre.");
    }

    private static Reporte reporteDe(Evento e) {
        return reportes.computeIfAbsent(e.getIdEvento(), k -> e.generarReporte());
    }

    /** modificarEvento con el mismo objeto solo lo deja como evento seleccionado. */
    private static void seleccionar(Organizador org, Evento e) { org.modificarEvento(e); }

    private static List<Inscripcion> inscripcionesDe(Participante p) {
        List<Inscripcion> lista = new ArrayList<>();
        for (Evento e : p.consultarEventos())
            for (Inscripcion i : e.getInscripciones())
                if (i.getParticipante().getId() == p.getId()) lista.add(i);
        return lista;
    }

    private static String describir(Evento e) {
        return "[" + e.getIdEvento() + "] " + e.getNombre() + " | " + e.getFecha() + " | " + e.getEstado()
            + " | cupos " + e.contarConfirmadas() + "/" + e.getCupoMaximo();
    }

    // ---------------------------------------------------------- ventana
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final JTextField txtCorreo = new JTextField(20);
    private final JPasswordField txtClave = new JPasswordField(20);
    private JPanel sesion;

    static void iniciar() {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignorada) { /* se usa el aspecto por defecto */ }
        new Main().setVisible(true);
    }

    Main() {
        super("Gestion de Eventos Academicos - UTP");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        root.add(panelLogin(), "login");
        add(root);
        setSize(1100, 600);
        setLocationRelativeTo(null);
    }

    // ---------------------------------------------------------- login y registro
    private JPanel panelLogin() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.gridwidth = 2; c.gridx = 0; c.gridy = 0;
        JLabel titulo = new JLabel("Gestion de Eventos Academicos - UTP", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 20f));
        p.add(titulo, c);
        c.gridwidth = 1; c.gridy = 1; c.gridx = 0; p.add(new JLabel("Correo:"), c);
        c.gridx = 1; p.add(txtCorreo, c);
        c.gridy = 2; c.gridx = 0; p.add(new JLabel("Contrasena:"), c);
        c.gridx = 1; p.add(txtClave, c);
        JButton entrar = new JButton("Iniciar sesion");
        JButton registro = new JButton("Registrarse");
        entrar.addActionListener(e -> accion(this::login));
        registro.addActionListener(e -> accion(this::registrarse));
        txtClave.addActionListener(e -> accion(this::login));
        JPanel botones = new JPanel(new GridLayout(1, 2, 8, 0));
        botones.add(entrar); botones.add(registro);
        c.gridy = 3; c.gridx = 0; c.gridwidth = 2; p.add(botones, c);
        JLabel ayuda = new JLabel("Ejemplo -> organizador: ana@utp.ac.pa / clave123", SwingConstants.CENTER);
        c.gridy = 4; p.add(ayuda, c);
        return p;
    }

    private void login() {
        String correo = txtCorreo.getText().trim();
        String clave = new String(txtClave.getPassword());
        for (Usuario u : usuarios) {
            if (u.iniciarSesion(correo, clave)) {
                txtClave.setText("");
                abrirSesion(u);
                return;
            }
        }
        error("Correo o contrasena incorrectos.");
    }

    private void registrarse() {
        JComboBox<String> tipo = new JComboBox<>(new String[]{"Participante", "Organizador"});
        JTextField nombre = new JTextField(), correo = new JTextField();
        JPasswordField clave = new JPasswordField();
        JTextField extra1 = new JTextField(), extra2 = new JTextField(), extra3 = new JTextField();
        if (!form("Registrarse",
            new String[]{"Tipo de cuenta", "Nombre", "Correo", "Contrasena",
                "Matricula/cedula (participante)", "Carrera (participante)", "Telefono (participante)"},
            new JComponent[]{tipo, nombre, correo, clave, extra1, extra2, extra3})) return;
        if (correoUsado(correo.getText(), null)) throw new IllegalStateException("Ese correo ya esta registrado.");
        if (tipo.getSelectedIndex() == 0) {
            usuarios.add(new Participante(sigUsuario, nombre.getText(), correo.getText(),
                new String(clave.getPassword()), true, extra1.getText(), extra2.getText(), extra3.getText()));
        } else {
            String dep = JOptionPane.showInputDialog(this, "Dependencia:");
            if (dep == null) return;
            usuarios.add(new Organizador(sigUsuario, nombre.getText(), correo.getText(),
                new String(clave.getPassword()), true, sigOrganizador++, dep));
        }
        sigUsuario++;
        info("Cuenta creada. Ya puede iniciar sesion.");
    }

    private void abrirSesion(Usuario u) {
        if (sesion != null) root.remove(sesion);
        sesion = new JPanel(new BorderLayout());
        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(new EmptyBorder(8, 10, 8, 10));
        JLabel saludo = new JLabel("Bienvenido/a, " + u.getNombre() + " (" + u.getRol() + ")");
        saludo.setFont(saludo.getFont().deriveFont(Font.BOLD, 14f));
        JButton salir = new JButton("Cerrar sesion");
        salir.addActionListener(e -> { u.cerrarSesion(); cards.show(root, "login"); });
        top.add(saludo, BorderLayout.WEST);
        top.add(salir, BorderLayout.EAST);
        sesion.add(top, BorderLayout.NORTH);
        sesion.add(u instanceof Organizador ? panelOrganizador((Organizador) u)
            : panelParticipante((Participante) u), BorderLayout.CENTER);
        root.add(sesion, "sesion");
        cards.show(root, "sesion");
        root.revalidate();
        root.repaint();
    }

    // ---------------------------------------------------------- organizador
    private JPanel panelOrganizador(Organizador org) {
        DefaultTableModel m = modelo("ID", "Nombre", "Fecha", "Estado", "Cupos", "Espacio", "Horario", "Categoria");
        JTable t = tabla(m);
        Runnable refrescar = () -> {
            m.setRowCount(0);
            for (Evento e : org.getEventos()) m.addRow(fila(e));
        };
        Supplier<Evento> sel = () -> {
            int r = t.getSelectedRow();
            if (r < 0) throw new IllegalStateException("Seleccione un evento de la tabla.");
            return org.getEventos().get(r);
        };

        JPanel botones = new JPanel(new GridLayout(2, 0, 6, 6));
        botones.setBorder(new EmptyBorder(8, 8, 8, 8));
        botones.add(boton("Crear evento", () -> {
            JTextField n = new JTextField(), d = new JTextField(),
                f = new JTextField(LocalDate.now().plusDays(7).toString()), c = new JTextField("30");
            if (!form("Crear evento", new String[]{"Nombre", "Descripcion", "Fecha (aaaa-mm-dd)", "Cupo maximo"},
                new JComponent[]{n, d, f, c})) return;
            LocalDate fec = fecha(f.getText());
            validarEvento(n.getText(), fec, null);
            Evento e = new Evento(sigEvento, n.getText(), d.getText(), fec, entero(c.getText()), "ABIERTO");
            org.crearEvento(e);
            sigEvento++;
            refrescar.run();
        }));
        botones.add(boton("Modificar evento", () -> {
            Evento e = sel.get();
            JTextField n = new JTextField(e.getNombre()), d = new JTextField(e.getDescripcion()),
                f = new JTextField(e.getFecha().toString()), c = new JTextField("" + e.getCupoMaximo());
            JComboBox<String> estado = new JComboBox<>(new String[]{"ABIERTO", "CERRADO"});
            estado.setSelectedItem(e.getEstado().toUpperCase());
            if (!form("Modificar evento", new String[]{"Nombre", "Descripcion", "Fecha", "Cupo", "Estado"},
                new JComponent[]{n, d, f, c, estado})) return;
            LocalDate fec = fecha(f.getText());
            validarEvento(n.getText(), fec, e);
            org.modificarEvento(new Evento(e.getIdEvento(), n.getText(), d.getText(), fec,
                entero(c.getText()), (String) estado.getSelectedItem()));
            refrescar.run();
        }));
        botones.add(boton("Asignar espacio", () -> {
            Evento e = sel.get();
            Espacio esp = elegirCombo("Asignar espacio", espacios,
                s -> s.getNombre() + " - " + s.getUbicacion() + " (cap. " + s.getCapacidad() + ")");
            if (esp == null) return;
            seleccionar(org, e);
            org.asignarEspacio(esp);
            refrescar.run();
        }));
        botones.add(boton("Asignar horario", () -> {
            Evento e = sel.get();
            JTextField ini = new JTextField("09:00"), fin = new JTextField("11:00");
            if (!form("Horario (fecha del evento: " + e.getFecha() + ")",
                new String[]{"Hora inicio (hh:mm)", "Hora fin (hh:mm)"}, new JComponent[]{ini, fin})) return;
            Horario h = new Horario(sigHorario, e.getFecha(), hora(ini.getText()), hora(fin.getText()));
            seleccionar(org, e);
            org.asignarHorario(h);
            sigHorario++;
            refrescar.run();
        }));
        botones.add(boton("Clasificar", () -> {
            Evento e = sel.get();
            Categoria c = elegirCombo("Categoria", categorias, Categoria::getNombre);
            if (c == null) return;
            c.clasificarEvento(e);
            refrescar.run();
        }));
        botones.add(boton("Ver inscritos", () -> {
            Evento e = sel.get();
            StringBuilder sb = new StringBuilder();
            for (Inscripcion i : e.getInscripciones())
                sb.append(i.getParticipante().getNombre()).append(" | ").append(i.getEstado())
                    .append(" | codigo: ").append(i.getCodigoAcceso() == null ? "-" : i.getCodigoAcceso()).append('\n');
            texto("Inscritos - " + e.getNombre(), sb.length() == 0 ? "Sin inscripciones." : sb.toString());
        }));
        botones.add(boton("Registrar asistencia", () -> {
            Evento e = sel.get();
            List<Participante> confirmados = new ArrayList<>();
            for (Inscripcion i : e.getInscripciones())
                if (i.estaConfirmada()) confirmados.add((Participante) i.getParticipante());
            Participante p = elegirCombo("Inscritos confirmados", confirmados, Participante::getNombre);
            if (p == null) return;
            reporteDe(e).registrarAsistencia(p);
            info("Asistencia registrada para " + p.getNombre());
        }));
        botones.add(boton("Reporte de asistencia", () -> {
            Evento e = sel.get();
            Reporte r = reporteDe(e);
            texto("Reporte - " + e.getNombre(), r.generarReporteAsistencia(e));
            if (JOptionPane.showConfirmDialog(this, "Exportar a archivo?", "Exportar",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                r.exportar();
                info("Reporte guardado en reporte_evento_" + e.getIdEvento() + ".txt");
            }
        }));
        botones.add(boton("Crear espacio", () -> {
            JTextField n = new JTextField(), u = new JTextField(), c = new JTextField("30");
            if (!form("Crear espacio", new String[]{"Nombre", "Ubicacion", "Capacidad"},
                new JComponent[]{n, u, c})) return;
            validarEspacio(n.getText());
            espacios.add(new Espacio(sigEspacio, n.getText(), u.getText(), entero(c.getText()), true));
            sigEspacio++;
            info("Espacio creado.");
        }));
        botones.add(boton("Crear categoria", () -> {
            JTextField n = new JTextField(), d = new JTextField();
            if (!form("Crear categoria", new String[]{"Nombre", "Descripcion"}, new JComponent[]{n, d})) return;
            validarCategoria(n.getText());
            categorias.add(new Categoria(sigCategoria, n.getText(), d.getText()));
            sigCategoria++;
            info("Categoria creada.");
        }));
        botones.add(boton("Actualizar tabla", refrescar));

        JPanel p = new JPanel(new BorderLayout());
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createTitledBorder("Mis eventos"));
        p.add(sp, BorderLayout.CENTER);
        p.add(botones, BorderLayout.SOUTH);
        refrescar.run();
        return p;
    }

    // ---------------------------------------------------------- participante
    private JPanel panelParticipante(Participante p) {
        DefaultTableModel mEv = modelo("ID", "Nombre", "Fecha", "Estado", "Cupos", "Espacio", "Horario", "Categoria");
        DefaultTableModel mIn = modelo("Evento", "Estado", "Codigo de acceso");
        JTable tEv = tabla(mEv), tIn = tabla(mIn);
        Runnable refrescar = () -> {
            mEv.setRowCount(0);
            for (Evento e : p.consultarEventos()) mEv.addRow(fila(e));
            mIn.setRowCount(0);
            for (Inscripcion i : inscripcionesDe(p))
                mIn.addRow(new Object[]{i.getEvento().getNombre(), i.getEstado(),
                    i.getCodigoAcceso() == null ? "-" : i.getCodigoAcceso()});
        };

        JPanel botones = new JPanel(new GridLayout(1, 0, 6, 6));
        botones.setBorder(new EmptyBorder(8, 8, 8, 8));
        botones.add(boton("Inscribirme al evento seleccionado", () -> {
            int r = tEv.getSelectedRow();
            if (r < 0) throw new IllegalStateException("Seleccione un evento de la tabla superior.");
            Inscripcion i = p.inscribirse(p.consultarEventos().get(r));
            refrescar.run();
            info("Inscripcion confirmada. Codigo de acceso: " + i.getCodigoAcceso());
        }));
        botones.add(boton("Cancelar inscripcion seleccionada", () -> {
            int r = tIn.getSelectedRow();
            if (r < 0) throw new IllegalStateException("Seleccione una inscripcion de la tabla inferior.");
            Inscripcion i = inscripcionesDe(p).get(r);
            if (!i.estaConfirmada()) throw new IllegalStateException("Esa inscripcion ya no esta activa.");
            p.cancelarInscripcion(i);
            refrescar.run();
        }));
        botones.add(boton("Mis notificaciones", () -> {
            StringBuilder sb = new StringBuilder();
            for (Inscripcion i : inscripcionesDe(p))
                for (Notificacion n : i.getNotificaciones()) {
                    sb.append(n.isLeida() ? "" : "[NUEVA] ").append(n.getFechaEnvio())
                        .append(" - ").append(n.getMensaje()).append('\n');
                    n.marcarComoLeida();
                }
            texto("Notificaciones", sb.length() == 0 ? "No tiene notificaciones." : sb.toString());
        }));
        botones.add(boton("Recordatorio", () -> {
            List<Evento> mios = new ArrayList<>();
            for (Inscripcion i : inscripcionesDe(p)) if (i.estaConfirmada()) mios.add(i.getEvento());
            Evento e = elegirCombo("Sus eventos confirmados", mios, Main::describir);
            if (e == null) return;
            Notificacion n = new Notificacion(0, "-", "RECORDATORIO");
            n.generarAlertaEventoProximo(e);
            info(n.getMensaje());
        }));
        botones.add(boton("Actualizar perfil", () -> {
            JTextField n = new JTextField(p.getNombre()), c = new JTextField(p.getCorreo());
            if (!form("Actualizar perfil", new String[]{"Nombre", "Correo"}, new JComponent[]{n, c})) return;
            if (correoUsado(c.getText(), p)) throw new IllegalStateException("Ese correo ya esta registrado.");
            p.actualizarPerfil(n.getText(), c.getText());
            info("Perfil actualizado.");
        }));

        JScrollPane s1 = new JScrollPane(tEv), s2 = new JScrollPane(tIn);
        s1.setBorder(BorderFactory.createTitledBorder("Eventos disponibles"));
        s2.setBorder(BorderFactory.createTitledBorder("Mis inscripciones"));
        JPanel centro = new JPanel(new GridLayout(2, 1, 0, 6));
        centro.add(s1); centro.add(s2);
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(centro, BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);
        refrescar.run();
        return panel;
    }

    // ---------------------------------------------------------- utilidades de interfaz
    private Object[] fila(Evento e) {
        return new Object[]{e.getIdEvento(), e.getNombre(), e.getFecha(), e.getEstado(),
            e.contarConfirmadas() + "/" + e.getCupoMaximo(),
            e.getEspacio() == null ? "sin asignar" : e.getEspacio().getNombre(),
            e.getHorario() == null ? "sin asignar"
                : e.getHorario().getHoraInicio() + "-" + e.getHorario().getHoraFin(),
            e.getCategoria() == null ? "-" : e.getCategoria().getNombre()};
    }

    private DefaultTableModel modelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int fila, int col) { return false; }
        };
    }

    private JTable tabla(DefaultTableModel m) {
        JTable t = new JTable(m);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setRowHeight(24);
        return t;
    }

    private JButton boton(String texto, Runnable accion) {
        JButton b = new JButton(texto);
        b.addActionListener(e -> accion(accion));
        return b;
    }

    /** Ejecuta una accion mostrando los errores de validacion en un cuadro de dialogo. */
    private void accion(Runnable r) {
        try { r.run(); }
        catch (RuntimeException ex) { error(ex.getMessage() == null ? ex.toString() : ex.getMessage()); }
    }

    private boolean form(String titulo, String[] etiquetas, JComponent[] campos) {
        JPanel p = new JPanel(new GridLayout(0, 2, 8, 8));
        for (int i = 0; i < etiquetas.length; i++) { p.add(new JLabel(etiquetas[i])); p.add(campos[i]); }
        return JOptionPane.showConfirmDialog(this, p, titulo, JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    private <T> T elegirCombo(String titulo, List<T> lista, Function<T, String> texto) {
        if (lista.isEmpty()) throw new IllegalStateException("No hay elementos disponibles.");
        JComboBox<String> cb = new JComboBox<>();
        for (T t : lista) cb.addItem(texto.apply(t));
        int r = JOptionPane.showConfirmDialog(this, cb, titulo, JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);
        return r == JOptionPane.OK_OPTION ? lista.get(cb.getSelectedIndex()) : null;
    }

    private void texto(String titulo, String contenido) {
        JTextArea area = new JTextArea(contenido, 12, 55);
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), titulo, JOptionPane.PLAIN_MESSAGE);
    }

    private void info(String m) { JOptionPane.showMessageDialog(this, m); }
    private void error(String m) { JOptionPane.showMessageDialog(this, m, "Error", JOptionPane.ERROR_MESSAGE); }

    private static int entero(String s) {
        try { return Integer.parseInt(s.trim()); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("Numero invalido: " + s); }
    }
    private static LocalDate fecha(String s) {
        try { return LocalDate.parse(s.trim()); }
        catch (DateTimeParseException ex) { throw new IllegalArgumentException("Fecha invalida (aaaa-mm-dd): " + s); }
    }
    private static LocalTime hora(String s) {
        try { return LocalTime.parse(s.trim()); }
        catch (DateTimeParseException ex) { throw new IllegalArgumentException("Hora invalida (hh:mm): " + s); }
    }
}
