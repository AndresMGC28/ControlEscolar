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
import modelo.Modelos.Grupo;
import util.Estilo;
import util.Sesion;

/** Alumnos de un grupo: agregar, ver materias, historial, editar, mover y (control escolar) eliminar. */
public class grupo extends JFrame {

    private Grupo g;
    private final int idGrupo;
    private final DefaultTableModel modelo = Estilo.modelo("NControl", "Nombre", "Materias en curso");
    private final JTable tabla = new JTable(modelo);
    private final List<String> matriculas = new ArrayList<>();

    public grupo(int idGrupo) {
        this.idGrupo = idGrupo;
        Estilo.ventana(this, "Grupo", 1000, 640);
        try {
            g = ServicioEscolar.getInstancia().obtenerGrupo(idGrupo);
        } catch (SQLException ex) {
            Estilo.error(this, ex);
        }
        // Jefatura solo puede entrar a grupos de su carrera
        if (g == null || (Sesion.getInstancia().esJefatura() && g.idCarrera != Sesion.getInstancia().getIdCarrera())) {
            if (g != null) Estilo.aviso(this, "Este grupo pertenece a otra carrera.");
            SwingUtilities.invokeLater(() -> Sesion.getInstancia().irInicio(this));
            return;
        }

        add(Estilo.header(this, "Grupo " + g.nombre, false), BorderLayout.NORTH);
        JPanel cuerpo = Estilo.cuerpo();
        add(cuerpo, BorderLayout.CENTER);

        Estilo.Boton atras = Estilo.botonClaro("← Grupos");
        Estilo.Boton agregar = Estilo.boton("Agregar alumno");
        Estilo.Boton materias = Estilo.boton("Materias");
        Estilo.Boton historial = Estilo.boton("Historial");
        Estilo.Boton editar = Estilo.boton("Editar datos");
        Estilo.Boton mover = Estilo.boton("Mover de grupo");
        atras.addActionListener(e -> Sesion.getInstancia().irInicio(this));
        agregar.addActionListener(e -> {
            new nuevoalumno(() -> new grupo(idGrupo).setVisible(true), null, idGrupo).setVisible(true);
            dispose();
        });
        materias.addActionListener(e -> abrirAlumno());
        historial.addActionListener(e -> abrirHistorial());
        editar.addActionListener(e -> editarAlumno());
        mover.addActionListener(e -> moverAlumno());

        JPanel acciones = Estilo.barra(atras, agregar, materias, historial, editar, mover);
        if (Sesion.getInstancia().esControl()) {
            Estilo.Boton eliminar = Estilo.botonPeligro("Eliminar");
            eliminar.addActionListener(e -> eliminarAlumno());
            acciones.add(eliminar);
        }

        JPanel norte = new JPanel(new GridLayout(0, 1, 0, 2));
        norte.setOpaque(false);
        norte.add(Estilo.titulo(g.clave + "  ·  Grupo " + g.nombre + "  ·  Semestre " + g.semestre));
        norte.add(acciones);
        cuerpo.add(norte, BorderLayout.NORTH);
        cuerpo.add(Estilo.tabla(tabla), BorderLayout.CENTER);

        tabla.getColumnModel().getColumn(0).setPreferredWidth(110);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(300);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(450);
        tabla.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) abrirAlumno(); }
        });
        cargar();
    }

    private void cargar() {
        modelo.setRowCount(0);
        matriculas.clear();
        try {
            for (Object[] f : ServicioEscolar.getInstancia().porGrupo(idGrupo)) {
                matriculas.add((String) f[0]);
                modelo.addRow(f);
            }
        } catch (SQLException ex) {
            Estilo.error(this, ex);
        }
    }

    /** Matrícula del alumno seleccionado o null. */
    private String seleccion() {
        int f = tabla.getSelectedRow();
        if (f < 0) {
            Estilo.aviso(this, "Selecciona un alumno de la tabla.");
            return null;
        }
        return matriculas.get(f);
    }

    private Runnable volver() { return () -> new grupo(idGrupo).setVisible(true); }

    private void abrirAlumno() {
        String m = seleccion();
        if (m == null) return;
        new alumno(m, volver()).setVisible(true);
        dispose();
    }

    private void abrirHistorial() {
        String m = seleccion();
        if (m == null) return;
        new historial(m, volver()).setVisible(true);
        dispose();
    }

    private void editarAlumno() {
        String m = seleccion();
        if (m == null) return;
        new nuevoalumno(volver(), m, null).setVisible(true);
        dispose();
    }

    private void moverAlumno() {
        String m = seleccion();
        if (m == null) return;
        String nombre = (String) modelo.getValueAt(tabla.getSelectedRow(), 1);
        try {
            List<Grupo> otros = new ArrayList<>();
            for (Grupo x : ServicioEscolar.getInstancia().grupos(g.idCarrera, "")) if (x.id != g.id) otros.add(x);
            if (otros.isEmpty()) {
                Estilo.aviso(this, "No hay otros grupos en esta carrera. Crea uno primero.");
                return;
            }
            Object r = JOptionPane.showInputDialog(this, "Mover a " + nombre + " al grupo:", "Mover de grupo",
                    JOptionPane.QUESTION_MESSAGE, null, otros.toArray(), otros.get(0));
            if (r == null) return;
            Grupo destino = (Grupo) r;
            ServicioEscolar.getInstancia().mover(m, destino.id, "Movió al alumno " + m + " - " + nombre + " del grupo " + g.nombre
                    + " al grupo " + destino.nombre);
            cargar();
        } catch (SQLException ex) {
            Estilo.error(this, ex);
        }
    }

    private void eliminarAlumno() {
        String m = seleccion();
        if (m == null) return;
        String nombre = (String) modelo.getValueAt(tabla.getSelectedRow(), 1);
        if (!Estilo.confirmar(this, "¿Eliminar al alumno " + nombre + " (" + m + ")?\nSe borrará también su historial académico.")) return;
        try {
            ServicioEscolar.getInstancia().eliminar(m, nombre);
            cargar();
        } catch (SQLException ex) {
            Estilo.error(this, ex);
        }
    }
}
