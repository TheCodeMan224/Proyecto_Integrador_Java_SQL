package diseño;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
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
import javax.swing.table.DefaultTableModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import componentes.PanelBotonesCRUD;
import dao.ClienteDAO;
import dao.TipoDAO;
import entidades.Cliente;
import entidades.Tipo;
import utilerias.Mensajes;
import utilerias.Validaciones;

public class FrmClientes extends JFrame {
    private final JTextField nombre = Estilo.campo();
    private final JTextField apellidos = Estilo.campo();
    private final JTextField limite = Estilo.campo();

    private final JComboBox<String> sexo = new JComboBox<>(
            new String[]{"Selecciona…", "Femenino", "Masculino"});
    private final JComboBox<Tipo> tipo = new JComboBox<>();

    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Nombre", "Apellidos", "Sexo", "Límite de crédito", "Tipo de cliente"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    private final JTable tabla = new JTable(modelo);
    private final Map<Integer, Cliente> clientesPorId = new HashMap<>();
    private int idSeleccionado = -1;

    public FrmClientes() {
        super("Envíos · Clientes");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1120, 760);
        setMinimumSize(new Dimension(930, 650));
        setLocationRelativeTo(null);

        JPanel root = Estilo.pagina();
        setContentPane(root);

        JButton volver = Estilo.boton("←  Acceso", false);
        volver.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new FrmLogin().setVisible(true);
                dispose();
            }
        });

        JButton consulta = Estilo.boton("Ver resultados  →", false);
        consulta.setPreferredSize(new Dimension(132, 32));
        consulta.setFont(new Font("Segoe UI", Font.BOLD, 11));
        consulta.setForeground(Color.BLACK);
        consulta.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirConsulta();
            }
        });

        root.add(Estilo.encabezado("Clientes", null, consulta), BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(0, 18));
        centro.setOpaque(false);
        centro.add(crearFormulario(volver), BorderLayout.NORTH);
        centro.add(crearListado(), BorderLayout.CENTER);
        root.add(centro, BorderLayout.CENTER);

        cargarTipos();
        refrescar();
    }

    private JPanel crearFormulario(JButton volver) {
        JPanel form = Estilo.tarjeta();
        form.setLayout(new BorderLayout(0, 17));

        JPanel formHead = new JPanel(new BorderLayout());
        formHead.setOpaque(false);

        JPanel titulos = new JPanel(new GridLayout(1, 1));
        titulos.setOpaque(false);
        JLabel titulo = new JLabel("Datos del cliente");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titulos.add(titulo);

        formHead.add(titulos, BorderLayout.CENTER);
        formHead.add(volver, BorderLayout.EAST);
        form.add(formHead, BorderLayout.NORTH);

        JPanel campos = new JPanel(new GridLayout(2, 3, 16, 14));
        campos.setOpaque(false);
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
        PanelBotonesCRUD botones = new PanelBotonesCRUD();
        botones.setOpaque(false);
        botones.getBtnNuevo().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                limpiar();
            }
        });
        botones.getBtnGuardar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                guardar();
            }
        });
        botones.getBtnEliminar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminar();
            }
        });
        botones.getBtnLimpiar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                limpiar();
            }
        });
        botones.getBtnBuscar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirConsulta();
            }
        });
        return botones;
    }

    private JPanel crearListado() {
        JPanel listado = Estilo.tarjeta();
        listado.setLayout(new BorderLayout(0, 12));

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);
        JLabel titulo = new JLabel("Clientes registrados");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        encabezado.add(titulo, BorderLayout.WEST);
        listado.add(encabezado, BorderLayout.NORTH);

        Estilo.tabla(tabla);
        tabla.setAutoCreateRowSorter(false);
        tabla.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    cargarSeleccion();
                }
            }
        });

        listado.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return listado;
    }

    private JPanel campo(String titulo, JComponent componente) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setOpaque(false);
        JLabel etiqueta = Estilo.etiqueta(titulo);
        etiqueta.setForeground(Color.BLACK);
        panel.add(etiqueta, BorderLayout.NORTH);

        if (componente instanceof JComboBox) {
            componente.setPreferredSize(new Dimension(220, 38));
        }
        panel.add(componente, BorderLayout.CENTER);
        return panel;
    }

    private void cargarTipos() {
        try {
            tipo.removeAllItems();
            for (Tipo t : TipoDAO.ConsultarTodos()) {
                tipo.addItem(t);
            }
            if (tipo.getItemCount() > 0) {
                tipo.setSelectedIndex(0);
            }
        } catch (Exception ex) {
            Mensajes.mostrarError(this, "No se pudieron cargar los tipos de cliente: " + ex.getMessage());
        }
    }

    private void refrescar() {
        try {
            modelo.setRowCount(0);
            clientesPorId.clear();

            for (Cliente cliente : ClienteDAO.ConsultarGeneral("", "", "TODOS", 0)) {
                clientesPorId.put(cliente.getCliid(), cliente);
                modelo.addRow(new Object[]{
                        cliente.getCliid(),
                        cliente.getClinombre(),
                        cliente.getCliApellidos(),
                        sexoNombre(cliente.getCliSexo()),
                        String.format(Locale.US, "$%,.2f", cliente.getCliLimiteCredito()),
                        cliente.getTipnombre()
                });
            }
        } catch (Exception ex) {
            Mensajes.mostrarError(this, "No se pudieron cargar los clientes: " + ex.getMessage());
        }
    }

    private void guardar() {
        String nombreCliente = nombre.getText().trim();
        String apellidosCliente = apellidos.getText().trim();
        String importe = limite.getText().trim();
        Tipo tipoSeleccionado = (Tipo) tipo.getSelectedItem();

        if (Validaciones.esVacio(nombreCliente)
                || Validaciones.esVacio(apellidosCliente)
                || sexo.getSelectedIndex() == 0
                || tipoSeleccionado == null
                || !Validaciones.esDecimalValido(importe)) {
            Mensajes.mostrarAdvertencia(this, "Completa los campos y escribe un límite de crédito válido.");
            return;
        }

        String sexoCodigo = sexo.getSelectedIndex() == 1 ? "F" : "M";
        if (!Validaciones.esSexoValido(sexoCodigo)) {
            Mensajes.mostrarAdvertencia(this, "Selecciona un sexo válido.");
            return;
        }

        double cantidad = Double.parseDouble(
                importe.replace("$", "").replace(",", "").trim());
        if (!Double.isFinite(cantidad)) {
            Mensajes.mostrarAdvertencia(this, "El límite de crédito debe ser un importe finito.");
            return;
        }

        try {
            Cliente cliente = new Cliente(
                    idSeleccionado < 0 ? 0 : idSeleccionado,
                    nombreCliente,
                    apellidosCliente,
                    sexoCodigo.charAt(0),
                    cantidad,
                    tipoSeleccionado.getTipid(),
                    tipoSeleccionado.getTipnombre());

            ClienteDAO.Guardar(cliente);
            Mensajes.mostrarInfo(this, "Cliente guardado correctamente.");
            refrescar();
            limpiar();
        } catch (Exception ex) {
            Mensajes.mostrarError(this, "No se pudo guardar el cliente: " + ex.getMessage());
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
        if (cliente == null) {
            return;
        }

        idSeleccionado = id;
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
    }

    private void eliminar() {
        if (idSeleccionado < 0) {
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
            limpiar();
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

    private void limpiar() {
        idSeleccionado = -1;
        tabla.clearSelection();
        nombre.setText("");
        apellidos.setText("");
        limite.setText("");
        sexo.setSelectedIndex(0);

        if (tipo.getItemCount() > 0) {
            tipo.setSelectedIndex(0);
        }
    }
}
