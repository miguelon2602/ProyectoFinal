package almacen;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Centraliza los colores, fuentes, bordes, tablas e iconos del sistema de almacén
 * para mantener una apariencia visual uniforme en todas las ventanas Swing.
 */
public final class EstilosUI {
	public static final Color FONDO_APP = new Color(244, 246, 249);
	public static final Color TARJETA_BLANCA = Color.WHITE;
	public static final Color PRIMARIO = new Color(30, 58, 138);
	public static final Color EXITO = new Color(21, 128, 61);
	public static final Color PELIGRO = new Color(185, 28, 28);
	public static final Color NEUTRO = new Color(226, 232, 240);
	public static final Color TEXTO_OSCURO = new Color(15, 23, 42);
	public static final Color TEXTO_SUAVE = new Color(71, 85, 105);
	public static final Color BORDE_SUAVE = new Color(203, 213, 225);
	public static final Color FILA_ALTERNA = new Color(248, 250, 252);
	public static final Color SELECCION_TABLA = new Color(219, 234, 254);

	public static final Font FUENTE_TITULO = new Font("SansSerif", Font.BOLD, 18);
	public static final Font FUENTE_ETIQUETA = new Font("SansSerif", Font.BOLD, 12);
	public static final Font FUENTE_INPUT = new Font("SansSerif", Font.PLAIN, 13);
	public static final Font FUENTE_BOTON = new Font("SansSerif", Font.BOLD, 12);
	public static final Font FUENTE_TABLA = new Font("SansSerif", Font.PLAIN, 13);

	/**
	 * Constructor privado para evitar instanciar la clase de utilidades.
	 */
	private EstilosUI() {
	}

	/**
	 * Aplica el LookAndFeel nativo del sistema operativo antes de mostrar ventanas.
	 */
	public static void aplicarBaseSistema() {
		try {
			UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
		} catch (Exception ignored) {
			// Si no está disponible, usa el estilo por defecto de Swing
		}
	}

	/**
	 * Crea un panel blanco con borde redondeado sutil y relleno interior.
	 */
	public static JPanel crearTarjeta(int padding) {
		JPanel panel = new JPanel();
		panel.setBackground(TARJETA_BLANCA);
		panel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDE_SUAVE, 1, true),
				BorderFactory.createEmptyBorder(padding, padding, padding, padding)));
		return panel;
	}

	/**
	 * Crea una etiqueta de título principal con el color primario.
	 */
	public static JLabel crearTitulo(String texto) {
		JLabel lbl = new JLabel(texto);
		lbl.setFont(FUENTE_TITULO);
		lbl.setForeground(PRIMARIO);
		return lbl;
	}

	/**
	 * Crea una etiqueta estándar para campos de formulario o encabezados pequeños.
	 */
	public static JLabel crearEtiqueta(String texto) {
		JLabel lbl = new JLabel(texto);
		lbl.setFont(FUENTE_ETIQUETA);
		lbl.setForeground(TEXTO_OSCURO);
		return lbl;
	}

	/**
	 * Da formato de fuente, color y padding a campos de texto o contraseñas.
	 */
	public static void estilizarCampo(JTextField campo) {
		campo.setFont(FUENTE_INPUT);
		campo.setForeground(TEXTO_OSCURO);
		campo.setBackground(Color.WHITE);
		Border linea = BorderFactory.createLineBorder(BORDE_SUAVE, 1, true);
		Border relleno = BorderFactory.createEmptyBorder(6, 8, 6, 8);
		campo.setBorder(BorderFactory.createCompoundBorder(linea, relleno));
	}

	/**
	 * Aplica color de fondo, color de texto, cursor de mano y relleno a un botón.
	 */
	public static void estilizarBoton(JButton boton, Color fondo, Color texto) {
		boton.setFont(FUENTE_BOTON);
		boton.setBackground(fondo);
		boton.setForeground(texto);
		boton.setFocusPainted(false);
		boton.setOpaque(true);
		boton.setContentAreaFilled(true);
		boton.setBorderPainted(false);
		boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
		boton.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
	}

	/**
	 * Mejora la lectura de una JTable con encabezado siempre visible, filas alternas
	 * y selección clara sin depender del cursor.
	 */
	public static void estilizarTabla(JTable tabla) {
		tabla.setFont(FUENTE_TABLA);
		tabla.setForeground(TEXTO_OSCURO);
		tabla.setRowHeight(28);
		tabla.setShowGrid(true);
		tabla.setGridColor(new Color(226, 232, 240));
		tabla.setSelectionBackground(SELECCION_TABLA);
		tabla.setSelectionForeground(TEXTO_OSCURO);
		tabla.setFillsViewportHeight(true);

		// Configura el encabezado para que el nombre de cada columna siempre sea visible
		JTableHeader header = tabla.getTableHeader();
		header.setReorderingAllowed(false);
		header.setPreferredSize(new Dimension(header.getWidth(), 34));
		header.setDefaultRenderer(new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(
					JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
				JLabel lblEncabezado = (JLabel) super.getTableCellRendererComponent(
						tbl, value, false, false, -1, column);
				lblEncabezado.setFont(FUENTE_ETIQUETA);
				lblEncabezado.setBackground(PRIMARIO);
				lblEncabezado.setForeground(Color.WHITE);
				lblEncabezado.setOpaque(true);
				lblEncabezado.setHorizontalAlignment(LEFT);
				lblEncabezado.setBorder(BorderFactory.createCompoundBorder(
						BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(15, 23, 42)),
						BorderFactory.createEmptyBorder(0, 8, 0, 8)));
				return lblEncabezado;
			}
		});

		// Da un ancho cómodo a la primera columna (ID) si existe
		if (tabla.getColumnModel().getColumnCount() > 0) {
			tabla.getColumnModel().getColumn(0).setPreferredWidth(55);
			tabla.getColumnModel().getColumn(0).setMaxWidth(80);
		}

		// Configura el estilo de las filas de datos
		tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(
					JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
				JComponent comp = (JComponent) super.getTableCellRendererComponent(
						tbl, value, isSelected, hasFocus, row, column);
				if (!isSelected) {
					comp.setBackground(row % 2 == 0 ? Color.WHITE : FILA_ALTERNA);
					comp.setForeground(TEXTO_OSCURO);
				}
				setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
				return comp;
			}
		});
	}

	/**
	 * Dibuja un icono sencillo de usuario para botones destacados.
	 */
	public static ImageIcon iconoUsuarios(int size, Color color) {
		BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = img.createGraphics();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setColor(color);

		int head = size / 3;
		g2.fillOval((size - head) / 2, size / 7, head, head);
		g2.fillArc(size / 6, size / 2 + 2, size * 2 / 3, size / 2, 0, 180);
		g2.dispose();
		return new ImageIcon(img);
	}

	/**
	 * Dibuja un icono sencillo de caja de almacén para gestión de productos.
	 */
	public static ImageIcon iconoProductos(int size, Color color) {
		BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = img.createGraphics();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setColor(color);

		int pad = size / 6;
		int boxSize = size - pad * 2;
		g2.fillRoundRect(pad, pad + 2, boxSize, boxSize, 8, 8);

		g2.setColor(PRIMARIO);
		g2.fillRect(size / 2 - 2, pad + 2, 4, boxSize);
		g2.fillRect(pad, pad + boxSize / 3, boxSize, 3);
		g2.dispose();
		return new ImageIcon(img);
	}
}