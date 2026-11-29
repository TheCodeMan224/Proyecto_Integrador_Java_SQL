package vistas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

import componentes.ComboTipoCliente;
import componentes.JTextFieldNumerico;
import componentes.JTextFieldValidado;
import componentes.PanelBotonesCRUD;
import dao.ClienteDAO;
import entidades.Cliente;
import entidades.Tipo;
import utilerias.Mensajes;
import utilerias.Validaciones;

public class FrmClientes extends JFrame implements ActionListener, KeyListener, ListSelectionListener {
	private static final long serialVersionUID = 1L;

	private final JTextFieldNumerico txtId = new JTextFieldNumerico(10);
	private final JTextFieldValidado nombre = new JTextFieldValidado(50);
	private final JTextFieldValidado apellidos = new JTextFieldValidado(50);
	private final JTextField limite = Estilo.campo();

	private final JComboBox<String> sexo = new JComboBox<>(new String[] { "Selecciona…", "Femenino", "Masculino" });
	private final ComboTipoCliente tipo = new ComboTipoCliente();
	private final PanelBotonesCRUD botones = new PanelBotonesCRUD();

	private final DefaultTableModel modelo = new DefaultTableModel(
			new Object[] { "ID", "Nombre", "Apellidos", "Sexo", "Límite de crédito", "Tipo de cliente" }, 0) {
		private static final long serialVersionUID = 1L;

		@Override
		public boolean isCellEditable(int fila, int columna) {
			return false;
		}
	};

	private JButton volver, consulta;
	private JLabel titulo, etiqueta;

	private final JTable tabla = new JTable(modelo);
	private final Map<Integer, Cliente> clientesPorId = new HashMap<>();
	private int idSeleccionado = -1;

	public FrmClientes() {
		super("Envíos · Clientes");
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setSize(1120, 760);
		setMinimumSize(new Dimension(930, 650));
		setLocationRelativeTo(null);

		initComponents();
		refrescar();
		estadoInicial();
	}

	private void initComponents() {
		JPanel root = Estilo.pagina();
		setContentPane(root);

		volver = Estilo.boton("←  Acceso", false);
		volver.addActionListener(this);

		consulta = Estilo.boton("Ver resultados  →", false);
		consulta.setPreferredSize(new Dimension(132, 32));
		consulta.setFont(new Font("Segoe UI", Font.BOLD, 11));
		consulta.setForeground(Color.BLACK);
		consulta.addActionListener(this);

		root.add(Estilo.encabezado("Clientes", null, consulta), BorderLayout.NORTH);

		JPanel centro = new JPanel(new BorderLayout(0, 18));
		centro.setOpaque(false);
		centro.add(crearFormulario(volver), BorderLayout.NORTH);
		centro.add(crearListado(), BorderLayout.CENTER);
		root.add(centro, BorderLayout.CENTER);
	}

	private JPanel crearFormulario(JButton volver) {
		JPanel form = Estilo.tarjeta();
		form.setLayout(new BorderLayout(0, 17));

		JPanel formHead = new JPanel(new BorderLayout());
		formHead.setOpaque(false);

		JPanel titulos = new JPanel(new GridLayout(1, 1));
		titulos.setOpaque(false);
		titulo = new JLabel("Datos del cliente");
		titulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
		titulos.add(titulo);

		formHead.add(titulos, BorderLayout.CENTER);
		formHead.add(volver, BorderLayout.EAST);
		form.add(formHead, BorderLayout.NORTH);

		Estilo.aplicarCampo(txtId);
		txtId.setToolTipText("Captura un ID y presiona Enter para buscar");
		txtId.addKeyListener(this);

		Estilo.aplicarCampo(nombre);
		nombre.setObligatorio(true);

		Estilo.aplicarCampo(apellidos);
		apellidos.setObligatorio(true);

		JPanel campos = new JPanel(new GridLayout(2, 3, 16, 14));
		campos.setOpaque(false);
		campos.add(campo("ID Cliente", txtId));
		campos.add(campo("Nombre", nombre));
		campos.add(campo("Apellidos", apellidos));
		campos.add(campo("Sexo", sexo));
		campos.add(campo("Límite de crédito", limite));
		campos.add(campo("Tipo de cliente", tipo));
		form.add(campos, BorderLayout.CENTER);

		form.add(crearBotones(), BorderLayout.SOUTH);
		return form;
	}

	private JPanel crearBotones() {
		botones.setOpaque(false);
		botones.getBtnNuevo().addActionListener(this);
		botones.getBtnGuardar().addActionListener(this);
		botones.getBtnEliminar().addActionListener(this);
		botones.getBtnLimpiar().addActionListener(this);
		botones.getBtnBuscar().addActionListener(this);
		return botones;
	}

