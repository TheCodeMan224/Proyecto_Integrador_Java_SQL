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

//Pantalla de captura de clientes: permite buscar, guardar, actualizar y eliminar,
//y muestra los clientes en una tabla.
public class FrmClientes extends JFrame implements ActionListener, KeyListener, ListSelectionListener {
	private static final long serialVersionUID = 1L;

	private JTextFieldNumerico txtId;
	private JTextFieldValidado txtNombre, txtApellidos;
	private JTextFieldNumerico txtLimite;
	private JComboBox<String> cmbSexo;
	private ComboTipoCliente cmbTipo;
	private PanelBotonesCRUD pnlBotones;

	// Botones de navegación, título y paneles para ordenar la pantalla
	private JButton btnVolver, btnConsulta;
	private JLabel lblTitulo;
	private JPanel jpPrincipal, jpSuperior, jpNavegacion, jpCentro, jpFormulario, jpCampos, jpListado;

	// Modelo y tabla donde se muestran los clientes
	private DefaultTableModel modelo;
	private JTable tblClientes;
	private final Map<Integer, Cliente> clientesPorId = new HashMap<>(); // guardamos clientes por ID para cargarlos rápido al dar clic en la tabla
	private int idSeleccionado = -1; // -1 significa que no hay ninguno seleccionado

	// Constructor: configura la ventana
	public FrmClientes() {
		super("Envíos | Clientes");
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(960, 640);
		setMinimumSize(new Dimension(840, 560));
		setLocationRelativeTo(null);

		// Ponemos el ícono de la app si encuentra la imagen en recursos
		URL urlIcono = getClass().getResource("/recursos/icono_p.png");
		if (urlIcono != null) {
			setIconImage(new ImageIcon(urlIcono).getImage());
		}

		initComponents(); // arma toda la pantalla
		refrescar(); // llena la tabla con lo que hay en la BD
		estadoInicial(); // bloquea campos y deja listo para buscar o dar de alta
	}

	private void initComponents() {
		jpPrincipal = new JPanel(new BorderLayout(10, 12));
		jpPrincipal.setBorder(new EmptyBorder(14, 18, 14, 18));
		setContentPane(jpPrincipal);

		// Barra de arriba con título y botones para cambiar de ventana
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

		// Parte central: arriba van las cajas y abajo la tabla
		jpCentro = new JPanel(new BorderLayout(0, 12));

		jpFormulario = new JPanel(new BorderLayout(0, 10));
		jpFormulario.setBorder(BorderFactory.createTitledBorder("Datos del cliente"));

		// Campo ID: numérico y con Enter dispara la búsqueda
		txtId = new JTextFieldNumerico(10);
		txtId.setToolTipText("Captura un ID y presiona Enter para buscar");
		txtId.addKeyListener(this);

		// Nombre obligatorio, en mayúsculas y solo letras
		txtNombre = new JTextFieldValidado(50);
		txtNombre.setObligatorio(true);
		txtNombre.setMayusculas(true);
		txtNombre.setSoloLetras(true);
		txtNombre.addKeyListener(this); // con Enter guarda si el botón está activo

		// Apellidos obligatorio, en mayúsculas y solo letras
		txtApellidos = new JTextFieldValidado(50);
		txtApellidos.setObligatorio(true);
		txtApellidos.setMayusculas(true);
		txtApellidos.setSoloLetras(true);
		txtApellidos.addKeyListener(this);

		cmbSexo = new JComboBox<>(new String[] { "Selecciona…", "Femenino", "Masculino" });

		// Límite de crédito numérico con decimales y obligatorio al guardar
		txtLimite = new JTextFieldNumerico(12);
		txtLimite.setPermitirDecimales(true);
		txtLimite.setObligatorio(true);
		txtLimite.addKeyListener(this);

		cmbTipo = new ComboTipoCliente();

		// Cuadrícula de 2x3 para acomodar los campos del cliente
		jpCampos = new JPanel(new GridLayout(2, 3, 14, 10));
		jpCampos.setBorder(new EmptyBorder(6, 10, 4, 10));
		jpCampos.add(crearCampo("ID Cliente:", txtId));
		jpCampos.add(crearCampo("Nombre:", txtNombre));
		jpCampos.add(crearCampo("Apellidos:", txtApellidos));
		jpCampos.add(crearCampo("Sexo:", cmbSexo));
		jpCampos.add(crearCampo("Límite de crédito:", txtLimite));
		jpCampos.add(crearCampo("Tipo de cliente:", cmbTipo));
		jpFormulario.add(jpCampos, BorderLayout.CENTER);

		// Conectamos todos los botones del CRUD a este mismo frame
		pnlBotones = new PanelBotonesCRUD();
		pnlBotones.getBtnNuevo().addActionListener(this);
		pnlBotones.getBtnGuardar().addActionListener(this);
		pnlBotones.getBtnEliminar().addActionListener(this);
		pnlBotones.getBtnLimpiar().addActionListener(this);
		pnlBotones.getBtnBuscar().addActionListener(this);
		jpFormulario.add(pnlBotones, BorderLayout.SOUTH);

		jpCentro.add(jpFormulario, BorderLayout.NORTH);

		// Tabla de clientes (solo consulta, no se edita directo en la celda)
		jpListado = new JPanel(new BorderLayout());
		jpListado.setBorder(BorderFactory.createTitledBorder("Clientes registrados"));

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

	// Junta etiqueta y caja de texto en un panelito para no repetir tanto código
	private JPanel crearCampo(String etiqueta, JComponent componente) {
		JPanel jpCampo = new JPanel(new BorderLayout(0, 4));
		jpCampo.add(new JLabel(etiqueta), BorderLayout.NORTH);
		componente.setPreferredSize(new Dimension(180, 28));
		jpCampo.add(componente, BorderLayout.CENTER);
		return jpCampo;
	}

	// Limpia cajas, quita bordes de colores y deselecciona la tabla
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

		// Regresamos el combo al primer elemento por defecto
		if (cmbTipo.getItemCount() > 0) {
			cmbTipo.setSelectedIndex(0);
		}
	}

