package fabrica;

import javax.swing.JFrame;

public abstract class PantallaInicioCreator {

  
    public abstract JFrame crearPantalla();


    public void mostrar(JFrame actual) {
        JFrame nueva = crearPantalla();
        nueva.setVisible(true);
        actual.dispose();
    }


    public static PantallaInicioCreator para(String rol) {
        if ("ADMIN".equals(rol)) return new AdminInicioCreator();
        return new PersonalInicioCreator();
    }
}
