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
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Gestión de usuarios con tabla estilizada, edición y eliminación con refresco automático.
 */
public class UsuariosFrame extends JFrame {
	private final JFrame ventanaAnterior;

	private DefaultTableModel modelo;
	private JTable tabla;

	private JTextField txtUsuario = new JTextField(14);
	private JTextField txtNombre = new JTextField(14);
	private JTextField txtApellido = new JTextField(14);
	private JTextField txtTelefono = new JTextField(14);
	private JTextField txtCorreo = new JTextField(16);

	private int idSeleccionado = -1;

	/**
	 * Construye la ventana de gestión de usuarios y carga el listado inicial.
	 */
	public UsuariosFrame(JFrame ventanaAnterior) {
		this.ventanaAnterior = ventanaAnterior;

		setTitle("Gestión de Usuarios - Sistema de Almacén");
		setSize(820, 500);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLocationRelativeTo(null);
		getContentPane().setBackground(EstilosUI.FONDO_APP);
		setLayout(new BorderLayout(10, 10));

		JPanel marco = new JPanel(new BorderLayout(10, 10));
		marco.setBackground(EstilosUI.FONDO_APP);
		marco.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

		JPanel tarjetaTabla = EstilosUI.crearTarjeta(10);
		tarjetaTabla.setLayout(new BorderLayout());

		// Tabla no editable directamente por celda; se edita desde los campos inferiores
		modelo = new DefaultTableModel(
				new String[] {"ID", "Usuario", "Nombre", "Apellido", "Teléfono", "Correo"}, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		tabla = new JTable(modelo);
		EstilosUI.estilizarTabla(tabla);
		tabla.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				cargarFilaSeleccionada();
			}
		});
		tarjetaTabla.add(new JScrollPane(tabla), BorderLayout.CENTER);
		marco.add(tarjetaTabla, BorderLayout.CENTER);

		JPanel tarjetaInferior = EstilosUI.crearTarjeta(12);
		tarjetaInferior.setLayout(new BorderLayout(10, 10));

		EstilosUI.estilizarCampo(txtUsuario);
		EstilosUI.estilizarCampo(txtNombre);
		EstilosUI.estilizarCampo(txtApellido);
		EstilosUI.estilizarCampo(txtTelefono);
		EstilosUI.estilizarCampo(txtCorreo);

		JPanel panelCampos = new JPanel(new GridLayout(2, 5, 8, 6));
		panelCampos.setOpaque(false);
		panelCampos.add(EstilosUI.crearEtiqueta("Usuario"));
		panelCampos.add(EstilosUI.crearEtiqueta("Nombre"));
		panelCampos.add(EstilosUI.crearEtiqueta("Apellido"));
		panelCampos.add(EstilosUI.crearEtiqueta("Teléfono"));
		panelCampos.add(EstilosUI.crearEtiqueta("Correo"));
		panelCampos.add(txtUsuario);
		panelCampos.add(txtNombre);
		panelCampos.add(txtApellido);
		panelCampos.add(txtTelefono);
		panelCampos.add(txtCorreo);

		JButton btnActualizar = new JButton("Actualizar usuario");
		JButton btnEliminar = new JButton("Eliminar usuario");
		JButton btnLimpiar = new JButton("Limpiar campos");
		JButton btnVolver = new JButton("Volver");

		EstilosUI.estilizarBoton(btnActualizar, EstilosUI.PRIMARIO, Color.WHITE);
		EstilosUI.estilizarBoton(btnEliminar, EstilosUI.PELIGRO, Color.WHITE);
		EstilosUI.estilizarBoton(btnLimpiar, EstilosUI.NEUTRO, EstilosUI.TEXTO_OSCURO);
		EstilosUI.estilizarBoton(btnVolver, EstilosUI.NEUTRO, EstilosUI.TEXTO_OSCURO);

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
		panelBotones.setOpaque(false);
		panelBotones.add(btnActualizar);
		panelBotones.add(btnEliminar);
		panelBotones.add(btnLimpiar);
		panelBotones.add(btnVolver);

		tarjetaInferior.add(panelCampos, BorderLayout.CENTER);
		tarjetaInferior.add(panelBotones, BorderLayout.SOUTH);
		marco.add(tarjetaInferior, BorderLayout.SOUTH);

		add(marco, BorderLayout.CENTER);

		btnActualizar.addActionListener(e -> actualizarUsuario());
		btnEliminar.addActionListener(e -> eliminarUsuario());
		btnLimpiar.addActionListener(e -> limpiarCampos());
		btnVolver.addActionListener(e -> volver());

		cargarUsuarios();
	}

	/**
	 * Consulta todos los usuarios registrados en MySQL y actualiza la tabla.
	 */
	private void cargarUsuarios() {
		modelo.setRowCount(0);
		String sql = "SELECT id, usuario, nombre, apellido, telefono, correo FROM usuarios ORDER BY id ASC";
		try (Connection con = DriverManager.getConnection(CrearTabla.URL, CrearTabla.USER, CrearTabla.PASS);
				Statement st = con.createStatement();
				ResultSet rs = st.executeQuery(sql)) {

			while (rs.next()) {
				modelo.addRow(
						new Object[] {
							rs.getInt("id"),
							rs.getString("usuario"),
							rs.getString("nombre"),
							rs.getString("apellido"),
							rs.getString("telefono"),
							rs.getString("correo")
						});
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Error al cargar usuarios: " + ex.getMessage());
		}
	}

	/**
	 * Pasa los datos de la fila seleccionada en la tabla hacia los campos de edición.
	 */
	private void cargarFilaSeleccionada() {
		int fila = tabla.getSelectedRow();
		if (fila == -1) {
			return;
		}
		idSeleccionado = (int) modelo.getValueAt(fila, 0);
		txtUsuario.setText(String.valueOf(modelo.getValueAt(fila, 1)));
		txtNombre.setText(String.valueOf(modelo.getValueAt(fila, 2)));
		txtApellido.setText(String.valueOf(modelo.getValueAt(fila, 3)));
		txtTelefono.setText(String.valueOf(modelo.getValueAt(fila, 4)));
		txtCorreo.setText(String.valueOf(modelo.getValueAt(fila, 5)));
	}

	/**
	 * Guarda en MySQL los cambios hechos al usuario seleccionado y refresca el listado.
	 */
	private void actualizarUsuario() {
		if (idSeleccionado == -1) {
			JOptionPane.showMessageDialog(this, "Selecciona un usuario de la tabla para actualizar.");
			return;
		}

		String usuario = txtUsuario.getText().trim();
		String nombre = txtNombre.getText().trim();
		String apellido = txtApellido.getText().trim();
		String telefono = txtTelefono.getText().trim();
		String correo = txtCorreo.getText().trim();

		if (usuario.isEmpty() || nombre.isEmpty() || apellido.isEmpty()
				|| telefono.isEmpty() || correo.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Completa todos los campos del usuario.");
			return;
		}

		String sql = "UPDATE usuarios SET usuario = ?, nombre = ?, apellido = ?, telefono = ?, correo = ? WHERE id = ?";
		try (Connection con = DriverManager.getConnection(CrearTabla.URL, CrearTabla.USER, CrearTabla.PASS);
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, usuario);
			ps.setString(2, nombre);
			ps.setString(3, apellido);
			ps.setString(4, telefono);
			ps.setString(5, correo);
			ps.setInt(6, idSeleccionado);
			ps.executeUpdate();

			limpiarCampos();
			cargarUsuarios();
			JOptionPane.showMessageDialog(this, "Usuario actualizado correctamente.");
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Error al actualizar usuario: " + ex.getMessage());
		}
	}

	/**
	 * Elimina de MySQL el usuario seleccionado previa confirmación y refresca la tabla.
	 */
	private void eliminarUsuario() {
		if (idSeleccionado == -1) {
			JOptionPane.showMessageDialog(this, "Selecciona un usuario de la tabla para eliminar.");
			return;
		}

		int confirm = JOptionPane.showConfirmDialog(
				this,
				"¿Seguro que deseas eliminar este usuario?",
				"Confirmar eliminación",
				JOptionPane.YES_NO_OPTION);
		if (confirm != JOptionPane.YES_OPTION) {
			return;
		}

		String sql = "DELETE FROM usuarios WHERE id = ?";
		try (Connection con = DriverManager.getConnection(CrearTabla.URL, CrearTabla.USER, CrearTabla.PASS);
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, idSeleccionado);
			ps.executeUpdate();

			limpiarCampos();
			cargarUsuarios();
			JOptionPane.showMessageDialog(this, "Usuario eliminado correctamente.");
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Error al eliminar usuario: " + ex.getMessage());
		}
	}

	/**
	 * Limpia los campos de texto y deselecciona cualquier fila de la tabla.
	 */
	private void limpiarCampos() {
		idSeleccionado = -1;
		txtUsuario.setText("");
		txtNombre.setText("");
		txtApellido.setText("");
		txtTelefono.setText("");
		txtCorreo.setText("");
		tabla.clearSelection();
	}

	/**
	 * Cierra esta ventana y regresa a la pantalla principal.
	 */
	private void volver() {
		dispose();
		if (ventanaAnterior != null) {
			ventanaAnterior.setVisible(true);
		}
	}
}