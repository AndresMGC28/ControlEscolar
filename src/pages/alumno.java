package pages;

import dao.ServicioEscolar;
import java.awt.*;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.Modelos.Materia;
import util.Estilo;

/** Datos del alumno y sus materias: agregar con calificación, editar calificación o quitar. */
public class alumno extends JFrame {

    private final String matricula;
    private final Runnable volver;
    private final DefaultTableModel modelo = Estilo.modelo("Materia", "Semestre", "Créditos", "Calificación", "Estatus");
    private final JTable tabla = new JTable(modelo);
    private final List<Integer> ids = new ArrayList<>();
    private final JComboBox<Materia> cmbMateria = new JComboBox<>();
    private final JTextField txtCal = Estilo.campo(6);
    private final JLabel lblNombre = Estilo.titulo("");
    private final JLabel lblDatos = Estilo.texto("");
    private Integer idGrupo;

    public alumno(String matricula, Runnable volver) {
        this.matricula = matricula;
        this.volver = volver;
        Estilo.ventana(this, "Materias del alumno", 1000, 700);
        add(Estilo.header(this, "Materia", false), BorderLayout.NORTH);

        int idCarrera = 0;
        try {
            Object[] a = ServicioEscolar.getInstancia().obtener(matricula);
            if (a != null) {
                idCarrera = ((Number) a[5]).intValue();
                idGrupo = a[6] == null ? null : ((Number) a[6]).intValue();
                lblNombre.setText((String) a[1]);
                lblDatos.setText("NControl: " + a[0] + "   ·   Carrera: " + a[7] + "   ·   Grupo: " + a[8]
                        + "   ·   Edad: " + a[9] + "   ·   Correo: " + a[2] + "   ·   Tel: " + (a[4] == null ? "—" : a[4]));
            }
            for (Materia m : ServicioEscolar.getInstancia().materias(idCarrera)) cmbMateria.addItem(m);
        } catch (SQLException ex) {
            Estilo.error(this, ex);
        }

        // Cuadro con nombre y datos
        JPanel datos = new JPanel(new GridLayout(0, 1, 0, 4));
        datos.setBackground(new Color(224, 238, 216));
        datos.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.VERDE_OSCURO), BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        datos.add(lblNombre);
        datos.add(lblDatos);

        Estilo.Boton volverBtn = Estilo.botonClaro("← Volver");
        Estilo.Boton editarDatos = Estilo.boton("Editar datos");
        Estilo.Boton historialBtn = Estilo.boton("Ver historial");
        volverBtn.addActionListener(e -> { dispose(); volver.run(); });
        editarDatos.addActionListener(e -> {
            new nuevoalumno(() -> new alumno(matricula, volver).setVisible(true), matricula, null).setVisible(true);
            dispose();
        });
        historialBtn.addActionListener(e -> {
            new historial(matricula, () -> new alumno(matricula, volver).setVisible(true)).setVisible(true);
            dispose();
        });

        JPanel norte = new JPanel(new BorderLayout(0, 8));
        norte.setOpaque(false);
        norte.add(Estilo.barra(volverBtn, editarDatos, historialBtn), BorderLayout.NORTH);
        norte.add(datos, BorderLayout.CENTER);

