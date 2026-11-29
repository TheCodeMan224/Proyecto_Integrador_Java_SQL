package vistas;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Locale;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import componentes.ComboTipoCliente;
import componentes.JTextFieldValidado;
import dao.ClienteDAO;
import entidades.Cliente;
import entidades.Tipo;
import utilerias.Mensajes;

public class FrmConsultaClientes extends JFrame implements ActionListener {
	private static final long serialVersionUID = 1L;

	private final JTextFieldValidado nombre = new JTextFieldValidado(50);
	private final JTextFieldValidado apellidos = new JTextFieldValidado(50);
	private final JComboBox<String> sexo = new JComboBox<>(new String[] { "Todos", "Femenino", "Masculino" });
	private final ComboTipoCliente tipo = new ComboTipoCliente();

	private final DefaultTableModel modelo = new DefaultTableModel(
			new Object[] { "ID", "Nombre", "Apellidos", "Sexo", "Límite de crédito", "Tipo de cliente" }, 0) {
		private static final long serialVersionUID = 1L;

		@Override
		public boolean isCellEditable(int fila, int columna) {
			return false;
		}
	};

	private JButton volver, limpiar, buscar;
	private final JTable tabla = new JTable(modelo);

	public FrmConsultaClientes() {
		super("Envíos · Consulta de clientes");
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setSize(1080, 700);
		setMinimumSize(new Dimension(900, 600));
		setLocationRelativeTo(null);

		initComponents();
		prepararComboTipos();
		buscar();
	}

	private void initComponents() {
		JPanel root = Estilo.pagina();
		setContentPane(root);

		volver = Estilo.boton("←  Clientes", false);
		volver.addActionListener(this);
		root.add(Estilo.encabezado("Consulta de clientes", null, volver), BorderLayout.NORTH);

		JPanel body = new JPanel(new BorderLayout(0, 16));
		body.setOpaque(false);
		body.add(crearFiltros(), BorderLayout.NORTH);
		body.add(crearResultados(), BorderLayout.CENTER);
		root.add(body, BorderLayout.CENTER);
	}

	private JPanel crearFiltros() {
		JPanel filtro = Estilo.tarjeta();
		filtro.setLayout(new BorderLayout(12, 12));

		Estilo.aplicarCampo(nombre);
		Estilo.aplicarCampo(apellidos);

		JPanel campos = new JPanel(new GridLayout(1, 4, 12, 0));
		campos.setOpaque(false);
		campos.add(campo("Nombre", nombre));
		campos.add(campo("Apellidos", apellidos));
		campos.add(campo("Tipo de cliente", tipo));
		campos.add(campo("Sexo", sexo));
		filtro.add(campos, BorderLayout.CENTER);

		limpiar = Estilo.boton("Limpiar filtros", false);
		limpiar.setPreferredSize(new Dimension(148, 38));
		limpiar.addActionListener(this);

		buscar = Estilo.boton("Buscar", true);
		buscar.addActionListener(this);

		JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		acciones.setOpaque(false);
		acciones.add(limpiar);
		acciones.add(buscar);
		filtro.add(acciones, BorderLayout.SOUTH);
		return filtro;
	}

	private JPanel crearResultados() {
		JPanel resultados = Estilo.tarjeta();
		resultados.setLayout(new BorderLayout(0, 12));

		JPanel encabezado = new JPanel(new BorderLayout());
		encabezado.setOpaque(false);
		JLabel titulo = new JLabel("Resultados");
		titulo.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18));
		encabezado.add(titulo, BorderLayout.WEST);
		resultados.add(encabezado, BorderLayout.NORTH);

		Estilo.tabla(tabla);
		tabla.setAutoCreateRowSorter(false);
		resultados.add(new JScrollPane(tabla), BorderLayout.CENTER);
		return resultados;
	}

	private JPanel campo(String titulo, JComponent componente) {
		JPanel panel = new JPanel(new BorderLayout(0, 6));
		panel.setOpaque(false);
		panel.add(Estilo.etiqueta(titulo), BorderLayout.NORTH);
		componente.setPreferredSize(new Dimension(170, 38));
		panel.add(componente, BorderLayout.CENTER);
		return panel;
	}

	private void prepararComboTipos() {
		Tipo todos = new Tipo();
		todos.setTipid(0);
		todos.setTipnombre("Todos");
		tipo.insertItemAt(todos, 0);
		tipo.setSelectedIndex(0);
	}

	private void limpiarFiltros() {
		nombre.setText("");
		apellidos.setText("");
		sexo.setSelectedIndex(0);
		if (tipo.getItemCount() > 0) {
			tipo.setSelectedIndex(0);
		}
		buscar();
	}

	private void buscar() {
		String sexoCodigo = "TODOS";
		if (sexo.getSelectedIndex() == 1) {
			sexoCodigo = "F";
		} else if (sexo.getSelectedIndex() == 2) {
			sexoCodigo = "M";
		}

		Tipo tipoSeleccionado = tipo.getTipoSeleccionado();
		int tipoId = tipoSeleccionado != null ? tipoSeleccionado.getTipid() : 0;

		try {
			modelo.setRowCount(0);
			for (Cliente cliente : ClienteDAO.ConsultarGeneral(nombre.getText().trim(), apellidos.getText().trim(),
					sexoCodigo, tipoId)) {
				String sexoTexto = Character.toUpperCase(cliente.getCliSexo()) == 'F' ? "Femenino" : "Masculino";

				modelo.addRow(new Object[] { cliente.getCliid(), cliente.getClinombre(), cliente.getCliApellidos(),
						sexoTexto, String.format(Locale.US, "$%,.2f", cliente.getCliLimiteCredito()),
						cliente.getTipnombre() });
			}
		} catch (Exception ex) {
			Mensajes.mostrarError(this, "No se pudo realizar la consulta: " + ex.getMessage());
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		Object src = e.getSource();
		if (src == volver) {
			new FrmClientes().setVisible(true);
			dispose();
		} else if (src == limpiar) {
			limpiarFiltros();
		} else if (src == buscar) {
			buscar();
		}
	}
}