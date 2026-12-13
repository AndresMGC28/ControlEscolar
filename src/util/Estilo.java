package util;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/** Tema visual y componentes reutilizables (verde institucional, Rockwell). */
public final class Estilo {

    private Estilo() {}

    public static final Color VERDE_OSCURO = new Color(59, 136, 59);
    public static final Color VERDE_MEDIO = new Color(115, 196, 129);
    public static final Color VERDE_CLARO = new Color(181, 215, 168);
    public static final Color HEADER = new Color(147, 200, 125);
    public static final Color TEXTO = new Color(33, 33, 33);
    public static final Color ROJO = new Color(176, 58, 46);

    public static Font fuente(int estilo, int tam) {
        return new Font("Rockwell", estilo, tam);   // si no existe, Java usa una fuente por defecto
    }

    // ---------------------------------------------------------------- botones
    public static class Boton extends JButton {
        private Color base;

        public Boton(String texto, Color base) {
            super(texto);
            setFont(fuente(Font.PLAIN, 14));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setMargin(new Insets(6, 16, 6, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBase(base);
        }

        public void setBase(Color c) {
            base = c;
            int lum = (c.getRed() * 299 + c.getGreen() * 587 + c.getBlue() * 114) / 1000;
            setForeground(lum < 150 ? Color.WHITE : TEXTO);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = base;
            if (!isEnabled()) c = new Color(205, 205, 205);
            else if (getModel().isPressed()) c = base.darker();
            else if (getModel().isRollover())
                c = new Color(Math.min(255, base.getRed() + 22), Math.min(255, base.getGreen() + 22), Math.min(255, base.getBlue() + 22));
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.setColor(new Color(0, 0, 0, 70));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static Boton boton(String t)        { return new Boton(t, VERDE_OSCURO); }
    public static Boton botonClaro(String t)   { return new Boton(t, Color.WHITE); }
    public static Boton botonPeligro(String t) { return new Boton(t, ROJO); }

    // ----------------------------------------------------------------- campos
    private static Border bordeCampo() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(150, 150, 150)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8));
    }

    public static JTextField campo(int columnas) {
        JTextField f = new JTextField(columnas);
        f.setFont(fuente(Font.PLAIN, 14));
        f.setBorder(bordeCampo());
        return f;
    }

    private static void dibujarHint(Graphics g, JComponent c, String hint, boolean centrado) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(new Color(170, 170, 170));
        g2.setFont(c.getFont());
        FontMetrics fm = g2.getFontMetrics();
        int x = centrado ? (c.getWidth() - fm.stringWidth(hint)) / 2 : c.getInsets().left;
        int y = (c.getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(hint, x, y);
        g2.dispose();
    }

    /** Campo de texto con texto de ayuda (placeholder). */
    public static class Campo extends JTextField {
        private final String hint;
        public Campo(String hint, int columnas, boolean centrado) {
            super(columnas);
            this.hint = hint;
            setFont(fuente(Font.PLAIN, 18));
            setBorder(bordeCampo());
            if (centrado) setHorizontalAlignment(CENTER);
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) dibujarHint(g, this, hint, getHorizontalAlignment() == CENTER);
        }
    }

