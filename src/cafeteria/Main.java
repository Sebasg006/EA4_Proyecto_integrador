package cafeteria;

import cafeteria.modelo.Bebida;
import cafeteria.modelo.CalculadoraDescuento;
import cafeteria.modelo.Comida;
import cafeteria.modelo.Producto;
import cafeteria.modelo.ReglasDescuento;
import cafeteria.vista.VentanaCafeteria;
import java.util.List;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CalculadoraDescuento calculadora = new CalculadoraDescuento(ReglasDescuento.POR_MONTO);
            VentanaCafeteria ventana = new VentanaCafeteria(calculadora);
            List<Producto> menu = List.of(
                    new Bebida("Café americano", 2.00, "Pequeño"),
                    new Bebida("Capuchino", 3.50, "Grande"),
                    new Comida("Croissant", 2.50, false),
                    new Comida("Sándwich de pollo", 5.00, true));
            ventana.cargarProductos(menu);
            ventana.setVisible(true);
        });
    }
}
