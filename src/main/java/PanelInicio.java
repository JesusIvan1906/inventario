import javax.swing.*;
import java.awt.*;

public class PanelInicio extends JPanel {

    public PanelInicio() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titulo = new JLabel("Sistema de Gestión de Inventario", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titulo.setForeground(Estilos.AZUL_UNISON);
        add(titulo, BorderLayout.NORTH);

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel logoPanel = new JLabel();
        try{
            java.net.URL imgURL = this.getClass().getResource("/logo.png");
            if (imgURL != null) {
                ImageIcon icon = new ImageIcon(imgURL);
                Image imagenEscalade = icon.getImage().getScaledInstance(250, 250, Image.SCALE_SMOOTH);
                logoPanel.setIcon(new ImageIcon(imagenEscalade));
            } else{
                logoPanel.setText("Logo no encontrado");
            }
        } catch (Exception e) {
            logoPanel.setText("Error de Logo");
        }
        gbc.gridx = 0; gbc.gridy = 0;
        centro.add(logoPanel, gbc);

        JLabel alumno = new JLabel("Desarrollado por: Jesus Ivan Valencia", SwingConstants.CENTER);
        alumno.setFont(new Font("Segoe UI", Font.ITALIC, 16));
        alumno.setForeground(Estilos.AZUL_OSCURO_UNISON);
        gbc.gridy = 1;
        centro.add(alumno, gbc);

        add(centro, BorderLayout.CENTER);
    }
}