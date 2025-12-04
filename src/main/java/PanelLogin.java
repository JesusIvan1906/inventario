import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PanelLogin extends JPanel {
    private SistemaInventario mainFrame;

    public PanelLogin(SistemaInventario mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new GridBagLayout());
        setBackground(Color.WHITE);
        inicializarUI();
    }

    private void inicializarUI() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titulo = new JLabel("Inicio de Sesión", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titulo.setForeground(Estilos.AZUL_UNISON);

        JLabel userLabel = new JLabel("Usuario:");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField userField = new JTextField(20);
        Estilos.estilizarCampo(userField);

        JLabel passLabel = new JLabel("Contraseña:");
        passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JPasswordField passField = new JPasswordField(20);
        Estilos.estilizarCampo(passField);

        JButton loginBtn = new JButton("Iniciar sesión");
        Estilos.estilizarBoton(loginBtn, Estilos.AZUL_UNISON);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; add(titulo, gbc);

        gbc.gridwidth = 1; gbc.gridy++;
        add(userLabel, gbc);
        gbc.gridx = 1; add(userField, gbc);

        gbc.gridx = 0; gbc.gridy++;
        add(passLabel, gbc);
        gbc.gridx = 1; add(passField, gbc);

        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 2;
        add(loginBtn, gbc);

        loginBtn.addActionListener(e -> procesarLogin(userField.getText().trim(), new String(passField.getPassword())));
        passField.addActionListener(e -> loginBtn.doClick());
    }

    private void procesarLogin(String usuario, String contraseña) {
        if (validarUsuario(usuario, contraseña)) {
            actualizarUltimoInicio(usuario);
            mainFrame.loginExitoso(); // Notificar al Frame principal
        } else {
            JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validarUsuario(String nombre, String contraseña) {
        try {
            String hash = Estilos.encriptarMD5(contraseña);
            Connection conn = Sesion.getInstancia().getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT rol FROM usuarios WHERE nombre = ? AND contraseña = ?");
            ps.setString(1, nombre);
            ps.setString(2, hash);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Sesion.getInstancia().setUsuarioActual(nombre);
                Sesion.getInstancia().setRolActual(rs.getString("rol"));
                rs.close(); ps.close();
                return true;
            }
            rs.close(); ps.close();
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void actualizarUltimoInicio(String nombre) {
        try {
            String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            PreparedStatement ps = Sesion.getInstancia().getConnection().prepareStatement(
                    "UPDATE usuarios SET fecha_hora_ultimo_inicio = ? WHERE nombre = ?");
            ps.setString(1, fecha);
            ps.setString(2, nombre);
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}