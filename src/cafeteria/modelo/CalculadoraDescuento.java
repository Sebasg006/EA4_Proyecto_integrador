package cafeteria.modelo;

public class CalculadoraDescuento {

    private final ReglaDescuento regla;

    public CalculadoraDescuento(ReglaDescuento regla) {
        this.regla = regla;
    }

    public ResultadoDescuento calcular(double total) {
        if (total < 0) {
            throw new IllegalArgumentException("el monto no puede ser negativo.");
        }
        double descuento = regla.calcularDescuento(total);
        return new ResultadoDescuento(total, descuento, total - descuento);
    }
}
