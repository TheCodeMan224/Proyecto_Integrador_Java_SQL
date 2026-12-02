package vistas;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.net.URL;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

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

public class FrmClientes extends JFrame implements ActionListener, KeyListener, ListSelectionListener {
	private static final long serialVersionUID = 1L;

	private JTextFieldNumerico txtId;
	private JTextFieldValidado txtNombre, txtApellidos;
	private JTextFieldNumerico txtLimite;
	private JComboBox<String> cmbSexo;
	private ComboTipoCliente cmbTipo;
	private PanelBotonesCRUD pnlBotones;

	private JButton btnVolver, btnConsulta;
	private JLabel lblTitulo;
	private JPanel jpPrincipal, jpSuperior, jpNavegacion, jpCentro, jpFormulario, jpCampos, jpListado;

	private DefaultTableModel modelo;
	private JTable tblClientes;
	private final Map<Integer, Cliente> clientesPorId = new HashMap<>();
	private int idSeleccionado = -1;

	public FrmClientes() {
		super("Envíos | Clientes");
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(960, 640);
		setMinimumSize(new Dimension(840, 560));
		setLocationRelativeTo(null);
		URL urlIcono = getClass().getResource("/recursos/icono_p.png");
		if (urlIcono != null) {
		    setIconImage(new ImageIcon(urlIcono).getImage());
		}

		initComponents(); // construye la interfaz
		refrescar(); // carga los clientes en la tabla
		estadoInicial(); // deja la pantalla lista para capturar o buscar
	}

	private void initComponents() {
		jpPrincipal = new JPanel(new BorderLayout(10, 12));
		jpPrincipal.setBorder(new EmptyBorder(14, 18, 14, 18));
		setContentPane(jpPrincipal);

		// Barra superior
		jpSuperior = new JPanel(new BorderLayout());
		lblTitulo = new JLabel("Administración de Clientes");
		lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
		jpSuperior.add(lblTitulo, BorderLayout.WEST);

		jpNavegacion = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		btnConsulta = new JButton("Consulta avanzada");
		btnConsulta.setFocusPainted(false);
		btnConsulta.addActionListener(this);

		btnVolver = new JButton("Cerrar sesión");
		btnVolver.setFocusPainted(false);
		btnVolver.addActionListener(this);

		jpNavegacion.add(btnConsulta);
		jpNavegacion.add(btnVolver);
		jpSuperior.add(jpNavegacion, BorderLayout.EAST);
		jpPrincipal.add(jpSuperior, BorderLayout.NORTH);

		// Panel central (formulario + tabla)
		jpCentro = new JPanel(new BorderLayout(0, 12));

		jpFormulario = new JPanel(new BorderLayout(0, 10));
		jpFormulario.setBorder(BorderFactory.createTitledBorder("Datos del cliente"));

		txtId = new JTextFieldNumerico(10);
		txtId.setToolTipText("Captura un ID y presiona Enter para buscar");
		txtId.addKeyListener(this);

		txtNombre = new JTextFieldValidado(50);
		txtNombre.setObligatorio(true);  // no se puede dejar vacío
		txtNombre.setMayusculas(true); // convierte lo escrito a mayúsculas
		txtNombre.setSoloLetras(true); // rechaza números y símbolos

		txtApellidos = new JTextFieldValidado(50);
		txtApellidos.setObligatorio(true);  // no se puede dejar vacío
		txtApellidos.setMayusculas(true); // convierte lo escrito a mayúsculas
		txtApellidos.setSoloLetras(true); // rechaza números y símbolos

		cmbSexo = new JComboBox<>(new String[] { "Selecciona…", "Femenino", "Masculino" });
		txtLimite = new JTextFieldNumerico(12);
		txtLimite.setPermitirDecimales(true);
		cmbTipo = new ComboTipoCliente();

		// formulario en cuadrícula de 2 filas x 3 columnas
		jpCampos = new JPanel(new GridLayout(2, 3, 14, 10));
		jpCampos.setBorder(new EmptyBorder(6, 10, 4, 10));
		jpCampos.add(crearCampo("ID Cliente:", txtId));
		jpCampos.add(crearCampo("Nombre:", txtNombre));
		jpCampos.add(crearCampo("Apellidos:", txtApellidos));
		jpCampos.add(crearCampo("Sexo:", cmbSexo));
		jpCampos.add(crearCampo("Límite de crédito:", txtLimite));
		jpCampos.add(crearCampo("Tipo de cliente:", cmbTipo));
		jpFormulario.add(jpCampos, BorderLayout.CENTER);

		pnlBotones = new PanelBotonesCRUD();
		pnlBotones.getBtnNuevo().addActionListener(this);
		pnlBotones.getBtnGuardar().addActionListener(this);
		pnlBotones.getBtnEliminar().addActionListener(this);
		pnlBotones.getBtnLimpiar().addActionListener(this);
		pnlBotones.getBtnBuscar().addActionListener(this);
		jpFormulario.add(pnlBotones, BorderLayout.SOUTH);

		jpCentro.add(jpFormulario, BorderLayout.NORTH);

		// Tabla de registros
		jpListado = new JPanel(new BorderLayout());
		jpListado.setBorder(BorderFactory.createTitledBorder("Clientes registrados"));

		// el modelo no permite editar celdas: la tabla es solo de consulta
		modelo = new DefaultTableModel(
				new Object[] { "ID", "Nombre", "Apellidos", "Sexo", "Límite de crédito", "Tipo de cliente" }, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};

		tblClientes = new JTable(modelo);
		tblClientes.setRowHeight(24);
		tblClientes.setFillsViewportHeight(true);
		tblClientes.getTableHeader().setReorderingAllowed(false);
		tblClientes.getSelectionModel().addListSelectionListener(this);

		jpListado.add(new JScrollPane(tblClientes), BorderLayout.CENTER);
		jpCentro.add(jpListado, BorderLayout.CENTER);

		jpPrincipal.add(jpCentro, BorderLayout.CENTER);
	}

