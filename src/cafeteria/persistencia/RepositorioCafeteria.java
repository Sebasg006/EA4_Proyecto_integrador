package cafeteria.persistencia;

import cafeteria.modelo.Bebida;
import cafeteria.modelo.Comida;
import cafeteria.modelo.Producto;
import cafeteria.modelo.ResultadoDescuento;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class RepositorioCafeteria {

    private static final String DRIVER = "org.sqlite.JDBC";

    private final String url;

    public RepositorioCafeteria(String url) {
        this.url = url;
    }

    public String getUrl() {
        return url;
    }

    public void inicializar() throws ClassNotFoundException, SQLException {
        Class.forName(DRIVER);
        try (Connection conexion = DriverManager.getConnection(url);
             Statement sentencia = conexion.createStatement()) {
            sentencia.executeUpdate("CREATE TABLE IF NOT EXISTS productos ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "nombre TEXT NOT NULL, "
                    + "tipo TEXT NOT NULL, "
                    + "precio REAL NOT NULL, "
                    + "tamano TEXT, "
                    + "para_llevar INTEGER DEFAULT 0)");
            sentencia.executeUpdate("CREATE TABLE IF NOT EXISTS pedidos ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "total REAL NOT NULL, "
                    + "descuento REAL NOT NULL, "
                    + "total_final REAL NOT NULL, "
                    + "fecha TEXT DEFAULT CURRENT_TIMESTAMP)");
            try (ResultSet resultado = sentencia.executeQuery("SELECT COUNT(*) FROM productos")) {
                if (resultado.next() && resultado.getInt(1) == 0) {
                    insertarMenuInicial(conexion);
                }
            }
        }
    }

    private void insertarMenuInicial(Connection conexion) throws SQLException {
        String sql = "INSERT INTO productos (nombre, tipo, precio, tamano, para_llevar) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            agregarFila(sentencia, "Café americano", "BEBIDA", 2.00, "Pequeño", false);
            agregarFila(sentencia, "Capuchino", "BEBIDA", 3.50, "Grande", false);
            agregarFila(sentencia, "Chocolate caliente", "BEBIDA", 3.00, "Pequeño", false);
            agregarFila(sentencia, "Croissant", "COMIDA", 2.50, null, false);
            agregarFila(sentencia, "Sándwich de pollo", "COMIDA", 5.00, null, true);
            agregarFila(sentencia, "Torta de chocolate", "COMIDA", 4.00, null, false);
            sentencia.executeBatch();
        }
    }

    private void agregarFila(PreparedStatement sentencia, String nombre, String tipo, double precio,
                             String tamano, boolean paraLlevar) throws SQLException {
        sentencia.setString(1, nombre);
        sentencia.setString(2, tipo);
        sentencia.setDouble(3, precio);
        sentencia.setString(4, tamano);
        sentencia.setInt(5, paraLlevar ? 1 : 0);
        sentencia.addBatch();
    }

    public List<Producto> listarProductos() throws SQLException {
        List<Producto> productos = new ArrayList<>();
        String sql = "SELECT nombre, tipo, precio, tamano, para_llevar FROM productos ORDER BY id";
        try (Connection conexion = DriverManager.getConnection(url);
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                String nombre = resultado.getString("nombre");
                double precio = resultado.getDouble("precio");
                if ("BEBIDA".equals(resultado.getString("tipo"))) {
                    productos.add(new Bebida(nombre, precio, resultado.getString("tamano")));
                } else {
                    productos.add(new Comida(nombre, precio, resultado.getInt("para_llevar") == 1));
                }
            }
        }
        return productos;
    }

    public int guardarPedido(ResultadoDescuento pedido) throws SQLException {
        String sql = "INSERT INTO pedidos (total, descuento, total_final) VALUES (?, ?, ?)";
        try (Connection conexion = DriverManager.getConnection(url);
             PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setDouble(1, pedido.total());
            sentencia.setDouble(2, pedido.descuento());
            sentencia.setDouble(3, pedido.totalFinal());
            sentencia.executeUpdate();
            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                return llaves.next() ? llaves.getInt(1) : 0;
            }
        }
    }
}
