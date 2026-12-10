package almacen;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class MySqlExample {
	public static void main(String[] args) throws ClassNotFoundException {
		String host = "mysql-2773bfae-mysql-p1.g.aivencloud.com";
		String port = "12384";
		String databaseName = "almacenitlafinal";
		String userName = "avnadmin";
		String password = "AVNS_vIImgKr7gPuXTjN-LK5";

		Class.forName("com.mysql.cj.jdbc.Driver");
		try (final Connection connection =
						DriverManager.getConnection(
								"jdbc:mysql://"
										+ host
										+ ":"
										+ port
										+ "/"
										+ databaseName
										+ "?sslmode=require",
								userName,
								password);
				final Statement statement = connection.createStatement();
				final ResultSet resultSet = statement.executeQuery("SELECT version() AS version")) {

			while (resultSet.next()) {
				System.out.println("Version: " + resultSet.getString("version"));
			}
		} catch (SQLException e) {
			System.out.println("Connection failure.");
			e.printStackTrace();
		}
	}
}