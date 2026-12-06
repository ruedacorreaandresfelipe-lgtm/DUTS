package vista;

import excepciones.DutsException;
import persistencia.GestorDatos;
import javax.swing.*;
import java.awt.*;

public class FrmRegistro extends JFrame {
    private JTextField txtDoc, txtNombre, txtUsuario, txtCorreo;
    private JPasswordField txtClave;
    private JComboBox<String> cmbCarrera;
    private JSpinner spnSemestre;

    public FrmRegistro() {
        setTitle("DutsPay UTS - Registro de Estudiante");
        setSize(570, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        JPanel principal = new JPanel(new BorderLayout());
        principal.setBackground(EstilosUTS.FONDO_CLARO);

        JLabel lblHeader = new JLabel("REGISTRO DE NUEVO ESTUDIANTE UTS", SwingConstants.CENTER);
        lblHeader.setOpaque(true);
        lblHeader.setBackground(EstilosUTS.ROJO_PRINCIPAL);
        lblHeader.setForeground(Color.WHITE);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblHeader.setBorder(BorderFactory.createEmptyBorder(14, 10, 14, 10));
        principal.add(lblHeader, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(7, 2, 10, 10));
        form.setBackground(EstilosUTS.FONDO_CLARO);
        form.setBorder(BorderFactory.createEmptyBorder(20, 25, 10, 25));

        txtDoc = new JTextField();
        txtNombre = new JTextField();
        txtUsuario = new JTextField();
        txtClave = new JPasswordField();
        txtCorreo = new JTextField();

        String[] carreras = {
            "Tecnología en Sistemas Informáticos",
            "Ingeniería de Sistemas",
            "Tecnología en Gestión Empresarial",
            "Contaduría Pública",
            "Ingeniería Electrónica"
        };
        cmbCarrera = new JComboBox<>(carreras);
        spnSemestre = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));

        form.add(new JLabel("Documento de Identidad:")); form.add(txtDoc);
        form.add(new JLabel("Nombre Completo:")); form.add(txtNombre);
        form.add(new JLabel("Nombre de Usuario:")); form.add(txtUsuario);
        form.add(new JLabel("Contraseña:")); form.add(txtClave);
        form.add(new JLabel("Correo Institucional:")); form.add(txtCorreo);
        form.add(new JLabel("Programa Académico:")); form.add(cmbCarrera);
        form.add(new JLabel("Semestre Actual (1-10):")); form.add(spnSemestre);

        principal.add(form, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 15));
        botones.setBackground(EstilosUTS.FONDO_CLARO);

        JButton btnGuardar = new JButton("Crear Cuenta");
        EstilosUTS.estilizarBoton(btnGuardar, EstilosUTS.ROJO_PRINCIPAL, Color.WHITE);

        JButton btnLogin = new JButton("Ir a Login");
        EstilosUTS.estilizarBoton(btnLogin, EstilosUTS.ROJO_SUAVE, Color.WHITE);

        JButton btnMenu = new JButton("Menú Inicial");
        EstilosUTS.estilizarBoton(btnMenu, new Color(225, 215, 215), EstilosUTS.TEXTO_OSCURO);

        btnGuardar.addActionListener(e -> registrar());
        btnLogin.addActionListener(e -> {
            new FrmLogin().setVisible(true);
            dispose();
        });
        btnMenu.addActionListener(e -> {
            new FrmMenuInicial().setVisible(true);
            dispose();
        });

        botones.add(btnGuardar);
        botones.add(btnLogin);
        botones.add(btnMenu);
        principal.add(botones, BorderLayout.SOUTH);

        add(principal);
    }

    private void registrar() {
        try {
            String doc = txtDoc.getText().trim();
            String nombre = txtNombre.getText().trim();
            String usuario = txtUsuario.getText().trim();
            String clave = new String(txtClave.getPassword()).trim();
            String correo = txtCorreo.getText().trim();
            String carrera = (String) cmbCarrera.getSelectedItem();
            int semestre = (int) spnSemestre.getValue();

            GestorDatos.getInstancia().registrarEstudiante(doc, nombre, usuario, clave, correo, carrera, semestre);
            JOptionPane.showMessageDialog(this, "¡Registro exitoso! Recibiste 1.000 DUTS de bienvenida.");
            new FrmLogin().setVisible(true);
            dispose();
        } catch (DutsException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        }
    }
}