	// Deja todo limpio y bloqueado como al abrir la ventana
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

	// Habilita los campos para escribir un cliente nuevo o editar uno existente
	public void activaFormulario() {
		txtNombre.setEnabled(true);
		txtApellidos.setEnabled(true);
		cmbSexo.setEnabled(true);
		txtLimite.setEnabled(true);
		cmbTipo.setEnabled(true);
	}

	// Bloquea los campos mientras no se pulse Nuevo o se cargue un registro
	public void soloLectura() {
		txtNombre.setEnabled(false);
		txtApellidos.setEnabled(false);
		cmbSexo.setEnabled(false);
		txtLimite.setEnabled(false);
		cmbTipo.setEnabled(false);
	}

	// Carga los datos de un cliente en las cajas para poder editarlo o borrarlo
	public void muestraCliente(Cliente cliente) {
		idSeleccionado = cliente.getCliid();
		txtId.setValor(cliente.getCliid());
		txtNombre.setText(cliente.getClinombre());
		txtApellidos.setText(cliente.getCliApellidos());
		cmbSexo.setSelectedItem(sexoNombre(cliente.getCliSexo()));
		txtLimite.setValorDecimal(cliente.getCliLimiteCredito());

		// Busca en el combo el tipo de cliente que corresponde al registro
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

	// Vuelve a consultar los clientes para tener la tabla al día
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

	// Toma el renglón clickeado en la tabla y carga ese cliente en el formulario
	private void cargarSeleccion() {
		int filaVista = tblClientes.getSelectedRow();
		if (filaVista < 0) {
			return;
		}

		// Convertimos el índice de la vista al modelo por si ordenaron la tabla
		int fila = tblClientes.convertRowIndexToModel(filaVista);
		int id = (int) modelo.getValueAt(fila, 0);
		Cliente cliente = clientesPorId.get(id);
		if (cliente != null) {
			muestraCliente(cliente);
		}
	}

	// Convierte la letra del sexo ('F'/'M') a texto legible para mostrarlo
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
			idSeleccionado = 0; // 0 indica que es un registro nuevo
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
				// Con true al guardar pinta en amarillo los obligatorios que estén vacíos
				boolean nombreOk = txtNombre.validarCampo(true);
				boolean apellidosOk = txtApellidos.validarCampo(true);
				boolean limiteOk = txtLimite.validarCampo(true);
				if (!nombreOk || !apellidosOk || !limiteOk) {
					throw new Exception("Revisa los campos obligatorios marcados en amarillo.");
				}

				// Revisamos que el límite de crédito sea válido y no negativo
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

				// Si el ID es 0 insertamos uno nuevo; si ya existe, actualizamos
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
			// Si no escriben ID, los manda a la pantalla de consulta avanzada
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

	// Atajos con Enter: en ID busca, y en los campos del formulario guarda si está habilitado
	@Override
	public void keyPressed(KeyEvent e) {
		if (e.getKeyCode() == KeyEvent.VK_ENTER) {
			if (e.getSource() == txtId) {
				pnlBotones.getBtnBuscar().doClick();
			} else if ((e.getSource() == txtNombre || e.getSource() == txtApellidos || e.getSource() == txtLimite)
					&& pnlBotones.getBtnGuardar().isEnabled()) {
				pnlBotones.getBtnGuardar().doClick();
			}
		}
	}

	@Override
	public void keyReleased(KeyEvent e) {
	}
}