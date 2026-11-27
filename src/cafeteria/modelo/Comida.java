package cafeteria.modelo;

public class Comida extends Producto {

    private static final double COSTO_EMPAQUE = 0.50;

    private final boolean paraLlevar;

    public Comida(String nombre, double precioBase, boolean paraLlevar) {
        super(nombre, precioBase);
        this.paraLlevar = paraLlevar;
    }

    public boolean isParaLlevar() {
        return paraLlevar;
    }

    @Override
    public double calcularPrecio() {
        if (paraLlevar) {
            return getPrecioBase() + COSTO_EMPAQUE;
        }
        return getPrecioBase();
    }

    @Override
    public String getTipo() {
        return paraLlevar ? "Comida para llevar" : "Comida";
    }
}
