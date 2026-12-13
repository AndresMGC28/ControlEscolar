package fabrica;

import javax.swing.JFrame;
import pages.admin;

public class AdminInicioCreator extends PantallaInicioCreator {
    @Override public JFrame crearPantalla() { return new admin(); }
}
