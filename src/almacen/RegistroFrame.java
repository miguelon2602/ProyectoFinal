package almacen;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLIntegrityConstraintViolationException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Pantalla de registro de nuevos usuarios con estilo visual unificado.
 */
public class RegistroFrame extends JFrame {
	private final JFrame ventanaAnterior;

	private JTextField txtUsuario = new JTextField(18);
	private JTextField txtNombre = new JTextField(18);
	private JTextField txtApellido = new JTextField(18);
	private JTextField txtTelefono = new JTextField(18);
	private JTextField txtCorreo = new JTextField(18);
	private JPasswordField txtPassword = new JPasswordField(18);
	private JPasswordField txtConfirmar = new JPasswordField(18);

	/**
	 * Construye la ventana de registro y configura los campos y botones.
	 */
	public RegistroFrame(JFrame ventanaAnterior) {
		this.ventanaAnterior = ventanaAnterior;

		setTitle("Registro de Usuario - Sistema de Almacén");
		setSize(480, 410);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLocationRelativeTo(null);
		getContentPane().setBackground(EstilosUI.FONDO_APP);
		setLayout(new BorderLayout(10, 10));

		JPanel marcoExterno = new JPanel(new BorderLayout());
		marcoExterno.setBackground(EstilosUI.FONDO_APP);
		marcoExterno.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

		JPanel tarjeta = EstilosUI.crearTarjeta(16);
		tarjeta.setLayout(new BorderLayout(10, 12));

		JLabel lblTitulo = EstilosUI.crearTitulo("Registro de Nuevo Usuario");
		lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);

		// Aplica el estilo visual a cada campo de entrada
		EstilosUI.estilizarCampo(txtUsuario);
		EstilosUI.estilizarCampo(txtNombre);
		EstilosUI.estilizarCampo(txtApellido);
		EstilosUI.estilizarCampo(txtTelefono);
		EstilosUI.estilizarCampo(txtCorreo);
		EstilosUI.estilizarCampo(txtPassword);
		EstilosUI.estilizarCampo(txtConfirmar);

		JPanel panelForm = new JPanel(new GridLayout(7, 2, 8, 8));
		panelForm.setOpaque(false);
		panelForm.add(EstilosUI.crearEtiqueta("Nombre de usuario:"));
		panelForm.add(txtUsuario);
		panelForm.add(EstilosUI.crearEtiqueta("Nombre:"));
		panelForm.add(txtNombre);
		panelForm.add(EstilosUI.crearEtiqueta("Apellido:"));
		panelForm.add(txtApellido);
		panelForm.add(EstilosUI.crearEtiqueta("Número de teléfono:"));
		panelForm.add(txtTelefono);
		panelForm.add(EstilosUI.crearEtiqueta("Correo electrónico:"));
		panelForm.add(txtCorreo);
		panelForm.add(EstilosUI.crearEtiqueta("Contraseña:"));
		panelForm.add(txtPassword);
		panelForm.add(EstilosUI.crearEtiqueta("Confirmar contraseña:"));
		panelForm.add(txtConfirmar);

		JButton btnRegistrar = new JButton("Registrar");
		JButton btnVolver = new JButton("Volver");
		EstilosUI.estilizarBoton(btnRegistrar, EstilosUI.EXITO, Color.WHITE);
		EstilosUI.estilizarBoton(btnVolver, EstilosUI.NEUTRO, EstilosUI.TEXTO_OSCURO);

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
		panelBotones.setOpaque(false);
		panelBotones.add(btnRegistrar);
		panelBotones.add(btnVolver);

		tarjeta.add(lblTitulo, BorderLayout.NORTH);
		tarjeta.add(panelForm, BorderLayout.CENTER);
		tarjeta.add(panelBotones, BorderLayout.SOUTH);

		marcoExterno.add(tarjeta, BorderLayout.CENTER);
		add(marcoExterno, BorderLayout.CENTER);

		btnRegistrar.addActionListener(e -> registrarUsuario());
		btnVolver.addActionListener(e -> volver());
	}

	/**
	 * Valida que ningún campo esté vacío, verifica que ambas contraseñas coincidan
	 * e inserta el nuevo usuario en la base de datos.
	 */
	private void registrarUsuario() {
		String usuario = txtUsuario.getText().trim();
		String nombre = txtNombre.getText().trim();
		String apellido = txtApellido.getText().trim();
		String telefono = txtTelefono.getText().trim();
		String correo = txtCorreo.getText().trim();
		String password = new String(txtPassword.getPassword());
		String confirmar = new String(txtConfirmar.getPassword());

		// Revisa cada campo obligatorio para indicar cuál falta
		if (usuario.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Falta llenar el campo: Nombre de usuario.");
			return;
		}
		if (nombre.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Falta llenar el campo: Nombre.");
			return;
		}
		if (apellido.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Falta llenar el campo: Apellido.");
			return;
		}
		if (telefono.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Falta llenar el campo: Número de teléfono.");
			return;
		}
		if (correo.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Falta llenar el campo: Correo electrónico.");
			return;
		}
		if (password.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Falta llenar el campo: Contraseña.");
			return;
		}
		if (confirmar.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Falta llenar el campo: Confirmar contraseña.");
			return;
		}
		if (!password.equals(confirmar)) {
			JOptionPane.showMessageDialog(
					this,
					"La contraseña y la confirmación de contraseña no coinciden.",
					"Error de contraseña",
					JOptionPane.ERROR_MESSAGE);
			return;
		}

		String sql = "INSERT INTO usuarios (usuario, nombre, apellido, telefono, correo, password) "
				+ "VALUES (?, ?, ?, ?, ?, ?)";
		try (Connection con = DriverManager.getConnection(CrearTabla.URL, CrearTabla.USER, CrearTabla.PASS);
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, usuario);
			ps.setString(2, nombre);
			ps.setString(3, apellido);
			ps.setString(4, telefono);
			ps.setString(5, correo);
			ps.setString(6, password);
			ps.executeUpdate();

			JOptionPane.showMessageDialog(this, "Usuario registrado correctamente.");
			volver();
		} catch (SQLIntegrityConstraintViolationException ex) {
			JOptionPane.showMessageDialog(this, "Ese nombre de usuario ya está registrado.");
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Error al registrar usuario: " + ex.getMessage());
		}
	}

	/**
	 * Cierra la ventana de registro y vuelve a mostrar la ventana anterior.
	 */
	private void volver() {
		dispose();
		if (ventanaAnterior != null) {
			ventanaAnterior.setVisible(true);
		}
	}
}