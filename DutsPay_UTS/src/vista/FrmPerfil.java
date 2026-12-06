package vista;

import modelo.*;
import persistencia.GestorDatos;
import javax.swing.*;
import java.awt.*;

public class FrmPerfil extends JFrame {
    private Persona usuarioActual;

    public FrmPerfil(Persona usuarioActual) {
        this.usuarioActual = usuarioActual;
        setTitle("DutsPay UTS - Perfil del Usuario");
        setSize(520, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(EstilosUTS.FONDO_CLARO);

        JLabel lblHeader = new JLabel("PERFIL DE USUARIO Y SEGURIDAD", SwingConstants.CENTER);
        lblHeader.setOpaque(true);
        lblHeader.setBackground(EstilosUTS.ROJO_PRINCIPAL);
        lblHeader.setForeground(Color.WHITE);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblHeader.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        add(lblHeader, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(10, 10));
        centro.setBackground(EstilosUTS.FONDO_CLARO);
        centro.setBorder(BorderFactory.createEmptyBorder(15, 25, 10, 25));

        JPanel datos = new JPanel(new GridLayout(6, 2, 8, 8));
        datos.setBackground(Color.WHITE);
        datos.setBorder(BorderFactory.createTitledBorder("Datos Institucionales"));

        datos.add(new JLabel(" Documento:")); datos.add(new JLabel(usuarioActual.getDocumento()));
        datos.add(new JLabel(" Nombre:")); datos.add(new JLabel(usuarioActual.getNombre()));
        datos.add(new JLabel(" Usuario:")); datos.add(new JLabel(usuarioActual.getUsuario()));
        datos.add(new JLabel(" Correo:")); datos.add(new JLabel(usuarioActual.getCorreo()));
        datos.add(new JLabel(" Rol:")); datos.add(new JLabel(usuarioActual.obtenerRol()));

        if (usuarioActual instanceof Estudiante) {
            Estudiante e = (Estudiante) usuarioActual;
            datos.add(new JLabel(" Programa / Semestre:"));
            datos.add(new JLabel(e.getCarrera() + " (" + e.getSemestre() + "°)"));
        } else {
            datos.add(new JLabel(" Dependencia:"));
            datos.add(new JLabel(((Administrador) usuarioActual).getDependencia()));
        }

        centro.add(datos, BorderLayout.NORTH);

        JPanel seg = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        seg.setBackground(EstilosUTS.FONDO_CLARO);
        seg.setBorder(BorderFactory.createTitledBorder("Cambiar Contraseña"));
        JPasswordField txtNueva = new JPasswordField(14);
        JButton btnCambiar = new JButton("Guardar Nueva Clave");
        EstilosUTS.estilizarBoton(btnCambiar, EstilosUTS.ROJO_PRINCIPAL, Color.WHITE);

        btnCambiar.addActionListener(e -> {
            String nueva = new String(txtNueva.getPassword()).trim();
            if (nueva.length() < 4) {
                JOptionPane.showMessageDialog(this, "La contraseña debe tener al menos 4 caracteres.");
                return;
            }
            usuarioActual.setClave(nueva);
            GestorDatos.getInstancia().guardarTodo();
            txtNueva.setText("");
            JOptionPane.showMessageDialog(this, "Contraseña actualizada exitosamente.");
        });

        seg.add(new JLabel("Nueva Contraseña:"));
        seg.add(txtNueva);
        seg.add(btnCambiar);
        centro.add(seg, BorderLayout.CENTER);

        add(centro, BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        south.setBackground(EstilosUTS.FONDO_CLARO);
        JButton btnVolver = new JButton("Volver al Panel Principal");
        EstilosUTS.estilizarBoton(btnVolver, new Color(225, 215, 215), EstilosUTS.TEXTO_OSCURO);
        btnVolver.addActionListener(e -> { new FrmDashboard(usuarioActual).setVisible(true); dispose(); });
        south.add(btnVolver);
        add(south, BorderLayout.SOUTH);
    }
}
