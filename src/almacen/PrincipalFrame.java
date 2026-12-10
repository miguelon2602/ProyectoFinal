package almacen;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Pantalla principal del sistema tras iniciar sesión.
 * Muestra el usuario activo, botón de cerrar sesión y accesos a gestión.
 */
public class PrincipalFrame extends JFrame {
	private final String usuarioActual;

	/**
	 * Construye la ventana principal con la barra superior y los botones de módulos.
	 */
	public PrincipalFrame(String usuarioActual) {
		this.usuarioActual = usuarioActual;

		setTitle("Panel Principal - Sistema de Almacén");
		setSize(560, 340);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		getContentPane().setBackground(EstilosUI.FONDO_APP);
		setLayout(new BorderLayout(12, 12));

		// Barra superior con usuario activo y botón para cerrar sesión
		JPanel panelSuperior = EstilosUI.crearTarjeta(10);
		panelSuperior.setLayout(new BorderLayout());
		JLabel lblBienvenida = new JLabel("Sesión activa: " + usuarioActual);
		lblBienvenida.setFont(new Font("SansSerif", Font.BOLD, 13));
		lblBienvenida.setForeground(EstilosUI.TEXTO_OSCURO);

		JButton btnCerrarSesion = new JButton("Cerrar sesión");
		EstilosUI.estilizarBoton(btnCerrarSesion, EstilosUI.PELIGRO, Color.WHITE);
		btnCerrarSesion.addActionListener(e -> cerrarSesion());

		panelSuperior.add(lblBienvenida, BorderLayout.WEST);
		panelSuperior.add(btnCerrarSesion, BorderLayout.EAST);

		JPanel marcoSuperior = new JPanel(new BorderLayout());
		marcoSuperior.setBackground(EstilosUI.FONDO_APP);
		marcoSuperior.setBorder(BorderFactory.createEmptyBorder(14, 14, 0, 14));
		marcoSuperior.add(panelSuperior, BorderLayout.CENTER);
		add(marcoSuperior, BorderLayout.NORTH);

		// Panel central con los dos módulos principales
		JPanel panelCentro = new JPanel(new GridLayout(1, 2, 18, 18));
		panelCentro.setBackground(EstilosUI.FONDO_APP);
		panelCentro.setBorder(BorderFactory.createEmptyBorder(16, 18, 18, 18));

		JButton btnUsuarios = crearTarjetaBoton(
				"Gestión de usuarios",
				EstilosUI.iconoUsuarios(36, Color.WHITE),
				EstilosUI.PRIMARIO);
		JButton btnProductos = crearTarjetaBoton(
				"Gestión de productos",
				EstilosUI.iconoProductos(36, Color.WHITE),
				EstilosUI.EXITO);

		btnUsuarios.addActionListener(e -> abrirGestionUsuarios());
		btnProductos.addActionListener(e -> abrirGestionProductos());

		panelCentro.add(btnUsuarios);
		panelCentro.add(btnProductos);
		add(panelCentro, BorderLayout.CENTER);
	}

	/**
	 * Crea un botón grande con icono arriba, texto debajo y estilo de tarjeta.
	 */
	private JButton crearTarjetaBoton(String texto, Icon icono, Color colorFondo) {
		JButton boton = new JButton(texto, icono);
		EstilosUI.estilizarBoton(boton, colorFondo, Color.WHITE);
		boton.setHorizontalTextPosition(SwingConstants.CENTER);
		boton.setVerticalTextPosition(SwingConstants.BOTTOM);
		boton.setIconTextGap(12);
		boton.setFont(new Font("SansSerif", Font.BOLD, 14));
		return boton;
	}

	/**
	 * Oculta esta ventana y abre la gestión de usuarios.
	 */
	private void abrirGestionUsuarios() {
		setVisible(false);
		new UsuariosFrame(this).setVisible(true);
	}

	/**
	 * Oculta esta ventana y abre la gestión de productos.
	 */
	private void abrirGestionProductos() {
		setVisible(false);
		new GestionProductosFrame(this).setVisible(true);
	}

	/**
	 * Cierra la sesión actual y regresa a la pantalla de inicio de sesión.
	 */
	private void cerrarSesion() {
		dispose();
		new LoginFrame().setVisible(true);
	}
}