package pages;

import dao.ServicioEscolar;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import modelo.Modelos.Carrera;
import modelo.Modelos.Grupo;
import util.Estilo;
import util.Sesion;

/** Inicio de control escolar y jefatura: tarjetas de grupos (jefatura solo ve su carrera). */
public class grupos extends JFrame {

    private final JPanel rejilla = new JPanel(new GridLayout(0, 3, 16, 16));
    private final JComboBox<Object> cmbCarrera = new JComboBox<>();
    private final Estilo.Campo buscador = new Estilo.Campo("Buscar grupo o carrera...", 18, false);

    public grupos() {
        Estilo.ventana(this, "Grupos", 1000, 660);
        add(Estilo.header(this, "Grupos", false), BorderLayout.NORTH);
        JPanel cuerpo = Estilo.cuerpo();
        add(cuerpo, BorderLayout.CENTER);

        // Título / filtro de carrera
        JComponent filtroCarrera;
        if (Sesion.getInstancia().esJefatura()) {
            JLabel l = Estilo.titulo("Carrera: " + Sesion.getInstancia().getClaveCarrera());
            filtroCarrera = l;
        } else {
            cmbCarrera.addItem("Todas las carreras");
            try {
                for (Carrera c : ServicioEscolar.getInstancia().carreras()) cmbCarrera.addItem(c);
            } catch (SQLException ex) {
                Estilo.error(this, ex);
            }
            cmbCarrera.setFont(Estilo.fuente(Font.PLAIN, 16));
            cmbCarrera.addActionListener(e -> cargar());
            filtroCarrera = cmbCarrera;
        }
        buscador.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { cargar(); }
            public void removeUpdate(DocumentEvent e) { cargar(); }
            public void changedUpdate(DocumentEvent e) { cargar(); }
        });

        Estilo.Boton nuevoAlumno = Estilo.boton("Nuevo alumno");
        Estilo.Boton nuevoGrupo = Estilo.boton("Nuevo grupo");
        Estilo.Boton nuevaMateria = Estilo.boton("Nueva materia");
        nuevoAlumno.addActionListener(e -> {
            new nuevoalumno(() -> new grupos().setVisible(true), null, null).setVisible(true);
            dispose();
        });
        nuevaMateria.addActionListener(e -> {
            new crearmateria(() -> new grupos().setVisible(true)).setVisible(true);
            dispose();
        });
        nuevoGrupo.addActionListener(e -> nuevoGrupo());

        JPanel norte = new JPanel(new GridLayout(0, 1, 0, 2));
        norte.setOpaque(false);
        norte.add(Estilo.barra(filtroCarrera, Estilo.texto("   Grupos"), buscador));
        norte.add(Estilo.barra(nuevoAlumno, nuevoGrupo, nuevaMateria));
        cuerpo.add(norte, BorderLayout.NORTH);

        rejilla.setOpaque(false);
        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setOpaque(false);
        contenedor.add(rejilla, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(contenedor);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        cuerpo.add(sp, BorderLayout.CENTER);
        cargar();
    }

    private void cargar() {
        Integer idCarrera = null;
        if (Sesion.getInstancia().esJefatura()) idCarrera = Sesion.getInstancia().getIdCarrera();
        else if (cmbCarrera.getSelectedItem() instanceof Carrera) idCarrera = ((Carrera) cmbCarrera.getSelectedItem()).id;
        rejilla.removeAll();
        try {
            java.util.List<Grupo> lista = ServicioEscolar.getInstancia().grupos(idCarrera, buscador.getText().trim());
            for (Grupo g : lista) rejilla.add(new Tarjeta(g));
            if (lista.isEmpty()) rejilla.add(Estilo.texto("No hay grupos. Usa \"Nuevo grupo\" para crear uno."));
        } catch (SQLException ex) {
            Estilo.error(this, ex);
        }
        rejilla.revalidate();
        rejilla.repaint();
    }

    private void nuevoGrupo() {
        JTextField nombre = Estilo.campo(12);
        JSpinner sem = new JSpinner(new SpinnerNumberModel(1, 1, 12, 1));
        JComboBox<Carrera> car = new JComboBox<>();
        try {
            for (Carrera c : ServicioEscolar.getInstancia().carrerasPermitidas()) car.addItem(c);
        } catch (SQLException ex) {
            Estilo.error(this, ex);
            return;
        }
        JPanel p = new JPanel(new GridBagLayout());
        Estilo.fila(p, 0, "Nombre (ej. 3821)", nombre);
        Estilo.fila(p, 1, "Semestre", sem);
        Estilo.fila(p, 2, "Carrera", car);
        if (JOptionPane.showConfirmDialog(this, p, "Nuevo grupo", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        String n = nombre.getText().trim();
        if (n.isEmpty() || n.length() > 20 || car.getSelectedItem() == null) {
            Estilo.aviso(this, "Escribe el nombre del grupo (máx. 20 caracteres).");
            return;
        }
        try {
            ServicioEscolar.getInstancia().crearGrupo(n, (Integer) sem.getValue(), ((Carrera) car.getSelectedItem()).id);
            cargar();
        } catch (SQLException ex) {
            Estilo.error(this, ex);   // p. ej. grupo repetido en la misma carrera
        }
    }

    /** Tarjeta clicable de un grupo. */
    private class Tarjeta extends JPanel {
        private boolean sobre = false;

        Tarjeta(Grupo g) {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            JLabel n = new JLabel("Grupo " + g.nombre);
            n.setFont(Estilo.fuente(Font.BOLD, 24));
            JLabel s = Estilo.texto(g.clave + "  ·  Semestre " + g.semestre);
            JLabel a = Estilo.texto(g.total + (g.total == 1 ? " alumno" : " alumnos"));
            add(n);
            add(Box.createVerticalStrut(6));
            add(s);
            add(a);
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { sobre = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { sobre = false; repaint(); }
                @Override public void mouseClicked(MouseEvent e) {
                    new grupo(g.id).setVisible(true);
                    grupos.this.dispose();
                }
            });
        }

        @Override protected void paintComponent(Graphics gr) {
            Graphics2D g2 = (Graphics2D) gr.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(sobre ? new Color(232, 245, 226) : Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            g2.setColor(sobre ? Estilo.VERDE_OSCURO : new Color(150, 190, 140));
            g2.setStroke(new BasicStroke(sobre ? 2.5f : 1.5f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 20, 20);
            g2.dispose();
        }
    }
}
