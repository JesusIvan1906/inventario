import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class PanelProductos extends JPanel {
    private JTable productosTable;
    private DefaultTableModel productosModel;
    private JTextField filtroNombre, filtroDepartamento, filtroPrecioMin, filtroPrecioMax, filtroCantidadMin, filtroCantidadMax;
    private JComboBox<String> filtroAlmacen;
    private Map<String, Integer> almacenesMap = new HashMap<>();

    public PanelProductos() {
        setLayout(new BorderLayout(5, 5));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titulo = new JLabel("Gestión de Productos", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titulo.setForeground(Estilos.AZUL_UNISON);
        add(titulo, BorderLayout.NORTH);

        add(crearPanelFiltrosProductos(), BorderLayout.NORTH);

        inicializarTabla();
        add(new JScrollPane(productosTable), BorderLayout.CENTER);

        String rol = Sesion.getInstancia().getRolActual();
        if (rol != null && (rol.equals("ADMIN") || rol.equals("PRODUCTOS"))) {
            add(crearPanelBotonesProductos(), BorderLayout.SOUTH);
        }
    }

    private void inicializarTabla() {
        String[] columnas = {"ID", "Nombre", "Precio", "Cantidad", "Departamento", "Almacén", "Fecha Creación", "Última Modificación", "Usuario Modificación"};
        productosModel = new DefaultTableModel(columnas, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        productosTable = new JTable(productosModel);
        productosTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        productosTable.setRowHeight(25);
        productosTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productosTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        productosTable.getTableHeader().setBackground(Estilos.AZUL_UNISON);
        productosTable.getTableHeader().setForeground(Color.WHITE);
        productosTable.getColumnModel().getColumn(0).setMinWidth(0);
        productosTable.getColumnModel().getColumn(0).setMaxWidth(0);
        productosTable.getColumnModel().getColumn(0).setWidth(0);
    }

    private JPanel crearPanelFiltrosProductos() {
        JPanel panel = new JPanel(new GridLayout(4, 4, 5, 5));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Estilos.AZUL_UNISON, 2), "Filtros", 0, 0, new Font("Segoe UI", Font.BOLD, 14), Estilos.AZUL_UNISON));

        filtroNombre = new JTextField(); Estilos.estilizarCampo(filtroNombre);
        filtroDepartamento = new JTextField(); Estilos.estilizarCampo(filtroDepartamento);
        filtroPrecioMin = new JTextField(); Estilos.estilizarCampo(filtroPrecioMin);
        filtroPrecioMax = new JTextField(); Estilos.estilizarCampo(filtroPrecioMax);
        filtroCantidadMin = new JTextField(); Estilos.estilizarCampo(filtroCantidadMin);
        filtroCantidadMax = new JTextField(); Estilos.estilizarCampo(filtroCantidadMax);
        filtroAlmacen = new JComboBox<>();
        cargarAlmacenesEnCombo(filtroAlmacen);

        panel.add(new JLabel("Nombre:")); panel.add(filtroNombre);
        panel.add(new JLabel("Depto:")); panel.add(filtroDepartamento);
        panel.add(new JLabel("P. Min:")); panel.add(filtroPrecioMin);
        panel.add(new JLabel("P. Max:")); panel.add(filtroPrecioMax);
        panel.add(new JLabel("C. Min:")); panel.add(filtroCantidadMin);
        panel.add(new JLabel("C. Max:")); panel.add(filtroCantidadMax);
        panel.add(new JLabel("Almacén:")); panel.add(filtroAlmacen);

        JButton buscarBtn = new JButton("Buscar"); Estilos.estilizarBoton(buscarBtn, Estilos.DORADO_UNISON);
        buscarBtn.addActionListener(e -> aplicarFiltrosProductos());
        JButton limpiarBtn = new JButton("Limpiar"); Estilos.estilizarBoton(limpiarBtn, Estilos.AZUL_OSCURO_UNISON);
        limpiarBtn.addActionListener(e -> { limpiarFiltros(); cargarProductos(); });

        panel.add(buscarBtn); panel.add(limpiarBtn);
        return panel;
    }

    private JPanel crearPanelBotonesProductos() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panel.setBackground(Color.WHITE);
        JButton agregar = new JButton("Agregar"); JButton modificar = new JButton("Modificar"); JButton eliminar = new JButton("Eliminar");
        Estilos.estilizarBoton(agregar, new Color(34, 139, 34));
        Estilos.estilizarBoton(modificar, Estilos.DORADO_OSCURO_UNISON);
        Estilos.estilizarBoton(eliminar, new Color(220, 53, 69));

        agregar.addActionListener(e -> mostrarFormularioProducto(false));
        modificar.addActionListener(e -> { if (productosTable.getSelectedRow() != -1) mostrarFormularioProducto(true); });
        eliminar.addActionListener(e -> eliminarProducto());

        panel.add(agregar); panel.add(modificar); panel.add(eliminar);
        return panel;
    }

    public void cargarProductos() {
        productosModel.setRowCount(0);
        cargarAlmacenesEnCombo(filtroAlmacen); // Refrescar filtro también
        try {
            String query = "SELECT p.id, p.nombre, p.precio, p.cantidad, p.departamento, COALESCE(a.nombre, 'Sin Almacén') as almacen_nombre, p.fecha_hora_ultima_modificacion, p.ultimo_usuario_en_modificar FROM productos p LEFT JOIN almacenes a ON p.almacen = a.id";
            Statement stmt = Sesion.getInstancia().getConnection().createStatement();
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                productosModel.addRow(new Object[]{ rs.getInt("id"), rs.getString("nombre"), String.format("$%.2f", rs.getDouble("precio")), rs.getInt("cantidad"), rs.getString("departamento"), rs.getString("almacen_nombre"), rs.getString("fecha_hora_ultima_modificacion"), rs.getString("ultimo_usuario_en_modificar") });
            }
            rs.close(); stmt.close();
        } catch (SQLException e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
    }

    private void aplicarFiltrosProductos() {
        productosModel.setRowCount(0);
        StringBuilder query = new StringBuilder("SELECT p.id, p.nombre, p.precio, p.cantidad, p.departamento, COALESCE(a.nombre, 'Sin Almacén') as almacen_nombre, p.fecha_hora_ultima_modificacion, p.ultimo_usuario_en_modificar FROM productos p LEFT JOIN almacenes a ON p.almacen = a.id WHERE 1=1");

        if (!filtroNombre.getText().trim().isEmpty()) query.append(" AND p.nombre LIKE '%").append(filtroNombre.getText().trim()).append("%'");
        if (!filtroDepartamento.getText().trim().isEmpty()) query.append(" AND p.departamento LIKE '%").append(filtroDepartamento.getText().trim()).append("%'");

        String almacenSel = (String) filtroAlmacen.getSelectedItem();
        if (almacenSel != null && !almacenSel.equals("Todos")) {
            if (almacenSel.equals("Sin Almacén")) query.append(" AND p.almacen IS NULL");
            else {
                Integer id = almacenesMap.get(almacenSel);
                if (id != null) query.append(" AND p.almacen = ").append(id);
            }
        }
        try {
            if (!filtroPrecioMin.getText().trim().isEmpty()) query.append(" AND p.precio >= ").append(Double.parseDouble(filtroPrecioMin.getText().trim()));
            if (!filtroPrecioMax.getText().trim().isEmpty()) query.append(" AND p.precio <= ").append(Double.parseDouble(filtroPrecioMax.getText().trim()));
            if (!filtroCantidadMin.getText().trim().isEmpty()) query.append(" AND p.cantidad >= ").append(Integer.parseInt(filtroCantidadMin.getText().trim()));
            if (!filtroCantidadMax.getText().trim().isEmpty()) query.append(" AND p.cantidad <= ").append(Integer.parseInt(filtroCantidadMax.getText().trim()));

            Statement stmt = Sesion.getInstancia().getConnection().createStatement();
            ResultSet rs = stmt.executeQuery(query.toString());
            while (rs.next()) {
                productosModel.addRow(new Object[]{ rs.getInt("id"), rs.getString("nombre"), String.format("$%.2f", rs.getDouble("precio")), rs.getInt("cantidad"), rs.getString("departamento"), rs.getString("almacen_nombre"), rs.getString("fecha_hora_ultima_modificacion"), rs.getString("ultimo_usuario_en_modificar") });
            }
            rs.close(); stmt.close();
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error filtros: " + e.getMessage()); }
    }

    private void limpiarFiltros() {
        filtroNombre.setText(""); filtroDepartamento.setText(""); filtroPrecioMin.setText(""); filtroPrecioMax.setText(""); filtroCantidadMin.setText(""); filtroCantidadMax.setText(""); filtroAlmacen.setSelectedIndex(0);
    }

    private void cargarAlmacenesEnCombo(JComboBox<String> combo) {
        if(combo == null) return;
        combo.removeAllItems(); almacenesMap.clear();
        combo.addItem("Todos"); combo.addItem("Sin Almacén");
        try {
            Statement stmt = Sesion.getInstancia().getConnection().createStatement();
            ResultSet rs = stmt.executeQuery("SELECT id, nombre FROM almacenes ORDER BY nombre");
            while (rs.next()) {
                String nom = rs.getString("nombre");
                combo.addItem(nom);
                almacenesMap.put(nom, rs.getInt("id"));
            }
            rs.close(); stmt.close();
        } catch (SQLException e) { }
    }

    private void mostrarFormularioProducto(boolean esModif) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), esModif ? "Modificar" : "Agregar", true);
        dialog.setSize(500, 450); dialog.setLocationRelativeTo(this);
        JPanel p = new JPanel(new GridBagLayout()); p.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints(); g.insets = new Insets(8,8,8,8); g.fill = GridBagConstraints.HORIZONTAL; g.gridx=0; g.gridy=0;

        JTextField nom = new JTextField(20); Estilos.estilizarCampo(nom);
        JTextField pre = new JTextField(20); Estilos.estilizarCampo(pre);
        JTextField cant = new JTextField(20); Estilos.estilizarCampo(cant);
        JTextField dep = new JTextField(20); Estilos.estilizarCampo(dep);
        JComboBox<String> alm = new JComboBox<>(); cargarAlmacenesEnCombo(alm);

        int idProd = -1;
        if (esModif) {
            int row = productosTable.getSelectedRow();
            idProd = (int) productosModel.getValueAt(row, 0);
            nom.setText((String) productosModel.getValueAt(row, 1));
            pre.setText(((String) productosModel.getValueAt(row, 2)).replace("$", ""));
            cant.setText(productosModel.getValueAt(row, 3).toString());
            dep.setText((String) productosModel.getValueAt(row, 4));
            alm.setSelectedItem(productosModel.getValueAt(row, 5));
        }

        p.add(new JLabel("Nombre:"), g); g.gridx=1; p.add(nom, g);
        g.gridx=0; g.gridy++; p.add(new JLabel("Precio:"), g); g.gridx=1; p.add(pre, g);
        g.gridx=0; g.gridy++; p.add(new JLabel("Cantidad:"), g); g.gridx=1; p.add(cant, g);
        g.gridx=0; g.gridy++; p.add(new JLabel("Depto:"), g); g.gridx=1; p.add(dep, g);
        g.gridx=0; g.gridy++; p.add(new JLabel("Almacén:"), g); g.gridx=1; p.add(alm, g);

        JButton save = new JButton(esModif ? "Guardar" : "Agregar");
        Estilos.estilizarBoton(save, esModif ? Estilos.DORADO_OSCURO_UNISON : new Color(34, 139, 34));
        int fId = idProd;
        save.addActionListener(e -> guardarProducto(fId, nom.getText(), pre.getText(), cant.getText(), dep.getText(), (String) alm.getSelectedItem(), esModif, dialog));

        g.gridx=0; g.gridy++; g.gridwidth=2; p.add(save, g);
        dialog.add(p); dialog.setVisible(true);
    }

    private void guardarProducto(int id, String n, String p, String c, String d, String aNom, boolean esMod, JDialog dial) {
        if(n.isEmpty()||p.isEmpty()||c.isEmpty()) { JOptionPane.showMessageDialog(dial, "Datos incompletos"); return; }
        try {
            double precio = Double.parseDouble(p); int cant = Integer.parseInt(c);
            Integer aId = almacenesMap.get(aNom);
            String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String sql = esMod ? "UPDATE productos SET nombre=?, precio=?, cantidad=?, departamento=?, almacen=?, fecha_hora_ultima_modificacion=?, ultimo_usuario_en_modificar=? WHERE id=?"
                    : "INSERT INTO productos (nombre, precio, cantidad, departamento, almacen, ultimo_usuario_en_modificar) VALUES (?,?,?,?,?,?)";
            PreparedStatement ps = Sesion.getInstancia().getConnection().prepareStatement(sql);
            ps.setString(1, n); ps.setDouble(2, precio); ps.setInt(3, cant); ps.setString(4, d.isEmpty()?null:d);
            if(aId==null || aNom.equals("Sin Almacén") || aNom.equals("Todos")) ps.setNull(5, Types.INTEGER); else ps.setInt(5, aId);

            if(esMod) { ps.setString(6, now); ps.setString(7, Sesion.getInstancia().getUsuarioActual()); ps.setInt(8, id); }
            else { ps.setString(6, Sesion.getInstancia().getUsuarioActual()); }

            ps.executeUpdate(); ps.close(); dial.dispose(); cargarProductos();
        } catch (Exception ex) { JOptionPane.showMessageDialog(dial, "Error: " + ex.getMessage()); }
    }

    private void eliminarProducto() {
        int r = productosTable.getSelectedRow();
        if (r==-1) return;
        if(JOptionPane.showConfirmDialog(this, "¿Eliminar?", "Conf", JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) {
            try {
                PreparedStatement ps = Sesion.getInstancia().getConnection().prepareStatement("DELETE FROM productos WHERE id=?");
                ps.setInt(1, (int) productosModel.getValueAt(r, 0));
                ps.executeUpdate(); ps.close(); cargarProductos();
            } catch (SQLException e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
        }
    }
}