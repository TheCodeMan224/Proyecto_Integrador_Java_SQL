package vistas;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.URL;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import componentes.ComboTipoCliente;
import componentes.JTextFieldValidado;
import dao.ClienteDAO;
import entidades.Cliente;
import entidades.Tipo;
import utilerias.Mensajes;

//Pantalla de consulta avanzada: filtros combinados (nombre, apellidos, tipo y sexo)
//y los resultados en una JTable
public class FrmConsultaClientes extends JFrame implements ActionListener {
	private static final long serialVersionUID = 1L;

	private JTextFieldValidado txtNombre, txtApellidos;
	private JComboBox<String> cmbSexo;
	private ComboTipoCliente cmbTipo;
	private JButton btnVolver, btnLimpiar, btnBuscar;
	private JLabel lblTitulo;
	private JPanel jpPrincipal, jpSuperior, jpCentro, jpFiltros, jpCampos, jpAcciones, jpResultados;

	// Modelo y tabla donde se muestran los resultados
	private DefaultTableModel modelo;
	private JTable tblResultados;

	// Constructor: configura la ventana
	public FrmConsultaClientes() {
		super("Envíos | Consulta de clientes");
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(940, 600);
		setMinimumSize(new Dimension(820, 520));
		setLocationRelativeTo(null);
		URL urlIcono = getClass().getResource("/recursos/icono_p.png");
		if (urlIcono != null) {
			setIconImage(new ImageIcon(urlIcono).getImage());
		}

		// arma toda la pantalla
		initComponents();
		// agrega la opción "Todos" al combo de tipos
		prepararComboTipos();
		btnBuscar.doClick(); // Ejecuta la búsqueda general al abrir
	}

	// Crea y acomoda los componentes de la ventana
	private void initComponents() {
		jpPrincipal = new JPanel(new BorderLayout(10, 12));
		jpPrincipal.setBorder(new EmptyBorder(14, 18, 14, 18));
		setContentPane(jpPrincipal);

		jpSuperior = new JPanel(new BorderLayout());
		lblTitulo = new JLabel("Consulta de Clientes");
		lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
		jpSuperior.add(lblTitulo, BorderLayout.WEST);

		btnVolver = new JButton("Volver a Clientes");
		btnVolver.setFocusPainted(false);
		btnVolver.addActionListener(this);
		jpSuperior.add(btnVolver, BorderLayout.EAST);
		jpPrincipal.add(jpSuperior, BorderLayout.NORTH);

		jpCentro = new JPanel(new BorderLayout(0, 12));

		jpFiltros = new JPanel(new BorderLayout(0, 8));
		jpFiltros.setBorder(BorderFactory.createTitledBorder("Filtros de búsqueda"));

		txtNombre = new JTextFieldValidado(50);
		txtApellidos = new JTextFieldValidado(50);
		cmbTipo = new ComboTipoCliente();
		cmbSexo = new JComboBox<>(new String[] { "Todos", "Femenino", "Masculino" });

		jpCampos = new JPanel(new GridLayout(1, 4, 12, 0));
		jpCampos.setBorder(new EmptyBorder(6, 10, 2, 10));
		jpCampos.add(crearCampo("Nombre:", txtNombre));
		jpCampos.add(crearCampo("Apellidos:", txtApellidos));
		jpCampos.add(crearCampo("Tipo de cliente:", cmbTipo));
		jpCampos.add(crearCampo("Sexo:", cmbSexo));
		jpFiltros.add(jpCampos, BorderLayout.CENTER);

		jpAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
		btnLimpiar = new JButton("Limpiar filtros");
		btnLimpiar.setFocusPainted(false);
		btnLimpiar.addActionListener(this);

		btnBuscar = new JButton("Buscar");
		btnBuscar.setFocusPainted(false);
		btnBuscar.addActionListener(this);

		jpAcciones.add(btnLimpiar);
		jpAcciones.add(btnBuscar);
		jpFiltros.add(jpAcciones, BorderLayout.SOUTH);

		jpCentro.add(jpFiltros, BorderLayout.NORTH);

		jpResultados = new JPanel(new BorderLayout());
		jpResultados.setBorder(BorderFactory.createTitledBorder("Resultados"));

		// Encabezados de la tabla; las celdas no se pueden editar porque solo es consulta
		modelo = new DefaultTableModel(
				new Object[] { "ID", "Nombre", "Apellidos", "Sexo", "Límite de crédito", "Tipo de cliente" }, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};

		tblResultados = new JTable(modelo);
		tblResultados.setRowHeight(24);
		tblResultados.setFillsViewportHeight(true);
		tblResultados.getTableHeader().setReorderingAllowed(false);

		jpResultados.add(new JScrollPane(tblResultados), BorderLayout.CENTER);
		jpCentro.add(jpResultados, BorderLayout.CENTER);

		jpPrincipal.add(jpCentro, BorderLayout.CENTER);
	}

