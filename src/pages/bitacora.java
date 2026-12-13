package pages;

import dao.ServicioEscolar;
import java.awt.*;
import java.sql.SQLException;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import util.Estilo;

/** Cambios realizados en el sistema y quién los hizo (solo administrador). */
public class bitacora extends JFrame {

    private final DefaultTableModel modelo = Estilo.modelo("Usuario", "Rol", "Acción", "Detalle", "Fecha", "Hora");
    private final JTable tabla = new JTable(modelo);
    private final TableRowSorter<DefaultTableModel> orden = new TableRowSorter<>(modelo);

    public bitacora() {
        Estilo.ventana(this, "Bitácora", 1100, 640);
        add(Estilo.header(this, "Bitácora", false), BorderLayout.NORTH);
        JPanel cuerpo = Estilo.cuerpo();
        add(cuerpo, BorderLayout.CENTER);

        JTextField buscar = Estilo.campo(24);
        buscar.setToolTipText("Filtra por usuario, acción o detalle");
        buscar.getDocument().addDocumentListener(new DocumentListener() {
            private void f() {
                String t = buscar.getText().trim();
                orden.setRowFilter(t.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(t)));
            }
            public void insertUpdate(DocumentEvent e) { f(); }
            public void removeUpdate(DocumentEvent e) { f(); }
            public void changedUpdate(DocumentEvent e) { f(); }
        });
        Estilo.Boton actualizar = Estilo.boton("Actualizar");
        actualizar.addActionListener(e -> cargar());

        JPanel norte = new JPanel(new GridLayout(0, 1, 0, 2));
        norte.setOpaque(false);
        norte.add(Estilo.titulo("Cambios Realizados"));
        norte.add(Estilo.barra(Estilo.texto("Buscar:"), buscar, actualizar));
        cuerpo.add(norte, BorderLayout.NORTH);

        tabla.setRowSorter(orden);
        int[] anchos = {200, 100, 150, 400, 90, 80};
        for (int i = 0; i < anchos.length; i++) tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        cuerpo.add(Estilo.tabla(tabla), BorderLayout.CENTER);
        cargar();
    }

    private void cargar() {
        modelo.setRowCount(0);
        try {
            for (Object[] f : ServicioEscolar.getInstancia().listarBitacora()) modelo.addRow(f);
        } catch (SQLException ex) {
            Estilo.error(this, ex);
        }
    }
}
