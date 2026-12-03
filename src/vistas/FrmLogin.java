package vistas;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.URL;
import java.sql.Connection;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import conexion.ConexionBD;
import utilerias.Mensajes;

//Ventana de inicio de sesión: pide los datos de conexión y, si son correctos,
//abre la pantalla de clientes
public class FrmLogin extends JFrame implements ActionListener {
	private static final long serialVersionUID = 1L;

	// Cajas de texto para los datos de conexión (la contraseña usa JPasswordField
	// para ocultarla)
	private JTextField txtServidor, txtBase, txtUsuario;
	private JPasswordField txtContrasena;
	private JButton btnConectar;
	private JPanel jpPrincipal, jpCampos, jpBotones;
	private JLabel lblTitulo;

	// Constructor: configura la ventana
	public FrmLogin() {
		super("Envíos | Inicio de sesión");
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(460, 360);
		setMinimumSize(new Dimension(420, 330));
		setLocationRelativeTo(null);
		URL urlIcono = getClass().getResource("/recursos/icono_p.png");
		if (urlIcono != null) {
			setIconImage(new ImageIcon(urlIcono).getImage());
		}

		// arma toda la pantalla
		initComponents();
		// con Enter se presiona Conectar sin tener que hacer clic
		getRootPane().setDefaultButton(btnConectar);
	}

	// Crea y acomoda los componentes de la ventana
	private void initComponents() {
		jpPrincipal = new JPanel(new BorderLayout(10, 12));
		jpPrincipal.setBorder(new EmptyBorder(16, 20, 16, 20));
		setContentPane(jpPrincipal);

		lblTitulo = new JLabel("Iniciar sesión", SwingConstants.CENTER);
		lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
		jpPrincipal.add(lblTitulo, BorderLayout.NORTH);

		jpCampos = new JPanel(new GridBagLayout());
		jpCampos.setBorder(BorderFactory.createTitledBorder("Datos de conexión"));
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(6, 8, 6, 8);
		gbc.fill = GridBagConstraints.HORIZONTAL;

		txtServidor = new JTextField(18);
		txtServidor.setToolTipText("Nombre o dirección del servidor");

		txtBase = new JTextField(18);
		txtBase.setToolTipText("Nombre de la base de datos");

		txtUsuario = new JTextField(18);
		txtUsuario.setToolTipText("Usuario de SQL Server");

		txtContrasena = new JPasswordField(18);
		txtContrasena.setToolTipText("Contraseña de SQL Server");

		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.weightx = 0.0;
		jpCampos.add(new JLabel("Servidor:"), gbc);

		gbc.gridx = 1;
		gbc.weightx = 1.0;
		jpCampos.add(txtServidor, gbc);

		gbc.gridx = 0;
		gbc.gridy = 1;
		gbc.weightx = 0.0;
		jpCampos.add(new JLabel("Base de datos:"), gbc);

		gbc.gridx = 1;
		gbc.weightx = 1.0;
		jpCampos.add(txtBase, gbc);

		gbc.gridx = 0;
		gbc.gridy = 2;
		gbc.weightx = 0.0;
		jpCampos.add(new JLabel("Usuario:"), gbc);

		gbc.gridx = 1;
		gbc.weightx = 1.0;
		jpCampos.add(txtUsuario, gbc);

		gbc.gridx = 0;
		gbc.gridy = 3;
		gbc.weightx = 0.0;
		jpCampos.add(new JLabel("Contraseña:"), gbc);

		gbc.gridx = 1;
		gbc.weightx = 1.0;
		jpCampos.add(txtContrasena, gbc);

		jpPrincipal.add(jpCampos, BorderLayout.CENTER);

		// Panel del botón Conectar, centrado abajo
		jpBotones = new JPanel();
		btnConectar = new JButton("Conectar");
		btnConectar.setFocusPainted(false);
		btnConectar.setPreferredSize(new Dimension(140, 32));
		btnConectar.addActionListener(this);
		jpBotones.add(btnConectar);
		jpPrincipal.add(jpBotones, BorderLayout.SOUTH);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == btnConectar) {
			if (txtServidor.getText().trim().isEmpty() || txtBase.getText().trim().isEmpty()
					|| txtUsuario.getText().trim().isEmpty() || txtContrasena.getPassword().length == 0) {
				Mensajes.mostrarAdvertencia(this, "Completa servidor, base de datos, usuario y contraseña.");
				return;
			}

			try (Connection conexion = ConexionBD.Conectar(txtServidor.getText().trim(), txtBase.getText().trim(),
					txtUsuario.getText().trim(), new String(txtContrasena.getPassword()))) {
				Mensajes.mostrarInfo(this, "Conexión validada.");
				new FrmClientes().setVisible(true);
				dispose();
			} catch (Exception ex) {
				Mensajes.mostrarError(this, "No se pudo conectar o validar los permisos: " + ex.getMessage());
			}
		}
	}
}