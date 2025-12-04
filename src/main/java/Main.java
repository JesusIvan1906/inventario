import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Establecer fuente global antes de crear ventanas
            Estilos.setUIFont(new javax.swing.plaf.FontUIResource("Segoe UI", java.awt.Font.PLAIN, 12));

            SistemaInventario frame = new SistemaInventario();
            frame.setVisible(true);
        });
    }
}