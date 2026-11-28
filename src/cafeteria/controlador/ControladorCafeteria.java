package cafeteria.controlador;

import cafeteria.modelo.CalculadoraDescuento;
import cafeteria.modelo.Producto;
import cafeteria.modelo.ReglasDescuento;
import cafeteria.modelo.ResultadoDescuento;
import cafeteria.persistencia.RepositorioCafeteria;
import cafeteria.vista.VentanaCafeteria;
import java.sql.SQLException;
import java.util.List;

public class ControladorCafeteria {

    private final RepositorioCafeteria repositorio;
    private final VentanaCafeteria ventana;
    private boolean conectado;

    public ControladorCafeteria(String urlBaseDatos) {
        this.repositorio = new RepositorioCafeteria(urlBaseDatos);
        this.ventana = new VentanaCafeteria(new CalculadoraDescuento(ReglasDescuento.POR_MONTO));
        this.ventana.setAlCalcular(this::guardarPedido);
    }

    public void iniciar() {
        ventana.setVisible(true);
        conectarBaseDatos();
    }

    private void conectarBaseDatos() {
        ventana.mostrarMensaje("intendtando conectar a la base de datos: " + repositorio.getUrl());
        try {
            repositorio.inicializar();
            List<Producto> productos = repositorio.listarProductos();
            ventana.cargarProductos(productos);
            conectado = true;
            ventana.mostrarMensaje("conexio exitosa. Se cargaron " + productos.size() + " productos del menú.");
        } catch (ClassNotFoundException e) {
            ventana.mostrarMensaje("ERROR: no se econto el driver JDBC (" + e.getMessage() + ").");
            ventana.mostrarMensaje("revise que el archivo sqlite-jdbc este en la carpeta lib y en el classpath.");
            mostrarModoSinConexion();
        } catch (SQLException e) {
            ventana.mostrarMensaje("ERROR: falllo la conexion a la base de datos.");
            ventana.mostrarMensaje("Mensaje: " + e.getMessage());
            if (e.getSQLState() != null) {
                ventana.mostrarMensaje("cdigo sqllite: " + e.getSQLState());
            }
            mostrarModoSinConexion();
        }
        ventana.mostrarMensaje("");
    }

    private void mostrarModoSinConexion() {
        ventana.cargarProductos(List.of());
        ventana.mostrarMensaje("la aplicación sigue funcionando: escriba el monto total a mano.");
    }

    private void guardarPedido(ResultadoDescuento resultado) {
        if (!conectado) {
            ventana.mostrarMensaje("El pedido no se guardo porque no hay conexion a la base de datos.");
            return;
        }
        try {
            int id = repositorio.guardarPedido(resultado);
            ventana.mostrarMensaje("pedido #" + id + " guardado en la base de datos.");
        } catch (SQLException e) {
            ventana.mostrarMensaje("erroe al guardar el peddo: " + e.getMessage());
        }
    }
}
