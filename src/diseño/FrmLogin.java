package diseño;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import conexion.ConexionBD;
import utilerias.Mensajes;

public class FrmLogin extends JFrame {
    private final JTextField servidor = Estilo.campo();
    private final JTextField base = Estilo.campo();
    private final JTextField usuario = Estilo.campo();
    private final JPasswordField contrasena = Estilo.clave();

    public FrmLogin() {
        super("Envíos | Clientes");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(880, 680);
        setMinimumSize(new Dimension(760, 600));
        setLocationRelativeTo(null);

        JPanel principal = new JPanel(new BorderLayout());
        setContentPane(principal);
        principal.add(crearPanelAcceso(), BorderLayout.CENTER);
    }

    private JPanel crearPanelAcceso() {
        JPanel zona = new JPanel(new java.awt.GridBagLayout());
        zona.setBackground(Estilo.FONDO);
        zona.setBorder(new EmptyBorder(28, 36, 28, 36));

        JPanel tarjeta = Estilo.tarjeta();
        tarjeta.setLayout(new BorderLayout(0, 26));
        tarjeta.setBorder(new EmptyBorder(42, 46, 38, 46));

        JPanel encabezado = new JPanel(new GridLayout(1, 1));
        encabezado.setOpaque(false);
        encabezado.add(Estilo.titulo("Iniciar sesión"));
        tarjeta.add(encabezado, BorderLayout.NORTH);

        JPanel campos = new JPanel(new GridLayout(4, 1, 0, 14));
        campos.setOpaque(false);
        campos.add(campo("Servidor", servidor, "Nombre o dirección del servidor"));
        campos.add(campo("Base de datos", base, "Nombre de la base de datos"));
        campos.add(campo("Usuario", usuario, "Usuario de SQL Server"));
        campos.add(campo("Contraseña", contrasena, "Contraseña de SQL Server"));
        tarjeta.add(campos, BorderLayout.CENTER);

        JPanel botones = new JPanel(new GridLayout(1, 1));
        botones.setOpaque(false);

        JButton conectar = Estilo.boton("Conectar", true);
        conectar.setPreferredSize(new Dimension(180, 44));
        conectar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                conectar();
            }
        });
        botones.add(conectar);
        tarjeta.add(botones, BorderLayout.SOUTH);

        zona.add(tarjeta);
        return zona;
    }

    private JPanel campo(String titulo, JTextField campo, String ayuda) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setOpaque(false);
        panel.add(Estilo.etiqueta(titulo), BorderLayout.NORTH);
        campo.setToolTipText(ayuda);
        campo.setPreferredSize(new Dimension(320, 44));
        panel.add(campo, BorderLayout.CENTER);
        return panel;
    }

    private void conectar() {
        if (servidor.getText().isBlank()
                || base.getText().isBlank()
                || usuario.getText().isBlank()
                || contrasena.getPassword().length == 0) {
            Mensajes.mostrarAdvertencia(this,
                    "Completa servidor, base de datos, usuario y contraseña.");
            return;
        }

        try (Connection conexion = ConexionBD.Conectar(
                servidor.getText().trim(),
                base.getText().trim(),
                usuario.getText().trim(),
                new String(contrasena.getPassword()))) {
            Mensajes.mostrarInfo(this, "Conexión validada.");
            new FrmClientes().setVisible(true);
            dispose();
        } catch (Exception ex) {
            Mensajes.mostrarError(this,
                    "No se pudo conectar o validar los permisos: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        Estilo.preparar();
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new FrmLogin().setVisible(true);
            }
        });
    }
}
