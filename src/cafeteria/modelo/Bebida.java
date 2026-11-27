package cafeteria.modelo;

public class Bebida extends Producto {

    private static final double RECARGO_GRANDE = 1.00;

    private final String tamano;

    public Bebida(String nombre, double precioBase, String tamano) {
        super(nombre, precioBase);
        this.tamano = tamano;
    }

    public String getTamano() {
        return tamano;
    }

    @Override
    public double calcularPrecio() {
        if ("Grande".equalsIgnoreCase(tamano)) {
            return getPrecioBase() + RECARGO_GRANDE;
        }
        return getPrecioBase();
    }

    @Override
    public String getTipo() {
        return "Bebida " + tamano;
    }
}
