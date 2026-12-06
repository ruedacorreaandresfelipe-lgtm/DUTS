package vista;

import excepciones.DutsException;
import modelo.Persona;
import persistencia.GestorDatos;
import javax.swing.*;
import java.awt.*;

public class FrmLogin extends JFrame {
    private JTextField txtUsuario;
    private JPasswordField txtClave;

    public FrmLogin() {
        setTitle("DutsPay UTS - Iniciar Sesión");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setBackground(EstilosUTS.FONDO_CLARO);

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setBackground(EstilosUTS.ROJO_PRINCIPAL);
        header.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitulo = new JLabel("ACCESO A DUTSPAY - UTS", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Ingrese sus credenciales institucionales", SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(255, 220, 220));

        header.add(lblTitulo);
        header.add(lblSub);
        panelPrincipal.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(EstilosUTS.FONDO_CLARO);
        form.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Usuario:"), gbc);

        txtUsuario = new JTextField(16);
        gbc.gridx = 1;
        form.add(txtUsuario, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Contraseña:"), gbc);

        txtClave = new JPasswordField(16);
        gbc.gridx = 1;
        form.add(txtClave, gbc);

        JLabel lblHint = new JLabel("<html><small>Demo Estudiante: <b>andres / 1234</b> | Admin: <b>admin / 1234</b></small></html>");
        lblHint.setForeground(Color.DARK_GRAY);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        form.add(lblHint, gbc);

        panelPrincipal.add(form, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 15));
        panelBotones.setBackground(EstilosUTS.FONDO_CLARO);

        JButton btnIngresar = new JButton("Ingresar");
        EstilosUTS.estilizarBoton(btnIngresar, EstilosUTS.ROJO_PRINCIPAL, Color.WHITE);

        JButton btnRegistro = new JButton("Registrarse");
        EstilosUTS.estilizarBoton(btnRegistro, EstilosUTS.ROJO_SUAVE, Color.WHITE);

        JButton btnMenu = new JButton("Menú Inicial");
        EstilosUTS.estilizarBoton(btnMenu, new Color(225, 215, 215), EstilosUTS.TEXTO_OSCURO);

        btnIngresar.addActionListener(e -> ingresar());
        btnRegistro.addActionListener(e -> {
            new FrmRegistro().setVisible(true);
            dispose();
        });
        btnMenu.addActionListener(e -> {
            new FrmMenuInicial().setVisible(true);
            dispose();
        });

        panelBotones.add(btnIngresar);
        panelBotones.add(btnRegistro);
        panelBotones.add(btnMenu);
        panelPrincipal.add(panelBotones, BorderLayout.SOUTH);

        add(panelPrincipal);
    }

    private void ingresar() {
        try {
            String usuario = txtUsuario.getText();
            String clave = new String(txtClave.getPassword());
            Persona p = GestorDatos.getInstancia().iniciarSesion(usuario, clave);
            new FrmDashboard(p).setVisible(true);
            dispose();
        } catch (DutsException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de Acceso", JOptionPane.ERROR_MESSAGE);
        }
    }
}
