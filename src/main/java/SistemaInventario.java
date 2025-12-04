import javax.swing.*;
import java.awt.*;

public class SistemaInventario extends JFrame {
    private CardLayout cardsLayout;
    private JPanel cards;
    private CardLayout mainLayout;
    private JPanel mainPanel;

    // Referencias a los paneles principales
    private PanelInicio panelInicio;
    private PanelProductos panelProductos;
    private PanelAlmacenes panelAlmacenes;

    public SistemaInventario() {
        setTitle("Sistema de Inventario - Universidad de Sonora");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);

        // Conectar BD
        BaseDatos.conectarBD();
        BaseDatos.inicializarBaseDatos();

        cardsLayout = new CardLayout();
        cards = new JPanel(cardsLayout);

        // Pasar 'this' al login para que pueda llamar a loginExitoso()
        cards.add(new PanelLogin(this), "login");

        add(cards);
        cardsLayout.show(cards, "login");
    }

    public void loginExitoso() {
        reconstruirInterfazPrincipal();
    }

    private void reconstruirInterfazPrincipal() {
        if (mainPanel != null) cards.remove(mainPanel);

        mainLayout = new CardLayout();
        mainPanel = new JPanel(mainLayout);

        panelInicio = new PanelInicio();
        panelProductos = new PanelProductos();
        panelAlmacenes = new PanelAlmacenes();

        mainPanel.add(panelInicio, "inicio");
        mainPanel.add(panelProductos, "productos");
        mainPanel.add(panelAlmacenes, "almacenes");

        cards.add(mainPanel, "main");
        cardsLayout.show(cards, "main");
        mainLayout.show(mainPanel, "inicio");

        crearMenu();
    }

    private void crearMenu() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(Estilos.AZUL_UNISON);

        JMenu menu = new JMenu("Navegación");
        menu.setForeground(Color.WHITE);
        menu.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JMenuItem inicioItem = new JMenuItem("Inicio");
        JMenuItem productosItem = new JMenuItem("Productos");
        JMenuItem almacenesItem = new JMenuItem("Almacenes");
        JMenuItem cerrarSesionItem = new JMenuItem("Cerrar sesión");

        menu.add(inicioItem);

        String rol = Sesion.getInstancia().getRolActual();

        if (rol != null && (rol.equals("ADMIN") || rol.equals("PRODUCTOS"))) {
            menu.add(productosItem);
        } else { productosItem.setEnabled(false); }

        if (rol != null && (rol.equals("ADMIN") || rol.equals("ALMACENES"))) {
            menu.add(almacenesItem);
        } else { almacenesItem.setEnabled(false); }

        menu.addSeparator();
        menu.add(cerrarSesionItem);
        menuBar.add(menu);

        JLabel userInfo = new JLabel("Usuario: " + Sesion.getInstancia().getUsuarioActual() + " | Rol: " + rol);
        userInfo.setForeground(Color.WHITE);
        userInfo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        menuBar.add(Box.createHorizontalGlue());
        menuBar.add(userInfo);
        setJMenuBar(menuBar);

        // Actions
        inicioItem.addActionListener(e -> mainLayout.show(mainPanel, "inicio"));

        productosItem.addActionListener(e -> {
            if (rol.equals("ADMIN") || rol.equals("PRODUCTOS")) {
                panelProductos.cargarProductos();
                mainLayout.show(mainPanel, "productos");
            } else { JOptionPane.showMessageDialog(this, "Acceso Denegado", "Error", JOptionPane.WARNING_MESSAGE); }
        });

        almacenesItem.addActionListener(e -> {
            if (rol.equals("ADMIN") || rol.equals("ALMACENES")) {
                panelAlmacenes.cargarAlmacenes();
                mainLayout.show(mainPanel, "almacenes");
            } else { JOptionPane.showMessageDialog(this, "Acceso Denegado", "Error", JOptionPane.WARNING_MESSAGE); }
        });

        cerrarSesionItem.addActionListener(e -> {
            Sesion.getInstancia().cerrarSesion();
            setJMenuBar(null);
            cardsLayout.show(cards, "login");
        });
    }
}