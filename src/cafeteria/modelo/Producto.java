package cafeteria.modelo;

public abstract class Producto {

    private final String nombre;
    private final double precioBase;

    protected Producto(String nombre, double precioBase) {
        this.nombre = nombre;
        this.precioBase = precioBase;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public abstract double calcularPrecio();

    public abstract String getTipo();

    @Override
    public String toString() {
        return getTipo() + " - " + nombre + " ($" + String.format("%.2f", calcularPrecio()) + ")";
    }
}
