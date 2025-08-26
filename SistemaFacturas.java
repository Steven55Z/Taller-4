import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.*;

public class SistemaFacturas {
    private static HashMap<String, Factura> facturas = new HashMap<>();
    private static final String FILE_NAME = "facturas.txt";

    public static void main(String[] args) {
        // Cargar facturas desde archivo
        cargarFacturas();

        JFrame frame = new JFrame("Gestión de Facturas");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 300);

        JPanel panel = new JPanel();
        frame.add(panel);
        placeComponents(panel);

        frame.setVisible(true);
    }

    private static void placeComponents(JPanel panel) {
        panel.setLayout(new GridLayout(5, 1));

        JButton btnRegistrar = new JButton("Registrar Factura");
        JButton btnConsultar = new JButton("Consultar Factura");
        JButton btnMostrar = new JButton("Guardar Facturas");
        JButton btnSalir = new JButton("Salir");

        btnRegistrar.addActionListener(e -> registrarFactura());
        btnConsultar.addActionListener(e -> consultarFactura());
        btnMostrar.addActionListener(e -> guardarFacturas());
        btnSalir.addActionListener(e -> System.exit(0));

        panel.add(btnRegistrar);
        panel.add(btnConsultar);
        panel.add(btnMostrar);
        panel.add(btnSalir);
    }

    private static void registrarFactura() {
        String numero = JOptionPane.showInputDialog("Ingrese el número de factura:");
        if (numero == null || numero.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Número de factura no válido.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (facturas.containsKey(numero)) {
            JOptionPane.showMessageDialog(null, "La factura ya existe.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String cliente = JOptionPane.showInputDialog("Ingrese el nombre del cliente:");
        if (cliente == null || cliente.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Nombre de cliente no válido.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Factura factura = new Factura(numero, cliente);

        // Registro de ítems
        boolean agregarMas = true;
        while (agregarMas) {
            String descripcion = JOptionPane.showInputDialog("Ingrese la descripción del ítem:");
            if (descripcion == null || descripcion.trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Descripción no válida.", "Error", JOptionPane.ERROR_MESSAGE);
                continue;
            }

            int cantidad;
            try {
                cantidad = Integer.parseInt(JOptionPane.showInputDialog("Ingrese la cantidad:"));
                if (cantidad <= 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Cantidad no válida.", "Error", JOptionPane.ERROR_MESSAGE);
                continue;
            }

            double precio;
            try {
                precio = Double.parseDouble(JOptionPane.showInputDialog("Ingrese el precio:"));
                if (precio <= 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Precio no válido.", "Error", JOptionPane.ERROR_MESSAGE);
                continue;
            }

            factura.addItem(new Item(descripcion, cantidad, precio));

            int opcion = JOptionPane.showConfirmDialog(null, "¿Desea agregar otro ítem?", "Confirmar", JOptionPane.YES_NO_OPTION);
            agregarMas = (opcion == JOptionPane.YES_OPTION);
        }

        facturas.put(numero, factura);
        JOptionPane.showMessageDialog(null, "Factura registrada correctamente.");
    }

    private static void consultarFactura() {
        String numero = JOptionPane.showInputDialog("Ingrese el número de factura a consultar:");
        if (numero == null || numero.trim().isEmpty()) return;

        if (facturas.containsKey(numero)) {
            JOptionPane.showMessageDialog(null, facturas.get(numero).toString());
        } else {
            JOptionPane.showMessageDialog(null, "Factura no se encuentra registrada.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void guardarFacturas() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Factura factura : facturas.values()) {
                writer.write(factura.toFileFormat() + "\n");
            }
            JOptionPane.showMessageDialog(null, "Facturas guardadas en " + FILE_NAME);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error al guardar el archivo.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void cargarFacturas() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            Factura factura = null;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Factura:")) {
                    if (factura != null) facturas.put(factura.getNumero(), factura);
                    String[] parts = line.split(",");
                    String numero = parts[0].split(":")[1].trim();
                    String cliente = parts[1].split(":")[1].trim();
                    factura = new Factura(numero, cliente);
                } else if (line.startsWith("Item:")) {
                    String[] parts = line.split(",");
                    String descripcion = parts[0].split(":")[1].trim();
                    int cantidad = Integer.parseInt(parts[1].split(":")[1].trim());
                    double precio = Double.parseDouble(parts[2].split(":")[1].trim());
                    factura.addItem(new Item(descripcion, cantidad, precio));
                }
            }
            if (factura != null) facturas.put(factura.getNumero(), factura);
        } catch (IOException | NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Error al cargar facturas desde archivo.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

// -------------------- Clase Factura --------------------
class Factura {
    private String numero;
    private String cliente;
    private ArrayList<Item> items = new ArrayList<>();

    public Factura(String numero, String cliente) {
        this.numero = numero;
        this.cliente = cliente;
    }

    public void addItem(Item item) {
        items.add(item);
    }

    public String getNumero() {
        return numero;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Factura: ").append(numero).append("\nCliente: ").append(cliente).append("\nItems:\n");
        double total = 0;
        for (Item item : items) {
            sb.append(item).append("\n");
            total += item.getSubtotal();
        }
        sb.append("TOTAL: ").append(total);
        return sb.toString();
    }

    public String toFileFormat() {
        StringBuilder sb = new StringBuilder();
        sb.append("Factura: ").append(numero).append(", Cliente: ").append(cliente).append("\n");
        for (Item item : items) {
            sb.append("Item: ").append(item.getDescripcion())
              .append(", Cantidad: ").append(item.getCantidad())
              .append(", Precio: ").append(item.getPrecio()).append("\n");
        }
        return sb.toString();
    }
}

// -------------------- Clase Item --------------------
class Item {
    private String descripcion;
    private int cantidad;
    private double precio;

    public Item(String descripcion, int cantidad, double precio) {
        this.descripcion = descripcion;
        this.cantidad = cantidad;
        this.precio = precio;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getPrecio() {
        return precio;
    }

    public double getSubtotal() {
        return cantidad * precio;
    }

    @Override
    public String toString() {
        return descripcion + " - Cant: " + cantidad + " - Precio: " + precio + " - Subtotal: " + getSubtotal();
    }
}

