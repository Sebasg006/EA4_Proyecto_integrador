package cafeteria;

import cafeteria.controlador.ControladorCafeteria;
import javax.swing.SwingUtilities;

public class Main {

    private static final String URL_POR_DEFECTO = "jdbc:sqlite:cafeteria.db";

    public static void main(String[] args) {
        String url = args.length > 0 ? args[0] : URL_POR_DEFECTO;
        SwingUtilities.invokeLater(() -> new ControladorCafeteria(url).iniciar());
    }
}