	private JPanel crearCampo(String etiqueta, JComponent componente) {
		JPanel jpCampo = new JPanel(new BorderLayout(0, 4));
		jpCampo.add(new JLabel(etiqueta), BorderLayout.NORTH);
		componente.setPreferredSize(new Dimension(180, 28));
		jpCampo.add(componente, BorderLayout.CENTER);
		return jpCampo;
	}

	// borra todos los campos y quita la selección de la tabla
	public void limpia() {
		idSeleccionado = -1;
		tblClientes.clearSelection();
		txtId.setValor(null);
		txtNombre.setText("");
		txtNombre.resetVisualState(); 
		txtApellidos.setText("");
		txtApellidos.resetVisualState(); 
		txtLimite.setValor(null); 
		cmbSexo.setSelectedIndex(0);

		if (cmbTipo.getItemCount() > 0) {
			cmbTipo.setSelectedIndex(0);
		}
	}

	// pantalla inicial: campos bloqueados, solo se puede buscar o crear un cliente nuevo
	public void estadoInicial() {
		limpia();
		txtId.setEnabled(true);
		soloLectura();

		pnlBotones.getBtnNuevo().setEnabled(true);
		pnlBotones.getBtnGuardar().setEnabled(false);
		pnlBotones.getBtnGuardar().setText("Guardar");
		pnlBotones.getBtnEliminar().setEnabled(false);
		pnlBotones.getBtnLimpiar().setEnabled(true);
		pnlBotones.getBtnLimpiar().setText("Limpiar");
		pnlBotones.getBtnBuscar().setEnabled(true);
		txtId.requestFocus();
	}

	// habilita los campos para capturar o modificar
	public void activaFormulario() {
		txtNombre.setEnabled(true);
		txtApellidos.setEnabled(true);
		cmbSexo.setEnabled(true);
		txtLimite.setEnabled(true);
		cmbTipo.setEnabled(true);
	}

	// bloquea los campos para evitar capturar sin pulsar Nuevo o Buscar
	public void soloLectura() {
		txtNombre.setEnabled(false);
		txtApellidos.setEnabled(false);
		cmbSexo.setEnabled(false);
		txtLimite.setEnabled(false);
		cmbTipo.setEnabled(false);
	}

	public void muestraCliente(Cliente cliente) {
		idSeleccionado = cliente.getCliid();
		txtId.setValor(cliente.getCliid());
		txtNombre.setText(cliente.getClinombre());
		txtApellidos.setText(cliente.getCliApellidos());
		cmbSexo.setSelectedItem(sexoNombre(cliente.getCliSexo()));
		txtLimite.setValorDecimal(cliente.getCliLimiteCredito());

		for (int i = 0; i < cmbTipo.getItemCount(); i++) {
			if (cmbTipo.getItemAt(i).getTipid() == cliente.getTipid()) {
				cmbTipo.setSelectedIndex(i);
				break;
			}
		}

		activaFormulario();
		txtId.setEnabled(false);
		pnlBotones.getBtnNuevo().setEnabled(true);
		pnlBotones.getBtnGuardar().setText("Actualizar");
		pnlBotones.getBtnGuardar().setEnabled(true);
		pnlBotones.getBtnEliminar().setEnabled(true);
		pnlBotones.getBtnLimpiar().setText("Cancelar");
	}

	private void refrescar() {
		try {
			modelo.setRowCount(0);
			clientesPorId.clear();

			for (Cliente cliente : ClienteDAO.consultar("", "", "TODOS", 0)) {
				clientesPorId.put(cliente.getCliid(), cliente);
				modelo.addRow(new Object[] { cliente.getCliid(), cliente.getClinombre(), cliente.getCliApellidos(),
						sexoNombre(cliente.getCliSexo()),
						String.format(Locale.US, "$%,.2f", cliente.getCliLimiteCredito()), cliente.getTipnombre() });
			}
		} catch (Exception ex) {
			Mensajes.mostrarError(this, "No se pudieron cargar los clientes: " + ex.getMessage());
		}
	}

