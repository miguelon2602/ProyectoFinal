package almacen;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Gestión de productos con estilo visual unificado, ventana emergente
 * para crear o editar/eliminar y refresco automático del listado.
 */
public class GestionProductosFrame extends JFrame {
	private final JFrame ventanaAnterior;
	private DefaultTableModel modelo;
	private JTable tabla;

	/**
	 * Construye la ventana de gestión de productos y carga los registros actuales.
	 */
	public GestionProductosFrame(JFrame ventanaAnterior) {
		this.ventanaAnterior = ventanaAnterior;

		setTitle("Gestión de Productos - Sistema de Almacén");
		setSize(820, 480);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLocationRelativeTo(null);
		getContentPane().setBackground(EstilosUI.FONDO_APP);
		setLayout(new BorderLayout(10, 10));

		JPanel marco = new JPanel(new BorderLayout(10, 10));
		marco.setBackground(EstilosUI.FONDO_APP);
		marco.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

		JPanel tarjetaTabla = EstilosUI.crearTarjeta(10);
		tarjetaTabla.setLayout(new BorderLayout());

		modelo = new DefaultTableModel(
				new String[] {"ID", "Nombre", "Marca", "Categoría", "Precio", "Cantidad disponible"}, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		tabla = new JTable(modelo);
		EstilosUI.estilizarTabla(tabla);
		
		// Ajusta el ancho de columnas clave para que los encabezados y números se lean sin cortes
				if (tabla.getColumnModel().getColumnCount() >= 6) {
					tabla.getColumnModel().getColumn(0).setPreferredWidth(55);
					tabla.getColumnModel().getColumn(0).setMaxWidth(80);
					tabla.getColumnModel().getColumn(4).setPreferredWidth(95);
					tabla.getColumnModel().getColumn(5).setPreferredWidth(135);
				}
       
		// Abre la ventana emergente al hacer clic sobre un producto de la tabla
		tabla.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseClicked(java.awt.event.MouseEvent e) {
				if (e.getClickCount() >= 1) {
					abrirProductoSeleccionado();
				}
			}
		});

		tarjetaTabla.add(new JScrollPane(tabla), BorderLayout.CENTER);
		marco.add(tarjetaTabla, BorderLayout.CENTER);

		JButton btnNuevo = new JButton("Nuevo");
		JButton btnVolver = new JButton("Volver");
		EstilosUI.estilizarBoton(btnNuevo, EstilosUI.PRIMARIO, Color.WHITE);
		EstilosUI.estilizarBoton(btnVolver, EstilosUI.NEUTRO, EstilosUI.TEXTO_OSCURO);

		JPanel tarjetaInferior = EstilosUI.crearTarjeta(10);
		tarjetaInferior.setLayout(new FlowLayout(FlowLayout.CENTER, 14, 4));
		tarjetaInferior.add(btnNuevo);
		tarjetaInferior.add(btnVolver);
		marco.add(tarjetaInferior, BorderLayout.SOUTH);

		add(marco, BorderLayout.CENTER);

		btnNuevo.addActionListener(e -> abrirFormularioNuevo());
		btnVolver.addActionListener(e -> volver());

