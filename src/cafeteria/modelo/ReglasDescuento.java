package cafeteria.modelo;

public final class ReglasDescuento {

    public static final double MONTO_MINIMO = 10.0;
    public static final double PORCENTAJE = 0.15;

    public static final ReglaDescuento POR_MONTO =
            total -> total > MONTO_MINIMO ? total * PORCENTAJE : 0.0;

    public static final ReglaDescuento SIN_DESCUENTO = total -> 0.0;

    private ReglasDescuento() {
    }
}
