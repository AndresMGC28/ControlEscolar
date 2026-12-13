package pages;

import dao.ServicioEscolar;
import java.awt.*;
import java.io.File;
import java.io.PrintWriter;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import util.Estilo;

/** Historial académico del alumno: resumen, materias y exportación a CSV. */
public class historial extends JFrame {

    private final String matricula;
    private final DefaultTableModel modelo = Estilo.modelo("Materia", "Semestre", "Créditos", "Calificación", "Estatus");
    private final JTable tabla = new JTable(modelo);
    private String nombre = "";

    public historial(String matricula, Runnable volver) {
        this.matricula = matricula;
        Estilo.ventana(this, "Historial", 1000, 680);
        add(Estilo.header(this, "Historial", false), BorderLayout.NORTH);

        JLabel lblNombre = Estilo.titulo("");
        JLabel lblDatos = Estilo.texto("");
        JPanel resumen = new JPanel(new GridLayout(1, 0, 10, 0));
        resumen.setOpaque(false);
        try {
            Object[] a = ServicioEscolar.getInstancia().obtener(matricula);
            if (a != null) {
                nombre = (String) a[1];
                lblNombre.setText(nombre);
                lblDatos.setText("NControl: " + a[0] + "   ·   Carrera: " + a[7] + "   ·   Grupo: " + a[8] + "   ·   Edad: " + a[9]);
            }
            Object[] r = ServicioEscolar.getInstancia().resumen(matricula);
            String prom = r[0] == null ? "—" : String.format("%.1f", ((Number) r[0]).doubleValue());
            resumen.add(dato("Promedio", prom));
            resumen.add(dato("Créditos aprobados", String.valueOf(((Number) r[1]).intValue())));
            resumen.add(dato("Materias", String.valueOf(((Number) r[2]).intValue())));
            resumen.add(dato("Aprobadas", String.valueOf(((Number) r[3]).intValue())));
            resumen.add(dato("Reprobadas", String.valueOf(((Number) r[4]).intValue())));
            resumen.add(dato("Cursando", String.valueOf(((Number) r[5]).intValue())));
            for (Object[] f : ServicioEscolar.getInstancia().historial(matricula))
                modelo.addRow(new Object[]{f[1], f[2], f[3], f[4] == null ? "—" : f[4], f[5]});
        } catch (SQLException ex) {
            Estilo.error(this, ex);
        }

        JPanel datos = new JPanel(new GridLayout(0, 1, 0, 4));
        datos.setBackground(new Color(224, 238, 216));
        datos.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.VERDE_OSCURO), BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        datos.add(lblNombre);
        datos.add(lblDatos);

        Estilo.Boton atras = Estilo.botonClaro("← Volver");
        Estilo.Boton gestionar = Estilo.boton("Agregar / Editar materias");
        Estilo.Boton exportar = Estilo.boton("Exportar CSV");
        atras.addActionListener(e -> { dispose(); volver.run(); });
        gestionar.addActionListener(e -> {
            new alumno(matricula, volver).setVisible(true);
            dispose();
        });
        exportar.addActionListener(e -> exportar());

        JPanel norte = new JPanel(new BorderLayout(0, 8));
        norte.setOpaque(false);
        norte.add(Estilo.barra(atras, gestionar, exportar), BorderLayout.NORTH);
        norte.add(datos, BorderLayout.CENTER);
        JPanel sur = new JPanel(new BorderLayout(0, 8));
        sur.setOpaque(false);
        sur.add(Estilo.titulo("Datos académicos"), BorderLayout.NORTH);
        sur.add(resumen, BorderLayout.CENTER);
        JPanel arriba = new JPanel(new BorderLayout(0, 10));
        arriba.setOpaque(false);
        arriba.add(norte, BorderLayout.NORTH);
        arriba.add(sur, BorderLayout.CENTER);

        JPanel cuerpo = Estilo.cuerpo();
        cuerpo.add(arriba, BorderLayout.NORTH);
        JPanel centro = new JPanel(new BorderLayout(0, 6));
        centro.setOpaque(false);
        centro.add(Estilo.titulo("Materias"), BorderLayout.NORTH);
        centro.add(Estilo.tabla(tabla), BorderLayout.CENTER);
        cuerpo.add(centro, BorderLayout.CENTER);
        add(cuerpo, BorderLayout.CENTER);
    }

    private JPanel dato(String etiqueta, String valor) {
        JPanel p = new JPanel(new GridLayout(0, 1));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(150, 190, 140)), BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        JLabel v = new JLabel(valor, SwingConstants.CENTER);
        v.setFont(Estilo.fuente(Font.BOLD, 22));
        JLabel l = new JLabel(etiqueta, SwingConstants.CENTER);
        l.setFont(Estilo.fuente(Font.PLAIN, 12));
        p.add(v);
        p.add(l);
        return p;
    }

    private void exportar() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("historial_" + matricula + ".csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (PrintWriter w = new PrintWriter(fc.getSelectedFile(), "UTF-8")) {
            w.write('\uFEFF');   // para que Excel respete los acentos
            w.println("Alumno,\"" + nombre.replace("\"", "\"\"") + "\"");
            w.println("NControl," + matricula);
            w.println("Materia,Semestre,Creditos,Calificacion,Estatus");
            for (int i = 0; i < modelo.getRowCount(); i++) {
                w.println("\"" + String.valueOf(modelo.getValueAt(i, 0)).replace("\"", "\"\"") + "\","
                        + modelo.getValueAt(i, 1) + "," + modelo.getValueAt(i, 2) + ","
                        + modelo.getValueAt(i, 3) + "," + modelo.getValueAt(i, 4));
            }
            Estilo.info(this, "Historial exportado correctamente.");
        } catch (Exception ex) {
            Estilo.aviso(this, "No se pudo guardar el archivo: " + ex.getMessage());
        }
    }
}
