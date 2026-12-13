package fabrica;

import javax.swing.JFrame;
import pages.grupos;


public class PersonalInicioCreator extends PantallaInicioCreator {
    @Override public JFrame crearPantalla() { return new grupos(); }
}