		cargarProductos();
	}

	/**
	 * Consulta todos los productos en MySQL y refresca la tabla.
	 */
	private void cargarProductos() {
		modelo.setRowCount(0);
		String sql = "SELECT id, nombre, marca, categoria, precio, cantidad FROM productos ORDER BY id DESC";
		try (Connection con = DriverManager.getConnection(CrearTabla.URL, CrearTabla.USER, CrearTabla.PASS);
				Statement st = con.createStatement();
				ResultSet rs = st.executeQuery(sql)) {

			while (rs.next()) {
				modelo.addRow(
						new Object[] {
							rs.getInt("id"),
							rs.getString("nombre"),
							rs.getString("marca"),
							rs.getString("categoria"),
							rs.getDouble("precio"),
							rs.getInt("cantidad")
						});
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Error al cargar productos: " + ex.getMessage());
		}
	}

	/**
	 * Abre la ventana emergente vacía para registrar un producto nuevo y actualiza la tabla al cerrar.
	 */
	private void abrirFormularioNuevo() {
		ProductoDialog dialogo = new ProductoDialog(this, null);
		dialogo.setVisible(true);
		cargarProductos();
	}

	/**
	 * Toma la fila seleccionada de la tabla, abre la ventana con sus datos y refresca al cerrar.
	 */
	private void abrirProductoSeleccionado() {
		int fila = tabla.getSelectedRow();
		if (fila == -1) {
			return;
		}

		ProductoDato producto = new ProductoDato(
				(int) modelo.getValueAt(fila, 0),
				String.valueOf(modelo.getValueAt(fila, 1)),
				String.valueOf(modelo.getValueAt(fila, 2)),
				String.valueOf(modelo.getValueAt(fila, 3)),
				Double.parseDouble(String.valueOf(modelo.getValueAt(fila, 4))),
				Integer.parseInt(String.valueOf(modelo.getValueAt(fila, 5))));

		ProductoDialog dialogo = new ProductoDialog(this, producto);
		dialogo.setVisible(true);
		cargarProductos();
	}

	/**
	 * Cierra esta ventana y regresa a la pantalla anterior.
	 */
	private void volver() {
		dispose();
		if (ventanaAnterior != null) {
			ventanaAnterior.setVisible(true);
		}
	}

	/**
	 * Contenedor interno con los campos de un producto para pasarlos al diálogo.
	 */
	private static class ProductoDato {
		final int id;
		final String nombre;
		final String marca;
		final String categoria;
		final double precio;
		final int cantidad;

		ProductoDato(int id, String nombre, String marca, String categoria, double precio, int cantidad) {
			this.id = id;
			this.nombre = nombre;
			this.marca = marca;
			this.categoria = categoria;
			this.precio = precio;
			this.cantidad = cantidad;
		}
	}

	/**
	 * Ventana emergente para crear un producto nuevo o guardar/eliminar uno existente.
	 */
	private static class ProductoDialog extends JDialog {
		private final ProductoDato existente;

		private JTextField txtNombre = new JTextField(18);
		private JTextField txtMarca = new JTextField(18);
		private JTextField txtCategoria = new JTextField(18);
		private JTextField txtPrecio = new JTextField(18);
		private JTextField txtCantidad = new JTextField(18);

		/**
		 * Configura el formulario emergente en modo creación o edición según si existe el producto.
		 */
		ProductoDialog(JFrame owner, ProductoDato existente) {
			super(owner, existente == null ? "Nuevo Producto" : "Detalle del Producto", true);
			this.existente = existente;

			setSize(450, 340);
			setLocationRelativeTo(owner);
			getContentPane().setBackground(EstilosUI.FONDO_APP);
			setLayout(new BorderLayout(10, 10));

			JPanel tarjeta = EstilosUI.crearTarjeta(14);
			tarjeta.setLayout(new BorderLayout(10, 10));

			EstilosUI.estilizarCampo(txtNombre);
			EstilosUI.estilizarCampo(txtMarca);
			EstilosUI.estilizarCampo(txtCategoria);
			EstilosUI.estilizarCampo(txtPrecio);
			EstilosUI.estilizarCampo(txtCantidad);

			JPanel panelForm = new JPanel(new GridLayout(5, 2, 8, 8));
			panelForm.setOpaque(false);
			panelForm.add(EstilosUI.crearEtiqueta("Nombre:"));
			panelForm.add(txtNombre);
			panelForm.add(EstilosUI.crearEtiqueta("Marca:"));
			panelForm.add(txtMarca);
			panelForm.add(EstilosUI.crearEtiqueta("Categoría:"));
			panelForm.add(txtCategoria);
			panelForm.add(EstilosUI.crearEtiqueta("Precio:"));
			panelForm.add(txtPrecio);
			panelForm.add(EstilosUI.crearEtiqueta("Cantidad disponible:"));
			panelForm.add(txtCantidad);

			tarjeta.add(panelForm, BorderLayout.CENTER);

			JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
			panelBotones.setOpaque(false);
			JButton btnGuardar = new JButton("Guardar");
			EstilosUI.estilizarBoton(btnGuardar, EstilosUI.PRIMARIO, Color.WHITE);
			btnGuardar.addActionListener(e -> guardar());
			panelBotones.add(btnGuardar);

			// Solo muestra Eliminar cuando se abre un producto ya registrado
			if (existente != null) {
				txtNombre.setText(existente.nombre);
				txtMarca.setText(existente.marca);
				txtCategoria.setText(existente.categoria);
				txtPrecio.setText(String.valueOf(existente.precio));
				txtCantidad.setText(String.valueOf(existente.cantidad));

				JButton btnEliminar = new JButton("Eliminar");
				EstilosUI.estilizarBoton(btnEliminar, EstilosUI.PELIGRO, Color.WHITE);
				btnEliminar.addActionListener(e -> eliminar());
				panelBotones.add(btnEliminar);
			}

			tarjeta.add(panelBotones, BorderLayout.SOUTH);

			JPanel marco = new JPanel(new BorderLayout());
			marco.setBackground(EstilosUI.FONDO_APP);
			marco.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
			marco.add(tarjeta, BorderLayout.CENTER);
			add(marco, BorderLayout.CENTER);
		}

		/**
		 * Valida los campos y guarda un producto nuevo (INSERT) o actualiza uno existente (UPDATE).
		 */
		private void guardar() {
			String nombre = txtNombre.getText().trim();
			String marca = txtMarca.getText().trim();
			String categoria = txtCategoria.getText().trim();
			String precioTexto = txtPrecio.getText().trim();
			String cantidadTexto = txtCantidad.getText().trim();

			if (nombre.isEmpty() || marca.isEmpty() || categoria.isEmpty()
					|| precioTexto.isEmpty() || cantidadTexto.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Completa todos los campos del producto.");
				return;
			}

			try {
				double precio = Double.parseDouble(precioTexto);
				int cantidad = Integer.parseInt(cantidadTexto);

				if (precio < 0 || cantidad < 0) {
					JOptionPane.showMessageDialog(this, "Precio y cantidad no pueden ser negativos.");
					return;
				}

				if (existente == null) {
					String sql = "INSERT INTO productos (nombre, marca, categoria, precio, cantidad) "
							+ "VALUES (?, ?, ?, ?, ?)";
					try (Connection con = DriverManager.getConnection(
							CrearTabla.URL, CrearTabla.USER, CrearTabla.PASS);
							PreparedStatement ps = con.prepareStatement(sql)) {
						ps.setString(1, nombre);
						ps.setString(2, marca);
						ps.setString(3, categoria);
						ps.setDouble(4, precio);
						ps.setInt(5, cantidad);
						ps.executeUpdate();
					}
				} else {
					String sql = "UPDATE productos SET nombre = ?, marca = ?, categoria = ?, precio = ?, cantidad = ? "
							+ "WHERE id = ?";
					try (Connection con = DriverManager.getConnection(
							CrearTabla.URL, CrearTabla.USER, CrearTabla.PASS);
							PreparedStatement ps = con.prepareStatement(sql)) {
						ps.setString(1, nombre);
						ps.setString(2, marca);
						ps.setString(3, categoria);
						ps.setDouble(4, precio);
						ps.setInt(5, cantidad);
						ps.setInt(6, existente.id);
						ps.executeUpdate();
					}
				}

				dispose();
			} catch (NumberFormatException ex) {
				JOptionPane.showMessageDialog(this, "Precio debe ser numérico y cantidad un número entero.");
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(this, "Error al guardar producto: " + ex.getMessage());
			}
		}

		/**
		 * Elimina el producto seleccionado de MySQL y cierra la ventana emergente.
		 */
		private void eliminar() {
			if (existente == null) {
				return;
			}

			String sql = "DELETE FROM productos WHERE id = ?";
			try (Connection con = DriverManager.getConnection(
					CrearTabla.URL, CrearTabla.USER, CrearTabla.PASS);
					PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setInt(1, existente.id);
				ps.executeUpdate();
				dispose();
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(this, "Error al eliminar producto: " + ex.getMessage());
			}
		}
	}
}