	private void cargarSeleccion() {
		int filaVista = tblClientes.getSelectedRow();
		if (filaVista < 0) {
			return;
		}

		int fila = tblClientes.convertRowIndexToModel(filaVista);
		int id = (int) modelo.getValueAt(fila, 0);
		Cliente cliente = clientesPorId.get(id);
		if (cliente != null) {
			muestraCliente(cliente);
		}
	}

	private String sexoNombre(char codigo) {
		return Character.toUpperCase(codigo) == 'F' ? "Femenino" : "Masculino";
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == btnVolver) {
			new FrmLogin().setVisible(true);
			dispose();
		}
		if (e.getSource() == btnConsulta) {
			new FrmConsultaClientes().setVisible(true);
			dispose();
		}
		if (e.getSource() == pnlBotones.getBtnNuevo()) {
			limpia();
			idSeleccionado = 0;
			activaFormulario();
			txtId.setEnabled(false);

			pnlBotones.getBtnNuevo().setEnabled(false);
			pnlBotones.getBtnGuardar().setText("Guardar");
			pnlBotones.getBtnGuardar().setEnabled(true);
			pnlBotones.getBtnEliminar().setEnabled(false);
			pnlBotones.getBtnLimpiar().setText("Cancelar");
			txtNombre.requestFocus();
		}
		if (e.getSource() == pnlBotones.getBtnGuardar()) {
			try {
				Double limiteValor = txtLimite.getValorDecimal();
				if (limiteValor == null || limiteValor < 0) {
				    throw new Exception("El límite de crédito debe ser un número válido mayor o igual a 0.");
				}
				double cantidad = limiteValor;

				char sexo = ' ';
				if (cmbSexo.getSelectedIndex() == 1) {
					sexo = 'F';
				} else if (cmbSexo.getSelectedIndex() == 2) {
					sexo = 'M';
				}

				Tipo tipoSeleccionado = cmbTipo.getTipoSeleccionado();
				int tipid = (tipoSeleccionado != null) ? tipoSeleccionado.getTipid() : 0;
				String tipnombre = (tipoSeleccionado != null) ? tipoSeleccionado.getTipnombre() : "";

				Cliente cliente = new Cliente(idSeleccionado < 0 ? 0 : idSeleccionado, txtNombre.getText(),
						txtApellidos.getText(), sexo, cantidad, tipid, tipnombre);

				if (cliente.getCliid() == 0) {
					int idGenerado = ClienteDAO.guardar(cliente);
					Mensajes.mostrarInfo(this, "Cliente guardado correctamente con ID: " + idGenerado);
				} else {
					ClienteDAO.actualizar(cliente);
					Mensajes.mostrarInfo(this, "Cliente actualizado correctamente.");
				}

				refrescar();
				estadoInicial();
			} catch (Exception ex) {
				Mensajes.mostrarError(this, ex.getMessage());
			}
		}
		if (e.getSource() == pnlBotones.getBtnEliminar()) {
			if (idSeleccionado <= 0) {
				Mensajes.mostrarAdvertencia(this, "Selecciona primero un cliente para eliminar.");
				return;
			}

			int respuesta = javax.swing.JOptionPane.showConfirmDialog(this,
					"¿Deseas eliminar al cliente con ID " + idSeleccionado + "?", "Confirmar eliminación",
					javax.swing.JOptionPane.YES_NO_OPTION);

			if (respuesta == javax.swing.JOptionPane.YES_OPTION) {
				try {
					ClienteDAO.eliminar(idSeleccionado);
					Mensajes.mostrarInfo(this, "Cliente eliminado correctamente.");
					refrescar();
					estadoInicial();
				} catch (Exception ex) {
					Mensajes.mostrarError(this, "No se pudo eliminar el cliente: " + ex.getMessage());
				}
			}
		}
		if (e.getSource() == pnlBotones.getBtnLimpiar()) {
			estadoInicial();
		}
		if (e.getSource() == pnlBotones.getBtnBuscar()) {
			Integer idBuscado = txtId.getValor();
			if (idBuscado == null) {
				new FrmConsultaClientes().setVisible(true);
				dispose();
				return;
			}

			try {
				Cliente encontrado = ClienteDAO.buscar(idBuscado);
				if (encontrado != null && encontrado.getCliid() > 0) {
					muestraCliente(encontrado);
				} else {
					Mensajes.mostrarAdvertencia(this, "No se encontró un cliente con el ID " + idBuscado + ".");
					txtId.requestFocus();
				}
			} catch (Exception ex) {
				Mensajes.mostrarError(this, "Error al buscar el cliente: " + ex.getMessage());
			}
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
			pnlBotones.getBtnBuscar().doClick();
		}
	}

	@Override
	public void keyReleased(KeyEvent e) {
	}
}