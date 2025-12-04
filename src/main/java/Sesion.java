import java.sql.Connection;

public class Sesion {
    private static Sesion instancia;

    private Connection connection;    // parametros
    private String usuarioActual;
    private String rolActual;

    private Sesion() {}

    public static Sesion getInstancia() {
        if (instancia == null) {
            instancia = new Sesion();
        }
        return instancia;
    }

    public Connection getConnection() { return connection; }
    public void setConnection(Connection connection) { this.connection = connection; }

    public String getUsuarioActual() { return usuarioActual; }
    public void setUsuarioActual(String usuarioActual) { this.usuarioActual = usuarioActual; }

    public String getRolActual() { return rolActual; }
    public void setRolActual(String rolActual) { this.rolActual = rolActual; }

    public void cerrarSesion() {
        this.usuarioActual = null;
        this.rolActual = null;
    }
}