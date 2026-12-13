package pages;

import dao.ServicioEscolar;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.Modelos.Carrera;
import fabrica.UsuarioCreator;
import modelo.Usuario;
import util.Estilo;

/** Gestión de usuarios (control escolar y jefatura). */
public class admin extends JFrame {

    private static final String EMAIL = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";

    private final DefaultTableModel modelo = Estilo.modelo("Correo", "Nombre", "Rol", "Carrera", "Estatus");
    private final JTable tabla = new JTable(modelo);
    private final List<Integer> ids = new ArrayList<>();
    private final Estilo.Boton bTodo = Estilo.boton("Todo");
    private final Estilo.Boton bControl = Estilo.boton("Control");
    private final Estilo.Boton bJefatura = Estilo.boton("Jefatura");
    private String filtro = null;

    public admin() {
        Estilo.ventana(this, "Administrador", 1000, 640);
        add(Estilo.header(this, "Admin", true), BorderLayout.NORTH);
        JPanel cuerpo = Estilo.cuerpo();
        add(cuerpo, BorderLayout.CENTER);

        bTodo.addActionListener(e -> seleccionar(null, bTodo));
        bControl.addActionListener(e -> seleccionar("CONTROL", bControl));
        bJefatura.addActionListener(e -> seleccionar("JEFATURA", bJefatura));

        Estilo.Boton crear = Estilo.boton("Crear usuario");
        Estilo.Boton editar = Estilo.boton("Editar");
        Estilo.Boton estatus = Estilo.boton("Activar / Desactivar");
        Estilo.Boton carrera = Estilo.boton("+ Nueva carrera");
        crear.addActionListener(e -> formulario(null));
        editar.addActionListener(e -> editarSeleccion());
        estatus.addActionListener(e -> cambiarEstatus());
        carrera.addActionListener(e -> nuevaCarrera());

        JPanel norte = new JPanel(new GridLayout(0, 1, 0, 2));
        norte.setOpaque(false);
        norte.add(Estilo.titulo("Gestión de Usuario"));
        norte.add(Estilo.barra(bTodo, bControl, bJefatura));
        norte.add(Estilo.barra(crear, editar, estatus, carrera));
        cuerpo.add(norte, BorderLayout.NORTH);
        cuerpo.add(Estilo.tabla(tabla), BorderLayout.CENTER);

        tabla.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) editarSeleccion(); }
        });
        seleccionar(null, bTodo);
    }

    private void seleccionar(String rol, Estilo.Boton sel) {
        filtro = rol;
        for (Estilo.Boton b : new Estilo.Boton[]{bTodo, bControl, bJefatura})
            b.setBase(b == sel ? Estilo.VERDE_OSCURO : Color.WHITE);
        cargar();
    }

    private void cargar() {
        modelo.setRowCount(0);
        ids.clear();
        try {
            for (Usuario u : ServicioEscolar.getInstancia().listarPorRol(filtro)) {
                ids.add(u.getId());
                modelo.addRow(new Object[]{u.getCorreo(), u.getNombre() + " " + u.getApellidos(),
                    "CONTROL".equals(u.getRol()) ? "Control Escolar" : "Jefatura",
                    u.getCarrera() == null ? "—" : u.getCarrera(), u.getEstatus()});
            }
        } catch (SQLException ex) {
            Estilo.error(this, ex);
        }
    }

    private int filaSeleccionada() {
        int f = tabla.getSelectedRow();
        if (f < 0) Estilo.aviso(this, "Selecciona un usuario de la tabla.");
        return f;
    }

    private void editarSeleccion() {
        int f = filaSeleccionada();
        if (f >= 0) formulario(ids.get(f));
    }

    private void cambiarEstatus() {
        int f = filaSeleccionada();
        if (f < 0) return;
        String correo = (String) modelo.getValueAt(f, 0);
        String nuevo = "Activo".equals(modelo.getValueAt(f, 4)) ? "Inactivo" : "Activo";
        if (!Estilo.confirmar(this, "¿Cambiar a " + nuevo + " al usuario " + correo + "?")) return;
        try {
            ServicioEscolar.getInstancia().cambiarEstatus(ids.get(f), correo, nuevo);
            cargar();
        } catch (SQLException ex) {
            Estilo.error(this, ex);
        }
    }

    private void nuevaCarrera() {
        JTextField clave = Estilo.campo(10), nombre = Estilo.campo(24);
        JPanel p = new JPanel(new GridBagLayout());
        Estilo.fila(p, 0, "Clave (ej. IND)", clave);
        Estilo.fila(p, 1, "Nombre", nombre);
        if (JOptionPane.showConfirmDialog(this, p, "Nueva carrera", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        String c = clave.getText().trim(), n = nombre.getText().trim();
        if (c.isEmpty() || n.isEmpty() || c.length() > 10) {
            Estilo.aviso(this, "Escribe una clave (máx. 10 caracteres) y un nombre.");
            return;
        }
        try {
            ServicioEscolar.getInstancia().agregarCarrera(c, n);
            Estilo.info(this, "Carrera agregada. Ya puedes asignarla a una jefatura.");
        } catch (SQLException ex) {
            Estilo.error(this, ex);
        }
    }

    /** Crear (id == null) o editar un usuario. */
    private void formulario(Integer id) {
        final JDialog d = new JDialog(this, id == null ? "Crear usuario" : "Editar usuario", true);
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Estilo.VERDE_CLARO);
        p.setBorder(BorderFactory.createEmptyBorder(16, 20, 12, 20));

        JTextField nombres = Estilo.campo(22), apellidos = Estilo.campo(22), correo = Estilo.campo(22);
        JSpinner edad = new JSpinner(new SpinnerNumberModel(30, 16, 99, 1));
        JPasswordField clave = new JPasswordField(22);
        clave.setFont(Estilo.fuente(Font.PLAIN, 14));
        JComboBox<String> rol = new JComboBox<>(new String[]{"Control Escolar", "Jefatura"});
        JComboBox<Carrera> carrera = new JComboBox<>();
        try {
            for (Carrera c : ServicioEscolar.getInstancia().carreras()) carrera.addItem(c);
        } catch (SQLException ex) {
            Estilo.error(this, ex);
            return;
        }
        carrera.setEnabled(false);
        rol.addActionListener(e -> carrera.setEnabled(rol.getSelectedIndex() == 1));

        if (id != null) {
            try {
                Usuario u = ServicioEscolar.getInstancia().obtener(id);
                nombres.setText(u.getNombre());
                apellidos.setText(u.getApellidos());
                edad.setValue(u.getEdad());
                correo.setText(u.getCorreo());
                rol.setSelectedIndex("JEFATURA".equals(u.getRol()) ? 1 : 0);
                if (u.getIdCarrera() != null)
                    for (int i = 0; i < carrera.getItemCount(); i++)
                        if (carrera.getItemAt(i).id == u.getIdCarrera()) carrera.setSelectedIndex(i);
            } catch (SQLException ex) {
                Estilo.error(this, ex);
                return;
            }
        }

        Estilo.fila(p, 0, "Nombres", nombres);
        Estilo.fila(p, 1, "Apellidos", apellidos);
        Estilo.fila(p, 2, "Edad", edad);
        Estilo.fila(p, 3, "Correo", correo);
        Estilo.fila(p, 4, "Contraseña", clave);
        Estilo.fila(p, 5, "Rol", rol);
        Estilo.fila(p, 6, "Carrera (jefatura)", carrera);
        if (id != null) {
            JLabel nota = Estilo.texto("Deja la contraseña vacía para conservar la actual.");
            nota.setFont(Estilo.fuente(Font.ITALIC, 12));
            Estilo.filaAncha(p, 7, nota);
        }

        Estilo.Boton guardar = Estilo.boton("Guardar");
        Estilo.Boton cancelar = Estilo.botonClaro("Cancelar");
        cancelar.addActionListener(e -> d.dispose());
        guardar.addActionListener(e -> {
            String n = nombres.getText().trim(), a = apellidos.getText().trim();
            String c = correo.getText().trim().toLowerCase();
            String pass = new String(clave.getPassword());
            boolean jef = rol.getSelectedIndex() == 1;
            if (n.isEmpty() || a.isEmpty() || c.isEmpty()) {
                Estilo.aviso(d, "Nombres, apellidos y correo son obligatorios.");
                return;
            }
            if (!c.matches(EMAIL)) {
                Estilo.aviso(d, "El correo no tiene un formato válido.");
                return;
            }
            if ((id == null && pass.length() < 6) || (!pass.isEmpty() && pass.length() < 6)) {
                Estilo.aviso(d, "La contraseña debe tener al menos 6 caracteres.");
                return;
            }
            if (jef && carrera.getSelectedItem() == null) {
                Estilo.aviso(d, "Selecciona la carrera de la jefatura.");
                return;
            }
            Integer idCar = jef ? ((Carrera) carrera.getSelectedItem()).id : null;
            String rolBd = jef ? "JEFATURA" : "CONTROL";
            int ed = (Integer) edad.getValue();
            try {
                if (ServicioEscolar.getInstancia().existeCorreo(c, id == null ? 0 : id)) {
                    Estilo.aviso(d, "Ya existe un usuario con ese correo.");
                    return;
                }
                Usuario usr = UsuarioCreator.para(rolBd).nuevo(n, a, ed, c, pass, idCar);   // Factory Method
                if (id == null) {
                    ServicioEscolar.getInstancia().insertar(usr);
                } else {
                    usr.setId(id);
                    ServicioEscolar.getInstancia().actualizar(usr);
                }
                d.dispose();
                cargar();
            } catch (SQLException ex) {
                Estilo.error(d, ex);
            }
        });

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        botones.setBackground(Estilo.VERDE_CLARO);
        botones.add(guardar);
        botones.add(cancelar);
        d.getContentPane().setBackground(Estilo.VERDE_CLARO);
        d.add(p, BorderLayout.CENTER);
        d.add(botones, BorderLayout.SOUTH);
        d.pack();
        d.setLocationRelativeTo(this);
        d.setVisible(true);
    }
}