    /** Campo de contraseña con texto de ayuda. */
    public static class Clave extends JPasswordField {
        private final String hint;
        public Clave(String hint, int columnas, boolean centrado) {
            super(columnas);
            this.hint = hint;
            setFont(fuente(Font.PLAIN, 18));
            setBorder(bordeCampo());
            if (centrado) setHorizontalAlignment(CENTER);
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getPassword().length == 0) dibujarHint(g, this, hint, getHorizontalAlignment() == CENTER);
        }
    }

    // --------------------------------------------------------------- ventanas
    public static void ventana(JFrame f, String titulo, int w, int h) {
        f.setTitle("Control Escolar TESCo - " + titulo);
        f.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        f.setSize(w, h);
        f.setMinimumSize(new Dimension(Math.min(w, 720), Math.min(h, 480)));
        f.setLocationRelativeTo(null);
        f.getContentPane().setBackground(VERDE_CLARO);
    }

    public static JPanel cuerpo() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(VERDE_CLARO);
        p.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        return p;
    }

    public static JLabel titulo(String t) {
        JLabel l = new JLabel(t);
        l.setFont(fuente(Font.PLAIN, 24));
        l.setForeground(TEXTO);
        return l;
    }

    public static JLabel texto(String t) {
        JLabel l = new JLabel(t);
        l.setFont(fuente(Font.PLAIN, 14));
        l.setForeground(TEXTO);
        return l;
    }

    public static JPanel barra(JComponent... cs) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        p.setOpaque(false);
        for (JComponent c : cs) p.add(c);
        return p;
    }

    /** Barra superior: logo/título a la izquierda; Bitácora, Inicio y Salir a la derecha. */
    public static JPanel header(JFrame f, String titulo, boolean conBitacora) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(HEADER);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, VERDE_OSCURO),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        JLabel t = new JLabel("TESCo  |  " + titulo);
        t.setFont(fuente(Font.PLAIN, 24));
        t.setForeground(TEXTO);
        JPanel r = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        r.setOpaque(false);
        JLabel u = new JLabel(Sesion.getInstancia().etiqueta());
        u.setFont(fuente(Font.PLAIN, 12));
        r.add(u);
        if (conBitacora) {
            Boton b = botonClaro("Bitácora");
            b.addActionListener(e -> { new pages.bitacora().setVisible(true); f.dispose(); });
            r.add(b);
        }
        Boton i = botonClaro("Inicio");
        i.addActionListener(e -> Sesion.getInstancia().irInicio(f));
        Boton s = botonClaro("Salir");
        s.addActionListener(e -> Sesion.getInstancia().salir(f));
        r.add(i);
        r.add(s);
        p.add(t, BorderLayout.WEST);
        p.add(r, BorderLayout.EAST);
        return p;
    }

    // ----------------------------------------------------------------- tablas
    public static DefaultTableModel modelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    public static JScrollPane tabla(JTable t) {
        t.setRowHeight(30);
        t.setFont(fuente(Font.PLAIN, 14));
        t.setGridColor(new Color(200, 200, 200));
        t.setSelectionBackground(VERDE_MEDIO);
        t.setSelectionForeground(Color.BLACK);
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JTableHeader h = t.getTableHeader();
        h.setBackground(new Color(200, 200, 200));
        h.setForeground(TEXTO);
        h.setFont(fuente(Font.BOLD, 14));
        h.setReorderingAllowed(false);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(tb, v, sel, foc, r, c);
                if (!sel) comp.setBackground(r % 2 == 0 ? Color.WHITE : new Color(238, 238, 238));
                return comp;
            }
        });
        JScrollPane sp = new JScrollPane(t);
        sp.getViewport().setBackground(Color.WHITE);
        sp.setBorder(BorderFactory.createLineBorder(new Color(150, 150, 150)));
        return sp;
    }

    // -------------------------------------------------------------- formularios
    public static void fila(JPanel p, int fila, String etiqueta, JComponent c) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = fila;
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0;
        p.add(texto(etiqueta), g);
        g.gridx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        p.add(c, g);
    }

    public static void filaAncha(JPanel p, int fila, JComponent c) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = fila;
        g.gridx = 0;
        g.gridwidth = 2;
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;
        p.add(c, g);
    }

    /** Vacío = null; acepta coma decimal; rango 0-100. */
    public static Double parseCal(String s) {
        s = s.trim().replace(',', '.');
        if (s.isEmpty()) return null;
        double d = Double.parseDouble(s);
        if (d < 0 || d > 100) throw new NumberFormatException("fuera de rango");
        return d;
    }

    // ---------------------------------------------------------------- mensajes
    public static void error(Component p, Exception ex) {
        JOptionPane.showMessageDialog(p, "Ocurrió un error con la base de datos:\n" + ex.getMessage()
                + "\n\nVerifica que MySQL esté activo y que ejecutaste el script SQL.", "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void aviso(Component p, String msg) {
        JOptionPane.showMessageDialog(p, msg, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    public static void info(Component p, String msg) {
        JOptionPane.showMessageDialog(p, msg, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmar(Component p, String msg) {
        return JOptionPane.showConfirmDialog(p, msg, "Confirmar", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