        // Agregar materias y calificación
        Estilo.Boton agregar = Estilo.boton("Agregar");
        Estilo.Boton nueva = Estilo.botonClaro("Nueva materia");
        agregar.addActionListener(e -> agregarMateria());
        nueva.addActionListener(e -> {
            new crearmateria(() -> new alumno(matricula, volver).setVisible(true)).setVisible(true);
            dispose();
        });
        cmbMateria.setPreferredSize(new Dimension(320, 30));
        JPanel agregarPanel = Estilo.barra(Estilo.texto("Materia:"), cmbMateria,
                Estilo.texto("Calificación (0-100, vacío = cursando):"), txtCal, agregar, nueva);
        agregarPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Estilo.VERDE_OSCURO), "Agregar Materias y Calificación"));
        agregarPanel.setBackground(new Color(224, 238, 216));
        agregarPanel.setOpaque(true);

        // Tabla de materias con Editar / Quitar
        Estilo.Boton editar = Estilo.boton("Editar calificación");
        Estilo.Boton quitar = Estilo.botonPeligro("Quitar materia");
        editar.addActionListener(e -> editarCalificacion());
        quitar.addActionListener(e -> quitarMateria());
        JPanel materiasPanel = new JPanel(new BorderLayout(0, 6));
        materiasPanel.setOpaque(false);
        materiasPanel.add(Estilo.titulo("Materias"), BorderLayout.NORTH);
        materiasPanel.add(Estilo.tabla(tabla), BorderLayout.CENTER);
        materiasPanel.add(Estilo.barra(editar, quitar), BorderLayout.SOUTH);

        JPanel centro = new JPanel(new BorderLayout(0, 12));
        centro.setOpaque(false);
        centro.add(agregarPanel, BorderLayout.NORTH);
        centro.add(materiasPanel, BorderLayout.CENTER);

        JPanel cuerpo = Estilo.cuerpo();
        cuerpo.add(norte, BorderLayout.NORTH);
        cuerpo.add(centro, BorderLayout.CENTER);
        add(cuerpo, BorderLayout.CENTER);
        cargar();
    }

    private void cargar() {
        modelo.setRowCount(0);
        ids.clear();
        try {
            for (Object[] f : ServicioEscolar.getInstancia().historial(matricula)) {
                ids.add(((Number) f[0]).intValue());
                modelo.addRow(new Object[]{f[1], f[2], f[3], f[4] == null ? "—" : f[4], f[5]});
            }
        } catch (SQLException ex) {
            Estilo.error(this, ex);
        }
    }

    private void agregarMateria() {
        Materia m = (Materia) cmbMateria.getSelectedItem();
        if (m == null) {
            Estilo.aviso(this, "No hay materias para esta carrera. Crea una con \"Nueva materia\".");
            return;
        }
        Double cal;
        try {
            cal = Estilo.parseCal(txtCal.getText());
        } catch (NumberFormatException ex) {
            Estilo.aviso(this, "La calificación debe ser un número entre 0 y 100.");
            return;
        }
        try {
            ServicioEscolar.getInstancia().asignar(matricula, m.id, idGrupo, cal);
            txtCal.setText("");
            cargar();
        } catch (SQLIntegrityConstraintViolationException ex) {
            Estilo.aviso(this, "El alumno ya tiene asignada esa materia.");
        } catch (SQLException ex) {
            Estilo.error(this, ex);
        }
    }

    private void editarCalificacion() {
        int f = tabla.getSelectedRow();
        if (f < 0) { Estilo.aviso(this, "Selecciona una materia de la tabla."); return; }
        Object actual = modelo.getValueAt(f, 3);
        String r = JOptionPane.showInputDialog(this, "Nueva calificación para " + modelo.getValueAt(f, 0)
                + " (0-100, vacío = cursando):", "—".equals(actual) ? "" : String.valueOf(actual));
        if (r == null) return;
        try {
            ServicioEscolar.getInstancia().actualizarCalificacion(ids.get(f), matricula, Estilo.parseCal(r));
            cargar();
        } catch (NumberFormatException ex) {
            Estilo.aviso(this, "La calificación debe ser un número entre 0 y 100.");
        } catch (SQLException ex) {
            Estilo.error(this, ex);
        }
    }

    private void quitarMateria() {
        int f = tabla.getSelectedRow();
        if (f < 0) { Estilo.aviso(this, "Selecciona una materia de la tabla."); return; }
        String mat = (String) modelo.getValueAt(f, 0);
        if (!Estilo.confirmar(this, "¿Quitar la materia " + mat + " a este alumno?")) return;
        try {
            ServicioEscolar.getInstancia().quitar(ids.get(f), matricula, mat);
            cargar();
        } catch (SQLException ex) {
            Estilo.error(this, ex);
        }
    }
}
