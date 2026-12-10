package almacen;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Interfaz gráfica en Java Swing para gestionar productos del almacén
 * (alta, consulta/actualización y eliminación) contra MySQL.
 */
public class AlmacenApp extends JFrame {
	// Parámetros de conexión a la base de datos (SSL requerido por el servidor)
	private static final String URL =
			"jdbc:mysql://mysql-2773bfae-mysql-p1.g.aivencloud.com:12384/almacenitlafinal?sslmode=require";
	private static final String USER = "avnadmin";
	private static final String PASS = "AVNS_vIImgKr7gPuXTjN-LK5";

	// Controles de entrada y visualización de datos
	private JTextField txtNombre = new JTextField(15);
	private JTextField txtCantidad = new JTextField(8);
	private JTextField txtPrecio = new JTextField(10);
	private DefaultTableModel modeloTabla;
	private JTable tabla;

	/**
	 * Construye la ventana principal, organiza paneles, configura la tabla no editable,
	 * asocia los eventos de los botones y carga los registros iniciales.
	 */
	public AlmacenApp() {
		setTitle("Sistema de Almacen");
		setSize(650, 420);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		setLayout(new BorderLayout(10, 10));

		// Panel superior con etiquetas y campos para capturar un producto
		JPanel panelFormulario = new JPanel(new GridLayout(2, 3, 8, 5));
		panelFormulario.add(new JLabel("Nombre del producto:"));
		panelFormulario.add(new JLabel("Cantidad:"));
		panelFormulario.add(new JLabel("Precio:"));
		panelFormulario.add(txtNombre);
		panelFormulario.add(txtCantidad);
		panelFormulario.add(txtPrecio);

		// Botones de acción del CRUD
		JButton btnGuardar = new JButton("Guardar");
		JButton btnRefrescar = new JButton("Actualizar lista");
		JButton btnEliminar = new JButton("Eliminar seleccionado");

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
		panelBotones.add(btnGuardar);
		panelBotones.add(btnRefrescar);
		panelBotones.add(btnEliminar);

		// Agrupa formulario y botones en la zona norte de la ventana
		JPanel panelNorte = new JPanel(new BorderLayout());
		panelNorte.add(panelFormulario, BorderLayout.CENTER);
		panelNorte.add(panelBotones, BorderLayout.SOUTH);
		add(panelNorte, BorderLayout.NORTH);

		// Modelo de tabla de solo lectura para mostrar los productos registrados
		modeloTabla = new DefaultTableModel(new String[] {"ID", "Nombre", "Cantidad", "Precio"}, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		tabla = new JTable(modeloTabla);
		add(new JScrollPane(tabla), BorderLayout.CENTER);

		// Listeners de botones
		btnGuardar.addActionListener(e -> guardarProducto());
		btnRefrescar.addActionListener(e -> cargarProductos());
		btnEliminar.addActionListener(e -> eliminarSeleccionado());

		// Carga inicial de datos al abrir la ventana
		cargarProductos();
	}

	/**
	 * Abre y retorna una conexión JDBC activa hacia MySQL.
	 */
	private Connection conectar() throws SQLException, ClassNotFoundException {
		Class.forName("com.mysql.cj.jdbc.Driver");
		return DriverManager.getConnection(URL, USER, PASS);
	}

	/**
	 * Valida los campos del formulario, inserta el nuevo producto usando PreparedStatement,
	 * limpia las cajas de texto y refresca la tabla.
	 */
	private void guardarProducto() {
		String nombre = txtNombre.getText().trim();
		String cantTexto = txtCantidad.getText().trim();
		String precioTexto = txtPrecio.getText().trim();

		if (nombre.isEmpty() || cantTexto.isEmpty() || precioTexto.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Completa todos los campos.");
			return;
		}

		try {
			int cantidad = Integer.parseInt(cantTexto);
			double precio = Double.parseDouble(precioTexto);

			// Evita registrar cantidades o precios negativos
			if (cantidad < 0 || precio < 0) {
				JOptionPane.showMessageDialog(this, "Cantidad y precio no pueden ser negativos.");
				return;
			}

			// PreparedStatement evita inyección SQL y separa datos de la consulta
			String sql = "INSERT INTO productos (nombre, cantidad, precio) VALUES (?, ?, ?)";
			try (Connection con = conectar();
					PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, nombre);
				ps.setInt(2, cantidad);
				ps.setDouble(3, precio);
				ps.executeUpdate();
			}

			txtNombre.setText("");
			txtCantidad.setText("");
			txtPrecio.setText("");
			cargarProductos();
			JOptionPane.showMessageDialog(this, "Producto guardado.");
		} catch (NumberFormatException ex) {
			// Se activa si cantidad no es entero o precio no es numérico válido
			JOptionPane.showMessageDialog(this, "Cantidad debe ser entero y precio un numero.");
		} catch (Exception ex) {
			// Se activa ante fallos de conexión o ejecución SQL
			JOptionPane.showMessageDialog(this, "Error al guardar: " + ex.getMessage());
		}
	}

	/**
	 * Consulta todos los productos ordenados por ID descendente y actualiza las filas de la JTable.
	 */
	private void cargarProductos() {
		modeloTabla.setRowCount(0);
		String sql = "SELECT id, nombre, cantidad, precio FROM productos ORDER BY id DESC";
		try (Connection con = conectar();
				Statement st = con.createStatement();
				ResultSet rs = st.executeQuery(sql)) {

			while (rs.next()) {
				modeloTabla.addRow(
						new Object[] {
							rs.getInt("id"),
							rs.getString("nombre"),
							rs.getInt("cantidad"),
							rs.getDouble("precio")
						});
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Error al cargar: " + ex.getMessage());
		}
	}

	/**
	 * Elimina de la base de datos el producto correspondiente a la fila seleccionada en la tabla.
	 */
	private void eliminarSeleccionado() {
		int fila = tabla.getSelectedRow();
		if (fila == -1) {
			JOptionPane.showMessageDialog(this, "Selecciona una fila de la tabla.");
			return;
		}

		int id = (int) modeloTabla.getValueAt(fila, 0);
		String sql = "DELETE FROM productos WHERE id = ?";
		try (Connection con = conectar();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, id);
			ps.executeUpdate();
			cargarProductos();
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Error al eliminar: " + ex.getMessage());
		}
	}

	/**
	 * Inicia la interfaz grafica en el hilo de eventos de Swing (EDT).
	 */
	public static void main(String[] args) {
		javax.swing.SwingUtilities.invokeLater(() -> new AlmacenApp().setVisible(true));
	}
}