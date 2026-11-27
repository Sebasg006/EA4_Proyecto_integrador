# EA4 Proyecto integrador - Descuentos de la cafeteria

Aplicacion en Java (Swing + JDBC con SQLite) que calcula el descuento de los pedidos de una cafeteria.
Regla: si el total es mayor a $10 se aplica 15 % de descuento, si no 0 %.

## Estructura

- `src/cafeteria/modelo`: Producto, Bebida, Comida, Pedido, ReglaDescuento (interfaz funcional), ReglasDescuento (lambdas), CalculadoraDescuento, ResultadoDescuento
- `src/cafeteria/vista`: VentanaCafeteria (JFrame)
- `src/cafeteria/persistencia`: RepositorioCafeteria (JDBC)
- `src/cafeteria/controlador`: ControladorCafeteria
- `lib`: driver sqlite-jdbc-3.42.0.0.jar

## Compilar y ejecutar

```
javac -d out $(find src -name "*.java")
java -cp "out:lib/*" cafeteria.Main
```

En Windows el classpath se separa con `;` en vez de `:`.
