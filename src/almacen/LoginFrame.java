package almacen;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * Pantalla de inicio de sesión con estilo visual unificado.
 * Valida credenciales en la tabla 'usuarios' y permite ir al registro.
 */
public class LoginFrame extends JFrame {
	private JTextField txtUsuario = new JTextField(16);
	private JPasswordField txtPassword = new JPasswordField(16);

	/**
	 * Construye la ventana de login, aplica el diseño y conecta los botones.
	 */
	public LoginFrame() {
		setTitle("Iniciar Sesión - Sistema de Almacén");
		setSize(440, 270);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		getContentPane().setBackground(EstilosUI.FONDO_APP);
		setLayout(new BorderLayout(12, 12));

		JPanel marcoExterno = new JPanel(new BorderLayout(10, 10));
		marcoExterno.setBackground(EstilosUI.FONDO_APP);
		marcoExterno.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

		JPanel tarjeta = EstilosUI.crearTarjeta(18);
		tarjeta.setLayout(new BorderLayout(12, 14));

		JLabel lblTitulo = EstilosUI.crearTitulo("Acceso al Sistema de Almacén");
		lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);

		// Configura los campos de usuario y contraseña oculta
		JPanel panelCampos = new JPanel(new GridLayout(2, 2, 10, 10));
		panelCampos.setOpaque(false);
		EstilosUI.estilizarCampo(txtUsuario);
		EstilosUI.estilizarCampo(txtPassword);

		panelCampos.add(EstilosUI.crearEtiqueta("Usuario:"));
		panelCampos.add(txtUsuario);
		panelCampos.add(EstilosUI.crearEtiqueta("Contraseña:"));
		panelCampos.add(txtPassword);

		JButton btnIniciar = new JButton("Iniciar sesión");
		JButton btnIrRegistro = new JButton("Registrarse");
		EstilosUI.estilizarBoton(btnIniciar, EstilosUI.PRIMARIO, Color.WHITE);
		EstilosUI.estilizarBoton(btnIrRegistro, EstilosUI.EXITO, Color.WHITE);

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
		panelBotones.setOpaque(false);
		panelBotones.add(btnIniciar);
		panelBotones.add(btnIrRegistro);

		tarjeta.add(lblTitulo, BorderLayout.NORTH);
		tarjeta.add(panelCampos, BorderLayout.CENTER);
		tarjeta.add(panelBotones, BorderLayout.SOUTH);

		marcoExterno.add(tarjeta, BorderLayout.CENTER);
		add(marcoExterno, BorderLayout.CENTER);

		btnIniciar.addActionListener(e -> iniciarSesion());
		btnIrRegistro.addActionListener(e -> abrirRegistro());
	}

	/**
	 * Verifica que ambos campos estén llenos y consulta el usuario en MySQL.
	 * Si entra, cierra el login y abre la pantalla principal.
	 */
	private void iniciarSesion() {
		String usuario = txtUsuario.getText().trim();
		String password = new String(txtPassword.getPassword()).trim();

		if (usuario.isEmpty() || password.isEmpty()) {
			JOptionPane.showMessageDialog(
					this,
					"debe ingresar su usuario y contraseña, si no está registrado debe registrarse",
					"Campos incompletos",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		String sql = "SELECT id, usuario, nombre, apellido FROM usuarios WHERE usuario = ? AND password = ?";
		try (Connection con = DriverManager.getConnection(CrearTabla.URL, CrearTabla.USER, CrearTabla.PASS);
				PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, usuario);
			ps.setString(2, password);

			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					String nombreCompleto = rs.getString("nombre") + " " + rs.getString("apellido");
					JOptionPane.showMessageDialog(this, "Bienvenido/a, " + nombreCompleto);
					dispose();
					new PrincipalFrame(rs.getString("usuario")).setVisible(true);
				} else {
					JOptionPane.showMessageDialog(
							this,
							"Usuario o contraseña incorrectos.",
							"Acceso denegado",
							JOptionPane.ERROR_MESSAGE);
				}
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Error al iniciar sesión: " + ex.getMessage());
		}
	}

	/**
	 * Oculta el login y abre la pantalla de registro de usuarios.
	 */
	private void abrirRegistro() {
		setVisible(false);
		new RegistroFrame(this).setVisible(true);
	}

	/**
	 * Punto de entrada de la aplicación con el estilo base del sistema.
	 */
	public static void main(String[] args) {
		EstilosUI.aplicarBaseSistema();
		SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
	}
}