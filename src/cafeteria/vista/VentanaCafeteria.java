package cafeteria.vista;

import cafeteria.modelo.CalculadoraDescuento;
import cafeteria.modelo.Pedido;
import cafeteria.modelo.Producto;
import cafeteria.modelo.ResultadoDescuento;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class VentanaCafeteria extends JFrame {

    private final CalculadoraDescuento calculadora;
    private final Pedido pedido = new Pedido();
    private Consumer<ResultadoDescuento> alCalcular = resultado -> { };

    private final JComboBox<Producto> comboProductos = new JComboBox<>();
    private final JTextField campoMonto = new JTextField();
    private final JButton botonAgregar = new JButton("Agregar al pedido");
    private final JButton botonCalcular = new JButton("Calcular Descuento");
    private final JButton botonNuevo = new JButton("Nuevo pedido");
    private final JTextArea areaResultado = new JTextArea(14, 40);

    public VentanaCafeteria(CalculadoraDescuento calculadora) {
        this.calculadora = calculadora;
        setTitle("Cafetería - Descuentos de pedidos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(crearPanelPrincipal());
        registrarEventos();
        setSize(780, 540);
        setLocationRelativeTo(null);
    }

    private JPanel crearPanelPrincipal() {
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel titulo = new JLabel("Cálculo de descuentos de la cafetería", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));

        JPanel panelFormulario = new JPanel(new GridLayout(2, 3, 10, 10));
        panelFormulario.add(new JLabel("Producto del menú:"));
        panelFormulario.add(comboProductos);
        panelFormulario.add(botonAgregar);
        panelFormulario.add(new JLabel("Monto total ($):"));
        panelFormulario.add(campoMonto);
        panelFormulario.add(botonCalcular);

        JPanel panelSuperior = new JPanel(new BorderLayout(10, 10));
        panelSuperior.add(titulo, BorderLayout.NORTH);
        panelSuperior.add(panelFormulario, BorderLayout.CENTER);

        areaResultado.setEditable(false);
        areaResultado.setLineWrap(true);
        areaResultado.setWrapStyleWord(true);
        areaResultado.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(areaResultado);
        scroll.setBorder(BorderFactory.createTitledBorder("Resultado y mensajes"));

        JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelInferior.add(new JLabel("Regla: si el total es mayor a $10 se aplica 15 % de descuento"));
        panelInferior.add(botonNuevo);

        panelPrincipal.add(panelSuperior, BorderLayout.NORTH);
        panelPrincipal.add(scroll, BorderLayout.CENTER);
        panelPrincipal.add(panelInferior, BorderLayout.SOUTH);
        return panelPrincipal;
    }

    private void registrarEventos() {
        botonAgregar.addActionListener(e -> agregarProducto());
        botonCalcular.addActionListener(e -> calcularDescuento());
        campoMonto.addActionListener(e -> calcularDescuento());
        botonNuevo.addActionListener(e -> nuevoPedido());
    }

    public void setAlCalcular(Consumer<ResultadoDescuento> alCalcular) {
        this.alCalcular = alCalcular;
    }

    public void cargarProductos(List<Producto> productos) {
        comboProductos.removeAllItems();
        for (Producto producto : productos) {
            comboProductos.addItem(producto);
        }
        botonAgregar.setEnabled(!productos.isEmpty());
    }

    public void mostrarMensaje(String mensaje) {
        areaResultado.append(mensaje + "\n");
    }

    private void agregarProducto() {
        Producto producto = (Producto) comboProductos.getSelectedItem();
        if (producto == null) {
            return;
        }
        pedido.agregarProducto(producto);
        campoMonto.setText(String.format("%.2f", pedido.calcularTotal()));
        mostrarMensaje("Agregado: " + producto);
    }

    private void calcularDescuento() {
        String texto = campoMonto.getText().trim();
        if (texto.isEmpty()) {
            mostrarMensaje("Error: escriba el monto total del pedido.");
            return;
        }
        try {
            double monto = Double.parseDouble(texto.replace(",", "."));
            ResultadoDescuento resultado = calculadora.calcular(monto);
            mostrarResultado(resultado);
            alCalcular.accept(resultado);
        } catch (NumberFormatException e) {
            mostrarMensaje("Error: el monto \"" + texto + "\" no es un número válido.");
        } catch (IllegalArgumentException e) {
            mostrarMensaje("Error: " + e.getMessage());
        }
    }

    private void mostrarResultado(ResultadoDescuento resultado) {
        mostrarMensaje("----------------------------------------");
        mostrarMensaje(String.format("Monto total:      $%.2f", resultado.total()));
        mostrarMensaje(String.format("Descuento:        $%.2f", resultado.descuento()));
        mostrarMensaje(String.format("TOTAL A PAGAR:    $%.2f", resultado.totalFinal()));
        if (resultado.descuento() > 0) {
            mostrarMensaje(String.format("Se aplicó un descuento del %.0f %%.",
                    resultado.descuento() * 100 / resultado.total()));
        } else {
            mostrarMensaje("No aplica descuento para este monto.");
        }
        mostrarMensaje("----------------------------------------");
    }

    private void nuevoPedido() {
        pedido.limpiar();
        campoMonto.setText("");
        mostrarMensaje("Nuevo pedido iniciado.");
    }
}
