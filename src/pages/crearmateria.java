package pages;

import dao.ServicioEscolar;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import modelo.Modelos.Carrera;
import util.Estilo;
import util.Sesion;

/** Alta de una materia en el catálogo de una carrera. */
public class crearmateria extends JFrame {

    private final JTextField txtNombre = Estilo.campo(24);
    private final JSpinner spSemestre = new JSpinner(new SpinnerNumberModel(1, 1, 12, 1));
    private final JSpinner spCreditos = new JSpinner(new SpinnerNumberModel(5, 1, 12, 1));
    private final JComboBox<Carrera> cmbCarrera = new JComboBox<>();

    public crearmateria(Runnable volver) {
        Estilo.ventana(this, "Nueva materia", 600, 460);
        add(Estilo.header(this, "Nueva Materia", false), BorderLayout.NORTH);
        try {
            for (Carrera c : ServicioEscolar.getInstancia().carrerasPermitidas()) cmbCarrera.addItem(c);
        } catch (SQLException ex) {
            Estilo.error(this, ex);
        }
        if (Sesion.getInstancia().esJefatura()) cmbCarrera.setEnabled(false);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(new Color(224, 238, 216));
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.VERDE_OSCURO), BorderFactory.createEmptyBorder(18, 22, 18, 22)));
        Estilo.fila(form, 0, "Nombre de la materia", txtNombre);
        Estilo.fila(form, 1, "Semestre", spSemestre);
        Estilo.fila(form, 2, "Créditos", spCreditos);
        Estilo.fila(form, 3, "Carrera", cmbCarrera);

        Estilo.Boton guardar = Estilo.boton("Guardar");
        Estilo.Boton cancelar = Estilo.botonClaro("Cancelar");
        guardar.addActionListener(e -> {
            String n = txtNombre.getText().trim();
            Carrera c = (Carrera) cmbCarrera.getSelectedItem();
            if (n.isEmpty() || c == null) {
                Estilo.aviso(this, "Escribe el nombre y selecciona la carrera.");
                return;
            }
            try {
                ServicioEscolar.getInstancia().crearMateria(n, (Integer) spSemestre.getValue(), (Integer) spCreditos.getValue(), c.id);
                dispose();
                volver.run();
            } catch (SQLException ex) {
                Estilo.error(this, ex);
            }
        });
        cancelar.addActionListener(e -> { dispose(); volver.run(); });
        JPanel botones = Estilo.barra(guardar, cancelar);
        botones.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 4));

        JPanel cuerpo = Estilo.cuerpo();
        cuerpo.add(Estilo.titulo("Información de la Materia"), BorderLayout.NORTH);
        cuerpo.add(form, BorderLayout.CENTER);
        cuerpo.add(botones, BorderLayout.SOUTH);
        add(cuerpo, BorderLayout.CENTER);
    }
}
