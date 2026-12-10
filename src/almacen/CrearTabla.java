package almacen;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Inicializa o recrea las tablas 'usuarios' y 'productos'
 * en la base de datos remota de Aiven.
 */
public class CrearTabla {
	public static final String URL =
			"jdbc:mysql://mysql-2773bfae-mysql-p1.g.aivencloud.com:12384/almacenitlafinal?sslmode=require";
	public static final String USER = "avnadmin";
	public static final String PASS = "AVNS_vIImgKr7gPuXTjN-LK5";

	public static void main(String[] args) throws ClassNotFoundException {
		String dropUsuarios = "DROP TABLE IF EXISTS usuarios";
		String createUsuarios = "CREATE TABLE usuarios ("
				+ "id INT AUTO_INCREMENT PRIMARY KEY,"
				+ "usuario VARCHAR(50) NOT NULL UNIQUE,"
				+ "nombre VARCHAR(80) NOT NULL,"
				+ "apellido VARCHAR(80) NOT NULL,"
				+ "telefono VARCHAR(30) NOT NULL,"
				+ "correo VARCHAR(120) NOT NULL,"
				+ "password VARCHAR(255) NOT NULL"
				+ ")";

		String dropProductos = "DROP TABLE IF EXISTS productos";
		String createProductos = "CREATE TABLE productos ("
				+ "id INT AUTO_INCREMENT PRIMARY KEY,"
				+ "nombre VARCHAR(100) NOT NULL,"
				+ "marca VARCHAR(80) NOT NULL,"
				+ "categoria VARCHAR(80) NOT NULL,"
				+ "precio DECIMAL(10, 2) NOT NULL,"
				+ "cantidad INT NOT NULL"
				+ ")";

		// Usuario inicial de prueba para poder iniciar sesion de inmediato
		String insertAdmin = "INSERT INTO usuarios (usuario, nombre, apellido, telefono, correo, password) "
				+ "VALUES ('admin', 'Administrador', 'Sistema', '809-000-0000', 'admin@almacen.local', '1234')";

		Class.forName("com.mysql.cj.jdbc.Driver");
		try (Connection con = DriverManager.getConnection(URL, USER, PASS);
				Statement st = con.createStatement()) {

			st.executeUpdate(dropProductos);
			st.executeUpdate(createProductos);

			st.executeUpdate(dropUsuarios);
			st.executeUpdate(createUsuarios);
			st.executeUpdate(insertAdmin);

			System.out.println("Tablas 'usuarios' y 'productos' creadas correctamente.");
		} catch (SQLException e) {
			System.out.println("Error al crear las tablas.");
			e.printStackTrace();
		}
	}
}