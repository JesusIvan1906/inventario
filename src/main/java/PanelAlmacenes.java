import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class PanelAlmacenes extends JPanel {
    private JTable almacenesTable;
    private DefaultTableModel almacenesModel;
    private JTextField filtroAlmacenNombre;

    // Mapa estático o compartido si se necesita en productos, 
    // pero ProductsPanel lo cargará independientemente para desacoplar.

    public PanelAlmacenes() {
        setLayout(new BorderLayout(5, 5));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titulo = new JLabel("Gestión de Almacenes", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titulo.setForeground(Estilos.AZUL_UNISON);
        add(titulo, BorderLayout.NORTH);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);
        topPanel.add(crearPanelFiltrosAlmacenes(), BorderLayout.NORTH);
        add(topPanel, BorderLayout.NORTH);

        inicializarTabla();
        add(new JScrollPane(almacenesTable), BorderLayout.CENTER);

        String rol = Sesion.getInstancia().getRolActual();
        if (rol != null && (rol.equals("ADMIN") || rol.equals("ALMACENES"))) {
            add(crearPanelBotonesAlmacenes(), BorderLayout.SOUTH);
        }
    }

    private void inicializarTabla() {
        String[] columnas = {"ID", "Nombre", "Última Modificación", "Usuario Modificación"};
        almacenesModel = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        almacenesTable = new JTable(almacenesModel);
        almacenesTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        almacenesTable.setRowHeight(25);
        almacenesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        almacenesTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        almacenesTable.getTableHeader().setBackground(Estilos.AZUL_UNISON);
        almacenesTable.getTableHeader().setForeground(Color.WHITE);

        // Ocultar ID
        almacenesTable.getColumnModel().getColumn(0).setMinWidth(0);
        almacenesTable.getColumnModel().getColumn(0).setMaxWidth(0);
        almacenesTable.getColumnModel().getColumn(0).setWidth(0);
    }

    private JPanel crearPanelFiltrosAlmacenes() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Estilos.AZUL_UNISON, 2),
                "Filtros de Búsqueda", 0, 0, new Font("Segoe UI", Font.BOLD, 14), Estilos.AZUL_UNISON));

        filtroAlmacenNombre = new JTextField(20);
        Estilos.estilizarCampo(filtroAlmacenNombre);

        JButton buscarBtn = new JButton("Buscar");
        Estilos.estilizarBoton(buscarBtn, Estilos.DORADO_UNISON);
        buscarBtn.addActionListener(e -> aplicarFiltrosAlmacenes());

        JButton limpiarBtn = new JButton("Limpiar Filtros");
        Estilos.estilizarBoton(limpiarBtn, Estilos.AZUL_OSCURO_UNISON);
        limpiarBtn.addActionListener(e -> { filtroAlmacenNombre.setText(""); cargarAlmacenes(); });

        panel.add(new JLabel("Nombre:")); panel.add(filtroAlmacenNombre);
        panel.add(buscarBtn); panel.add(limpiarBtn);
        return panel;
    }

    private JPanel crearPanelBotonesAlmacenes() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panel.setBackground(Color.WHITE);

        JButton agregar = new JButton("Agregar Almacén");
        JButton modificar = new JButton("Modificar Almacén");
        JButton eliminar = new JButton("Eliminar Almacén");

        Estilos.estilizarBoton(agregar, new Color(34, 139, 34));
        Estilos.estilizarBoton(modificar, Estilos.DORADO_OSCURO_UNISON);
        Estilos.estilizarBoton(eliminar, new Color(220, 53, 69));

        agregar.addActionListener(e -> mostrarFormularioAlmacen(false));
        modificar.addActionListener(e -> {
            if (almacenesTable.getSelectedRow() == -1) { JOptionPane.showMessageDialog(this, "Seleccione un almacén."); return; }
            mostrarFormularioAlmacen(true);
        });
        eliminar.addActionListener(e -> eliminarAlmacen());

        panel.add(agregar); panel.add(modificar); panel.add(eliminar);
        return panel;
    }

    public void cargarAlmacenes() {
        almacenesModel.setRowCount(0);
        try {
            Statement stmt = Sesion.getInstancia().getConnection().createStatement();
            ResultSet rs = stmt.executeQuery("SELECT id, nombre, fecha_hora_ultima_modificacion, ultimo_usuario_en_modificar FROM almacenes ORDER BY nombre");
            while (rs.next()) {
                almacenesModel.addRow(new Object[]{
                        rs.getInt("id"), rs.getString("nombre"),
                        rs.getString("fecha_hora_ultima_modificacion"), rs.getString("ultimo_usuario_en_modificar")
                });
            }
            rs.close(); stmt.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar almacenes: " + e.getMessage());
        }
    }

    private void aplicarFiltrosAlmacenes() {
        almacenesModel.setRowCount(0);
        String sql = "SELECT id, nombre, fecha_hora_ultima_modificacion, ultimo_usuario_en_modificar FROM almacenes WHERE 1=1";
        if (!filtroAlmacenNombre.getText().trim().isEmpty()) {
            sql += " AND nombre LIKE '%" + filtroAlmacenNombre.getText().trim() + "%'";
        }
        try {
            Statement stmt = Sesion.getInstancia().getConnection().createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                almacenesModel.addRow(new Object[]{
                        rs.getInt("id"), rs.getString("nombre"),
                        rs.getString("fecha_hora_ultima_modificacion"), rs.getString("ultimo_usuario_en_modificar")
                });
            }
            rs.close(); stmt.close();
        } catch (SQLException e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
    }

    private void mostrarFormularioAlmacen(boolean esModificacion) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), esModificacion ? "Modificar Almacén" : "Agregar Almacén", true);
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(this);
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints(); gbc.insets = new Insets(8, 8, 8, 8); gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nombreField = new JTextField(20); Estilos.estilizarCampo(nombreField);
        int idAlmacen = -1;
        if (esModificacion) {
            int fila = almacenesTable.getSelectedRow();
            idAlmacen = (int) almacenesModel.getValueAt(fila, 0);
            nombreField.setText((String) almacenesModel.getValueAt(fila, 1));
        }
        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1; panel.add(nombreField, gbc);

        JButton guardarBtn = new JButton(esModificacion ? "Guardar" : "Agregar");
        Estilos.estilizarBoton(guardarBtn, esModificacion ? Estilos.DORADO_OSCURO_UNISON : new Color(34, 139, 34));
        int finalId = idAlmacen;
        guardarBtn.addActionListener(e -> guardarAlmacen(finalId, nombreField.getText(), esModificacion, dialog));

        gbc.gridx = 0; gbc.gridy++; gbc.gridwidth = 2; panel.add(guardarBtn, gbc);
        dialog.add(panel); dialog.setVisible(true);
    }

    private void guardarAlmacen(int id, String nombre, boolean esModificacion, JDialog dialog) {
        if (nombre.trim().isEmpty()) { JOptionPane.showMessageDialog(dialog, "Nombre obligatorio."); return; }
        try {
            String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            PreparedStatement ps;
            if (esModificacion) {
                ps = Sesion.getInstancia().getConnection().prepareStatement("UPDATE almacenes SET nombre = ?, fecha_hora_ultima_modificacion = ?, ultimo_usuario_en_modificar = ? WHERE id = ?");
                ps.setString(1, nombre.trim()); ps.setString(2, fecha); ps.setString(3, Sesion.getInstancia().getUsuarioActual()); ps.setInt(4, id);
            } else {
                ps = Sesion.getInstancia().getConnection().prepareStatement("INSERT INTO almacenes (nombre, ultimo_usuario_en_modificar) VALUES (?, ?)");
                ps.setString(1, nombre.trim()); ps.setString(2, Sesion.getInstancia().getUsuarioActual());
            }
            ps.executeUpdate(); ps.close();
            JOptionPane.showMessageDialog(dialog, "Éxito.");
            dialog.dispose(); cargarAlmacenes();
        } catch (SQLException e) { JOptionPane.showMessageDialog(dialog, "Error: " + e.getMessage()); }
    }

    private void eliminarAlmacen() {
        int fila = almacenesTable.getSelectedRow();
        if (fila == -1) return;
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar almacén?", "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                PreparedStatement ps = Sesion.getInstancia().getConnection().prepareStatement("DELETE FROM almacenes WHERE id = ?");
                ps.setInt(1, (int) almacenesModel.getValueAt(fila, 0));
                ps.executeUpdate(); ps.close();
                cargarAlmacenes();
                JOptionPane.showMessageDialog(this, "Eliminado.");
            } catch (SQLException e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
        }
    }
}