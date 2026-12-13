package pages;

import dao.ServicioEscolar;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Period;
import java.util.Calendar;
import javax.swing.*;
import modelo.Modelos.Carrera;
import modelo.Modelos.Grupo;
import util.Estilo;
import util.Sesion;

/** Alta de alumno (matriculaEditar == null) o edición de sus datos. */
public class nuevoalumno extends JFrame {

    private final Runnable volver;
    private final String matriculaEditar;
    private final JTextField txtMat = Estilo.campo(22), txtNombre = Estilo.campo(22),
            txtCorreo = Estilo.campo(22), txtTel = Estilo.campo(22);
    private final JComboBox<Carrera> cmbCarrera = new JComboBox<>();
    private final JComboBox<Grupo> cmbGrupo = new JComboBox<>();
    private final JSpinner spFecha;
    private final JLabel lblEdad = Estilo.texto("Edad: —");

    public nuevoalumno(Runnable volver, String matriculaEditar, Integer idGrupoPre) {
        this.volver = volver;
        this.matriculaEditar = matriculaEditar;
        boolean editando = matriculaEditar != null;
        Estilo.ventana(this, editando ? "Editar alumno" : "Nuevo alumno", 680, 640);
        add(Estilo.header(this, editando ? "Editar Alumno" : "Nuevo Alumno", false), BorderLayout.NORTH);

        Calendar c = Calendar.getInstance();
        c.add(Calendar.YEAR, -18);
        spFecha = new JSpinner(new SpinnerDateModel(c.getTime(), null, new java.util.Date(), Calendar.DAY_OF_MONTH));
        spFecha.setEditor(new JSpinner.DateEditor(spFecha, "dd/MM/yyyy"));
        spFecha.addChangeListener(e -> actualizarEdad());

        try {
            for (Carrera x : ServicioEscolar.getInstancia().carrerasPermitidas()) cmbCarrera.addItem(x);
            Integer carSel = null, grpSel = null;
            if (editando) {
                Object[] a = ServicioEscolar.getInstancia().obtener(matriculaEditar);
                if (a == null) { Estilo.aviso(this, "No se encontró el alumno."); }
                else {
                    txtMat.setText((String) a[0]);
                    txtNombre.setText((String) a[1]);
                    txtCorreo.setText((String) a[2]);
                    spFecha.setValue(new java.util.Date(((java.util.Date) a[3]).getTime()));
                    txtTel.setText(a[4] == null ? "" : (String) a[4]);
                    carSel = ((Number) a[5]).intValue();
                    grpSel = a[6] == null ? null : ((Number) a[6]).intValue();
                }
                txtMat.setEnabled(false);
            } else if (idGrupoPre != null) {
                Grupo g0 = ServicioEscolar.getInstancia().obtenerGrupo(idGrupoPre);
                if (g0 != null) { carSel = g0.idCarrera; grpSel = idGrupoPre; }
            }
            if (carSel != null)
                for (int i = 0; i < cmbCarrera.getItemCount(); i++)
                    if (cmbCarrera.getItemAt(i).id == carSel) cmbCarrera.setSelectedIndex(i);
            recargarGrupos(grpSel);
        } catch (SQLException ex) {
            Estilo.error(this, ex);
        }
        cmbCarrera.addActionListener(e -> recargarGrupos(null));
        if (Sesion.getInstancia().esJefatura()) cmbCarrera.setEnabled(false);
        actualizarEdad();

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(new Color(224, 238, 216));
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.VERDE_OSCURO),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)));
        Estilo.fila(form, 0, "NControl (matrícula)", txtMat);
        Estilo.fila(form, 1, "Nombre completo", txtNombre);
        Estilo.fila(form, 2, "Correo", txtCorreo);
        Estilo.fila(form, 3, "Carrera", cmbCarrera);
        Estilo.fila(form, 4, "Grupo", cmbGrupo);
        Estilo.fila(form, 5, "Fecha de nacimiento", spFecha);
        Estilo.fila(form, 6, "Edad", lblEdad);
        Estilo.fila(form, 7, "Teléfono (10 dígitos)", txtTel);

        Estilo.Boton guardar = Estilo.boton("Guardar");
        Estilo.Boton cancelar = Estilo.botonClaro("Cancelar");
        guardar.addActionListener(e -> guardar());
        cancelar.addActionListener(e -> { dispose(); volver.run(); });
        JPanel botones = Estilo.barra(guardar, cancelar);
        botones.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 4));

        JPanel cuerpo = Estilo.cuerpo();
        cuerpo.add(Estilo.titulo("Información del Alumno"), BorderLayout.NORTH);
        cuerpo.add(form, BorderLayout.CENTER);
        cuerpo.add(botones, BorderLayout.SOUTH);
        add(cuerpo, BorderLayout.CENTER);
    }

    private void recargarGrupos(Integer seleccionar) {
        cmbGrupo.removeAllItems();
        Carrera c = (Carrera) cmbCarrera.getSelectedItem();
        if (c == null) return;
        try {
            for (Grupo g : ServicioEscolar.getInstancia().grupos(c.id, "")) {
                cmbGrupo.addItem(g);
                if (seleccionar != null && g.id == seleccionar) cmbGrupo.setSelectedItem(g);
            }
        } catch (SQLException ex) {
            Estilo.error(this, ex);
        }
    }

    private java.sql.Date fecha() {
        return new java.sql.Date(((java.util.Date) spFecha.getValue()).getTime());
    }

    private void actualizarEdad() {
        lblEdad.setText("Edad: " + Period.between(fecha().toLocalDate(), LocalDate.now()).getYears() + " años");
    }

    private void guardar() {
        String mat = txtMat.getText().trim(), nombre = txtNombre.getText().trim();
        String correo = txtCorreo.getText().trim(), tel = txtTel.getText().trim();
        if (!mat.matches("^[A-Za-z0-9]{5,15}$")) {
            Estilo.aviso(this, "La matrícula debe tener de 5 a 15 letras o números.");
            return;
        }
        if (nombre.isEmpty()) { Estilo.aviso(this, "Escribe el nombre completo."); return; }
        if (!correo.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            Estilo.aviso(this, "El correo no tiene un formato válido.");
            return;
        }
        if (!tel.isEmpty() && !tel.matches("^\\d{10}$")) {
            Estilo.aviso(this, "El teléfono debe tener 10 dígitos.");
            return;
        }
        Carrera car = (Carrera) cmbCarrera.getSelectedItem();
        Grupo grp = (Grupo) cmbGrupo.getSelectedItem();
        if (car == null) { Estilo.aviso(this, "Selecciona una carrera."); return; }
        if (grp == null) {
            Estilo.aviso(this, "Esta carrera no tiene grupos. Crea uno primero desde la pantalla de grupos.");
            return;
        }
        if (fecha().toLocalDate().isAfter(LocalDate.now())) {
            Estilo.aviso(this, "La fecha de nacimiento no puede ser futura.");
            return;
        }
        try {
            if (matriculaEditar == null) {
                if (ServicioEscolar.getInstancia().existe(mat)) { Estilo.aviso(this, "Ya existe un alumno con esa matrícula."); return; }
                ServicioEscolar.getInstancia().insertar(mat, nombre, correo, fecha(), tel.isEmpty() ? null : tel, car.id, grp.id);
            } else {
                ServicioEscolar.getInstancia().actualizar(matriculaEditar, nombre, correo, fecha(), tel.isEmpty() ? null : tel, car.id, grp.id);
            }
            dispose();
            volver.run();
        } catch (SQLException ex) {
            Estilo.error(this, ex);
        }
    }
}
