package diseño;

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
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import dao.ClienteDAO;
import dao.TipoDAO;
import utilerias.Mensajes;
import entidades.Cliente;
import entidades.Tipo;

public class FrmConsultaClientes extends JFrame {
    private final JTextField nombre = Estilo.campo();
    private final JTextField apellidos = Estilo.campo();
    private final JComboBox<String> sexo = new JComboBox<>(
            new String[]{"", "Femenino", "Masculino"});
    private final JComboBox<Object> tipo = new JComboBox<>();

    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Nombre", "Apellidos", "Sexo", "Límite de crédito", "Tipo de cliente"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    private final JTable tabla = new JTable(modelo);
    public FrmConsultaClientes() {
        super("Envíos · Consulta de clientes");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1080, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        JPanel root = Estilo.pagina();
        setContentPane(root);

        JButton volver = Estilo.boton("←  Clientes", false);
        volver.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new FrmClientes().setVisible(true);
                dispose();
            }
        });
        root.add(Estilo.encabezado("Consulta de clientes", null, volver), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(crearFiltros(), BorderLayout.NORTH);
        body.add(crearResultados(), BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);

        cargarTipos();
        buscar();
    }

    private JPanel crearFiltros() {
        JPanel filtro = Estilo.tarjeta();
        filtro.setLayout(new BorderLayout(12, 12));

        JPanel campos = new JPanel(new GridLayout(1, 4, 12, 0));
        campos.setOpaque(false);
        campos.add(campo("Nombre", nombre));
        campos.add(campo("Apellidos", apellidos));
        campos.add(campo("Tipo de cliente", tipo));
        campos.add(campo("Sexo", sexo));
        filtro.add(campos, BorderLayout.CENTER);

        JButton limpiar = Estilo.boton("Limpiar filtros", false);
        limpiar.setPreferredSize(new Dimension(148, 38));
        JButton buscar = Estilo.boton("Buscar", true);
        limpiar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                nombre.setText("");
                apellidos.setText("");
                sexo.setSelectedIndex(0);
                if (tipo.getItemCount() > 0) {
                    tipo.setSelectedIndex(0);
                }
                buscar();
            }
        });
        buscar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                buscar();
            }
        });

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

    private void cargarTipos() {
        try {
            tipo.removeAllItems();
            tipo.addItem("");
            for (Tipo tipoCliente : TipoDAO.ConsultarTodos()) {
                tipo.addItem(tipoCliente);
            }
            tipo.setSelectedIndex(0);
        } catch (Exception ex) {
            Mensajes.mostrarError(this, "No se pudieron cargar los tipos: " + ex.getMessage());
        }
    }

    private void buscar() {
        String sexoCodigo = "TODOS";
        if (sexo.getSelectedIndex() == 1) {
            sexoCodigo = "F";
        } else if (sexo.getSelectedIndex() == 2) {
            sexoCodigo = "M";
        }

        Object tipoSeleccionado = tipo.getSelectedItem();
        int tipoId = tipoSeleccionado instanceof Tipo
                ? ((Tipo) tipoSeleccionado).getTipid()
                : 0;

        try {
            modelo.setRowCount(0);
            for (Cliente cliente : ClienteDAO.ConsultarGeneral(
                    nombre.getText().trim(),
                    apellidos.getText().trim(),
                    sexoCodigo,
                    tipoId)) {
                String sexoTexto = Character.toUpperCase(cliente.getCliSexo()) == 'F'
                        ? "Femenino"
                        : "Masculino";

                modelo.addRow(new Object[]{
                        cliente.getCliid(),
                        cliente.getClinombre(),
                        cliente.getCliApellidos(),
                        sexoTexto,
                        String.format(Locale.US, "$%,.2f", cliente.getCliLimiteCredito()),
                        cliente.getTipnombre()
                });
            }
        } catch (Exception ex) {
            Mensajes.mostrarError(this, "No se pudo realizar la consulta: " + ex.getMessage());
        }
    }
}