	private JPanel crearCampo(String etiqueta, JComponent componente) {
		JPanel jpCampo = new JPanel(new BorderLayout(0, 4));
		jpCampo.add(new JLabel(etiqueta), BorderLayout.NORTH);
		componente.setPreferredSize(new Dimension(160, 28));
		jpCampo.add(componente, BorderLayout.CENTER);
		return jpCampo;
	}

	private void prepararComboTipos() {
		// Si ComboTipoCliente ya traía un texto por defecto (ej. "Selecciona..."), lo
		// quita primero
		if (cmbTipo.getItemCount() > 0 && cmbTipo.getItemAt(0).getTipid() <= 0) {
			cmbTipo.removeItemAt(0);
		}

		Tipo todos = new Tipo();
		todos.setTipid(0);
		todos.setTipnombre("Todos");
		cmbTipo.insertItemAt(todos, 0);
		cmbTipo.setSelectedIndex(0);
	}

	// Eventos de los botones de la pantalla
	@Override
	public void actionPerformed(ActionEvent e) {
		// Volver: regresa a la pantalla de clientes
		if (e.getSource() == btnVolver) {
			new FrmClientes().setVisible(true);
			dispose();
		}
		// Limpiar filtros: deja las cajas vacías y los combos en "Todos"
		if (e.getSource() == btnLimpiar) {
			txtNombre.setText("");
			txtApellidos.setText("");
			cmbSexo.setSelectedIndex(0);
			if (cmbTipo.getItemCount() > 0) {
				cmbTipo.setSelectedIndex(0);
			}

		}
		// Buscar: manda los filtros al DAO y llena la tabla con el resultado
		if (e.getSource() == btnBuscar) {
			String sexoCodigo = "TODOS";
			if (cmbSexo.getSelectedIndex() == 1) {
				sexoCodigo = "F";
			} else if (cmbSexo.getSelectedIndex() == 2) {
				sexoCodigo = "M";
			}

			Tipo tipoSeleccionado = cmbTipo.getTipoSeleccionado();
			int tipoId = tipoSeleccionado != null ? tipoSeleccionado.getTipid() : 0;

			try {
				modelo.setRowCount(0);
				for (Cliente cliente : ClienteDAO.consultar(txtNombre.getText().trim(), txtApellidos.getText().trim(),
						sexoCodigo, tipoId)) {
					String sexoTexto = Character.toUpperCase(cliente.getCliSexo()) == 'F' ? "Femenino" : "Masculino";

					modelo.addRow(new Object[] { cliente.getCliid(), cliente.getClinombre(), cliente.getCliApellidos(),
							sexoTexto, String.format(Locale.US, "$%,.2f", cliente.getCliLimiteCredito()),
							cliente.getTipnombre() });
				}

				if (modelo.getRowCount() == 0) {
					Mensajes.mostrarInfo(this, "No se encontraron clientes con los filtros seleccionados.");
				}
			} catch (Exception ex) {
				Mensajes.mostrarError(this, "No se pudo realizar la consulta: " + ex.getMessage());
			}
		}
	}
}