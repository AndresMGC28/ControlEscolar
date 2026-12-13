package pages;

import dao.ServicioEscolar;
import fabrica.PantallaInicioCreator;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import util.Estilo;
import util.Sesion;


public class iniciar extends JFrame {

    private final Estilo.Campo txtUsuario = new Estilo.Campo("2026@tesco.educ", 20, true);
    private final Estilo.Clave txtClave = new Estilo.Clave("Contraseña", 20, true);
    private final JLabel lblError = new JLabel(" ", SwingConstants.CENTER);
    private final Estilo.Boton btnIniciar = Estilo.boton("Iniciar");
    private final Estilo.Boton btnAdmin = Estilo.botonClaro("Administrador");

    public iniciar() {
        Estilo.ventana(this, "Inicio de sesión", 460, 620);
        setResizable(false);

        JPanel fondo = new JPanel(new GridBagLayout());
        fondo.setBackground(Estilo.VERDE_OSCURO);

        JPanel tarjeta = new JPanel(new GridBagLayout());
        tarjeta.setBackground(Estilo.VERDE_MEDIO);
        tarjeta.setBorder(BorderFactory.createEmptyBorder(34, 34, 34, 34));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.insets = new Insets(4, 0, 4, 0);

        JLabel titulo = new JLabel("Control Escolar", SwingConstants.CENTER);
        titulo.setFont(Estilo.fuente(Font.PLAIN, 34));
        JLabel sub = new JLabel("Tecnológico de Estudios Superiores de Coacalco", SwingConstants.CENTER);
        sub.setFont(Estilo.fuente(Font.PLAIN, 11));

        JLabel lblU = new JLabel("Usuario", SwingConstants.CENTER);
        lblU.setFont(Estilo.fuente(Font.PLAIN, 18));
        JLabel lblC = new JLabel("Contraseña", SwingConstants.CENTER);
        lblC.setFont(Estilo.fuente(Font.PLAIN, 18));

        JCheckBox mostrar = new JCheckBox("Mostrar contraseña");
        mostrar.setOpaque(false);
        mostrar.setFont(Estilo.fuente(Font.PLAIN, 12));
        mostrar.setHorizontalAlignment(SwingConstants.CENTER);
        char eco = txtClave.getEchoChar();
        mostrar.addActionListener(e -> txtClave.setEchoChar(mostrar.isSelected() ? (char) 0 : eco));

        lblError.setForeground(new Color(150, 20, 20));
        lblError.setFont(Estilo.fuente(Font.BOLD, 12));

        btnIniciar.setFont(Estilo.fuente(Font.PLAIN, 18));
        btnAdmin.setFont(Estilo.fuente(Font.PLAIN, 18));

        int y = 0;
        g.gridy = y++; tarjeta.add(titulo, g);
        g.gridy = y++; tarjeta.add(sub, g);
        g.gridy = y++; g.insets = new Insets(26, 0, 4, 0); tarjeta.add(lblU, g);
        g.insets = new Insets(4, 0, 4, 0);
        g.gridy = y++; tarjeta.add(txtUsuario, g);
        g.gridy = y++; tarjeta.add(lblC, g);
        g.gridy = y++; tarjeta.add(txtClave, g);
        g.gridy = y++; tarjeta.add(mostrar, g);
        g.gridy = y++; tarjeta.add(lblError, g);
        g.gridy = y++; g.insets = new Insets(10, 40, 6, 40); tarjeta.add(btnIniciar, g);
        g.gridy = y++; g.insets = new Insets(6, 40, 6, 40); tarjeta.add(btnAdmin, g);

        fondo.add(tarjeta);
        add(fondo, BorderLayout.CENTER);

        btnIniciar.addActionListener(e -> autenticar(false));
        btnAdmin.addActionListener(e -> autenticar(true));
        txtUsuario.addActionListener(e -> txtClave.requestFocus());
        txtClave.addActionListener(e -> autenticar(false));
        getRootPane().setDefaultButton(btnIniciar);
    }

    private void autenticar(boolean admin) {
        String correo = txtUsuario.getText().trim();
        String pass = new String(txtClave.getPassword());
        if (correo.isEmpty() || pass.isEmpty()) {
            lblError.setText("Escribe tu usuario y contraseña.");
            return;
        }
        try {
            boolean ok = admin ? ServicioEscolar.getInstancia().loginAdmin(correo, pass) : ServicioEscolar.getInstancia().login(correo, pass);
            if (!ok) {
                lblError.setText(admin ? "Credenciales de administrador incorrectas."
                        : "Usuario o contraseña incorrectos (o usuario inactivo).");
                txtClave.setText("");
                return;
            }
            ServicioEscolar.getInstancia().registrar("LOGIN", "Inicio de sesión");
            // Factory Method: el creador según el rol decide qué pantalla se abre
            PantallaInicioCreator.para(Sesion.getInstancia().getRol()).mostrar(this);
        } catch (SQLException ex) {
            Estilo.error(this, ex);
        }
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new iniciar().setVisible(true));
    }
}
