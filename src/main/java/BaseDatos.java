import javax.swing.JOptionPane;
import java.sql.*;

public class BaseDatos {

    public static void conectarBD() {
        try {
            String url = "jdbc:sqlite:C:/Users/jesus/OneDrive/Documentos/NetBeansProjects/BaseDatos/src/main/resources/InventarioBD_2.db";
            Connection conn = DriverManager.getConnection(url);
            Sesion.getInstancia().setConnection(conn); // Guardar en sesión
            System.out.println("Conexión a BD exitosa");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Error al conectar con la base de datos: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    public static void inicializarBaseDatos() {
        Connection connection = Sesion.getInstancia().getConnection();
        try {
            Statement stmt = connection.createStatement();

            // Crear tabla usuarios
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS usuarios (
                    nombre TEXT PRIMARY KEY,
                    contraseña TEXT NOT NULL,
                    fecha_hora_ultimo_inicio TEXT,
                    rol TEXT NOT NULL CHECK(rol IN ('ADMIN', 'PRODUCTOS', 'ALMACENES'))
                )
            """);

            // Crear tabla almacenes
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS almacenes (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nombre TEXT NOT NULL UNIQUE
                )
            """);

            // Crear tabla productos
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS productos (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nombre TEXT NOT NULL,
                    precio REAL NOT NULL,
                    cantidad INTEGER NOT NULL,
                    departamento TEXT,
                    almacen INTEGER,
                    FOREIGN KEY (almacen) REFERENCES almacenes(id) ON DELETE SET NULL
                )
            """);

            // Usuarios por defecto
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM usuarios");
            if (rs.next() && rs.getInt(1) == 0) {
                PreparedStatement ps = connection.prepareStatement(
                        "INSERT INTO usuarios (nombre, contraseña, rol) VALUES (?, ?, ?)"
                );
                ps.setString(1, "ADMIN"); ps.setString(2, Estilos.encriptarMD5("admin23")); ps.setString(3, "ADMIN"); ps.executeUpdate();
                ps.setString(1, "PRODUCTOS"); ps.setString(2, Estilos.encriptarMD5("productos19")); ps.setString(3, "PRODUCTOS"); ps.executeUpdate();
                ps.setString(1, "ALMACENES"); ps.setString(2, Estilos.encriptarMD5("almacenes11")); ps.setString(3, "ALMACENES"); ps.executeUpdate();
                ps.close();
                System.out.println("Usuarios creados exitosamente");
            }

            // Auditoría Productos
            try { stmt.execute("ALTER TABLE productos ADD COLUMN fecha_hora_ultima_modificacion TEXT"); } catch (SQLException e) { }
            try { stmt.execute("ALTER TABLE productos ADD COLUMN ultimo_usuario_en_modificar TEXT"); } catch (SQLException e) { }

            // Auditoría Almacenes
            try { stmt.execute("ALTER TABLE almacenes ADD COLUMN fecha_hora_ultima_modificacion TEXT"); } catch (SQLException e) { }
            try { stmt.execute("ALTER TABLE almacenes ADD COLUMN ultimo_usuario_en_modificar TEXT"); } catch (SQLException e) { }

            stmt.close();

        } catch (SQLException e) {
            System.err.println("Error al inicializar BD: " + e.getMessage());
        }
    }
}