	private JPanel crearListado() {
		JPanel listado = Estilo.tarjeta();
		listado.setLayout(new BorderLayout(0, 12));

		JPanel encabezado = new JPanel(new BorderLayout());
		encabezado.setOpaque(false);
		JLabel lblListado = new JLabel("Clientes registrados");
		lblListado.setFont(new Font("Segoe UI", Font.BOLD, 18));
		encabezado.add(lblListado, BorderLayout.WEST);
		listado.add(encabezado, BorderLayout.NORTH);

		Estilo.tabla(tabla);
		tabla.setAutoCreateRowSorter(false);
		tabla.getSelectionModel().addListSelectionListener(this);

		listado.add(new JScrollPane(tabla), BorderLayout.CENTER);
		return listado;
	}

	private JPanel campo(String titulo, JComponent componente) {
		JPanel panel = new JPanel(new BorderLayout(0, 6));
		panel.setOpaque(false);
		etiqueta = Estilo.etiqueta(titulo);
		etiqueta.setForeground(Color.BLACK);
		panel.add(etiqueta, BorderLayout.NORTH);

		if (componente instanceof JComboBox) {
			componente.setPreferredSize(new Dimension(220, 38));
		}
		panel.add(componente, BorderLayout.CENTER);
		return panel;
	}

	public void limpia() {
		idSeleccionado = -1;
		tabla.clearSelection();
		txtId.setValor(null);
		nombre.setText("");
		apellidos.setText("");
		limite.setText("");
		sexo.setSelectedIndex(0);

		if (tipo.getItemCount() > 0) {
			tipo.setSelectedIndex(0);
		}
	}

	public void estadoInicial() {
		limpia();
		txtId.setEnabled(true);
		soloLectura();

		botones.getBtnNuevo().setEnabled(true);
		botones.getBtnGuardar().setEnabled(false);
		botones.getBtnGuardar().setText("Guardar");
		botones.getBtnEliminar().setEnabled(false);
		botones.getBtnLimpiar().setEnabled(true);
		botones.getBtnLimpiar().setText("Limpiar");
		botones.getBtnBuscar().setEnabled(true);
		txtId.requestFocus();
	}

	public void activaFormulario() {
		nombre.setEnabled(true);
		apellidos.setEnabled(true);
		sexo.setEnabled(true);
		limite.setEnabled(true);
		tipo.setEnabled(true);
	}

	public void soloLectura() {
		nombre.setEnabled(false);
		apellidos.setEnabled(false);
		sexo.setEnabled(false);
		limite.setEnabled(false);
		tipo.setEnabled(false);
	}

	public void muestraCliente(Cliente cliente) {
		idSeleccionado = cliente.getCliid();
		txtId.setValor(cliente.getCliid());
		nombre.setText(cliente.getClinombre());
		apellidos.setText(cliente.getCliApellidos());
		sexo.setSelectedItem(sexoNombre(cliente.getCliSexo()));
		limite.setText(String.format(Locale.US, "%.2f", cliente.getCliLimiteCredito()));

		for (int i = 0; i < tipo.getItemCount(); i++) {
			if (tipo.getItemAt(i).getTipid() == cliente.getTipid()) {
				tipo.setSelectedIndex(i);
				break;
			}
		}

		activaFormulario();
		txtId.setEnabled(false);
		botones.getBtnNuevo().setEnabled(true);
		botones.getBtnGuardar().setText("Actualizar");
		botones.getBtnGuardar().setEnabled(true);
		botones.getBtnEliminar().setEnabled(true);
		botones.getBtnLimpiar().setText("Cancelar");
	}

	private void refrescar() {
		try {
			modelo.setRowCount(0);
			clientesPorId.clear();

			for (Cliente cliente : ClienteDAO.ConsultarGeneral("", "", "TODOS", 0)) {
				clientesPorId.put(cliente.getCliid(), cliente);
				modelo.addRow(new Object[] { cliente.getCliid(), cliente.getClinombre(), cliente.getCliApellidos(),
						sexoNombre(cliente.getCliSexo()),
						String.format(Locale.US, "$%,.2f", cliente.getCliLimiteCredito()), cliente.getTipnombre() });
			}
		} catch (Exception ex) {
			Mensajes.mostrarError(this, "No se pudieron cargar los clientes: " + ex.getMessage());
		}
	}

	private void prepararNuevo() {
		limpia();
		idSeleccionado = 0;
		activaFormulario();
		txtId.setEnabled(false);

		botones.getBtnNuevo().setEnabled(false);
		botones.getBtnGuardar().setText("Guardar");
		botones.getBtnGuardar().setEnabled(true);
		botones.getBtnEliminar().setEnabled(false);
		botones.getBtnLimpiar().setText("Cancelar");
		nombre.requestFocus();
	}

