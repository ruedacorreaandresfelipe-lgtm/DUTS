package vista;

import javax.swing.*;
import java.awt.*;

public class FrmMenuInicial extends JFrame {

    public FrmMenuInicial() {
        setTitle("DutsPay UTS - Menú Inicial");
        setSize(520, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        JPanel principal = new JPanel(new BorderLayout());
        principal.setBackground(EstilosUTS.FONDO_CLARO);

        JPanel header = new JPanel(new GridLayout(3, 1, 4, 4));
        header.setBackground(EstilosUTS.ROJO_PRINCIPAL);
        header.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblUni = new JLabel("UNIDADES TECNOLÓGICAS DE SANTANDER", SwingConstants.CENTER);
        lblUni.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUni.setForeground(new Color(255, 220, 220));

        JLabel lblTitulo = new JLabel("DUTSPAY", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Plataforma Financiera Digital | Meta de Graduación: 70.000 DUTS", SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(Color.WHITE);

        header.add(lblUni);
        header.add(lblTitulo);
        header.add(lblSub);
        principal.add(header, BorderLayout.NORTH);

        JPanel centro = new JPanel(new GridLayout(3, 1, 12, 12));
        centro.setBackground(EstilosUTS.FONDO_CLARO);
        centro.setBorder(BorderFactory.createEmptyBorder(25, 70, 25, 70));

        JButton btnLogin = new JButton("Iniciar Sesión");
        EstilosUTS.estilizarBoton(btnLogin, EstilosUTS.ROJO_PRINCIPAL, Color.WHITE);

        JButton btnRegistro = new JButton("Registrar Nuevo Estudiante");
        EstilosUTS.estilizarBoton(btnRegistro, EstilosUTS.ROJO_SUAVE, Color.WHITE);

        JButton btnSalir = new JButton("Salir del Sistema");
        EstilosUTS.estilizarBoton(btnSalir, new Color(225, 215, 215), EstilosUTS.TEXTO_OSCURO);

        btnLogin.addActionListener(e -> {
            new FrmLogin().setVisible(true);
            dispose();
        });

        btnRegistro.addActionListener(e -> {
            new FrmRegistro().setVisible(true);
            dispose();
        });

        btnSalir.addActionListener(e -> System.exit(0));

        centro.add(btnLogin);
        centro.add(btnRegistro);
        centro.add(btnSalir);
        principal.add(centro, BorderLayout.CENTER);

        JLabel lblFooter = new JLabel("Proyecto POO 2026 - Lo hacemos posible!", SwingConstants.CENTER);
        lblFooter.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblFooter.setForeground(Color.DARK_GRAY);
        lblFooter.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        principal.add(lblFooter, BorderLayout.SOUTH);

        add(principal);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmMenuInicial().setVisible(true));
    }
}