	private void guardar() {
		boolean nombreOk = nombre.validarCampo();
		boolean apellidosOk = apellidos.validarCampo();
		String nombreCliente = nombre.getText().trim();
		String apellidosCliente = apellidos.getText().trim();
		String importe = limite.getText().trim();
		Tipo tipoSeleccionado = tipo.getTipoSeleccionado();

		if (!nombreOk || !apellidosOk || Validaciones.esVacio(nombreCliente) || Validaciones.esVacio(apellidosCliente)
				|| sexo.getSelectedIndex() == 0 || tipoSeleccionado == null || !Validaciones.esDecimalValido(importe)) {
			Mensajes.mostrarAdvertencia(this, "Completa todos los campos y captura un límite de crédito válido.");
			return;
		}

		double cantidad = Double.parseDouble(importe.replace("$", "").replace(",", "").trim());
		if (!Double.isFinite(cantidad) || cantidad < 0) {
			Mensajes.mostrarAdvertencia(this, "El límite de crédito debe ser un importe positivo y finito.");
			limite.requestFocus();
			return;
		}

		String sexoCodigo = sexo.getSelectedIndex() == 1 ? "F" : "M";
		if (!Validaciones.esSexoValido(sexoCodigo)) {
			Mensajes.mostrarAdvertencia(this, "Selecciona un sexo válido.");
			return;
		}

		try {
			Cliente cliente = new Cliente(idSeleccionado < 0 ? 0 : idSeleccionado, nombreCliente, apellidosCliente,
					sexoCodigo.charAt(0), cantidad, tipoSeleccionado.getTipid(), tipoSeleccionado.getTipnombre());

			ClienteDAO.Guardar(cliente);
			Mensajes.mostrarInfo(this, "Cliente guardado correctamente.");
			refrescar();
			estadoInicial();
		} catch (Exception ex) {
			Mensajes.mostrarError(this, "No se pudo guardar el cliente: " + ex.getMessage());
		}
	}

	private void buscarPorId() {
		Integer idBuscado = txtId.getValor();
		if (idBuscado == null) {
			abrirConsulta();
			return;
		}

		Cliente encontrado = clientesPorId.get(idBuscado);
		if (encontrado != null) {
			muestraCliente(encontrado);
		} else {
			Mensajes.mostrarAdvertencia(this, "No se encontró un cliente con el ID " + idBuscado + ".");
			txtId.requestFocus();
		}
	}

	private void cargarSeleccion() {
		int filaVista = tabla.getSelectedRow();
		if (filaVista < 0) {
			return;
		}

		int fila = tabla.convertRowIndexToModel(filaVista);
		int id = (int) modelo.getValueAt(fila, 0);
		Cliente cliente = clientesPorId.get(id);
		if (cliente != null) {
			muestraCliente(cliente);
		}
	}

	private void eliminar() {
		if (idSeleccionado <= 0) {
			Mensajes.mostrarAdvertencia(this, "Selecciona un cliente de la tabla.");
			return;
		}
		if (!Mensajes.confirmar(this, "¿Eliminar el cliente seleccionado?")) {
			return;
		}

		try {
			ClienteDAO.Elimina(idSeleccionado);
			Mensajes.mostrarInfo(this, "Cliente eliminado.");
			refrescar();
			estadoInicial();
		} catch (Exception ex) {
			Mensajes.mostrarError(this, "No se pudo eliminar el cliente: " + ex.getMessage());
		}
	}

	private String sexoNombre(char codigo) {
		return Character.toUpperCase(codigo) == 'F' ? "Femenino" : "Masculino";
	}

	private void abrirConsulta() {
		new FrmConsultaClientes().setVisible(true);
		dispose();
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		Object src = e.getSource();
		if (src == volver) {
			new FrmLogin().setVisible(true);
			dispose();
		} else if (src == consulta) {
			abrirConsulta();
		} else if (src == botones.getBtnNuevo()) {
			prepararNuevo();
		} else if (src == botones.getBtnGuardar()) {
			guardar();
		} else if (src == botones.getBtnEliminar()) {
			eliminar();
		} else if (src == botones.getBtnLimpiar()) {
			estadoInicial();
		} else if (src == botones.getBtnBuscar()) {
			buscarPorId();
		}
	}

	@Override
	public void valueChanged(ListSelectionEvent e) {
		if (!e.getValueIsAdjusting()) {
			cargarSeleccion();
		}
	}

	@Override
	public void keyTyped(KeyEvent e) {
	}

	@Override
	public void keyPressed(KeyEvent e) {
		if (e.getSource() == txtId && e.getKeyCode() == KeyEvent.VK_ENTER) {
			buscarPorId();
		}
	}

	@Override
	public void keyReleased(KeyEvent e) {
	}
}