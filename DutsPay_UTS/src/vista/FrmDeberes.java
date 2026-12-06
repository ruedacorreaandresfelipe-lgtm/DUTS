package vista;

import modelo.Persona;
import javax.swing.*;
import java.awt.*;

public class FrmDeberes extends JFrame {
    private Persona usuarioActual;

    public FrmDeberes(Persona usuarioActual) {
        this.usuarioActual = usuarioActual;
        setTitle("DutsPay UTS - Deberes de Sociedad");
        setSize(620, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(EstilosUTS.FONDO_CLARO);

        JLabel lblHeader = new JLabel("DEBERES DE SOCIEDAD Y COMPROMISO INSTITUCIONAL", SwingConstants.CENTER);
        lblHeader.setOpaque(true);
        lblHeader.setBackground(EstilosUTS.ROJO_PRINCIPAL);
        lblHeader.setForeground(Color.WHITE);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblHeader.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        add(lblHeader, BorderLayout.NORTH);

        JTextArea area = new JTextArea(
            "NORMAS Y DEBERES DE SOCIEDAD - COMUNIDAD DUTSPAY UTS\n" +
            "====================================================================\n\n" +
            "1. Participación Activa: El estudiante debe asistir y participar de forma honesta en\n" +
            "   las actividades académicas, científicas y empresariales organizadas por las UTS.\n\n" +
            "2. Uso Ético de la Moneda DUTS: Los DUTS son una moneda académica institucional.\n" +
            "   Queda prohibida su comercialización externa o transferencia fraudulenta.\n\n" +
            "3. Responsabilidad con los Cupos: Al inscribirse en un evento UTS, el estudiante se\n" +
            "   compromete a asistir. En caso contrario, debe darse de baja oportunamente.\n\n" +
            "4. Meta de Graduación (70.000 DUTS): Acumular los 70.000 DUTS acredita el\n" +
            "   cumplimiento de los requisitos de proyección social y bienestar estudiantil."
        );
        area.setEditable(false);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        area.setBackground(Color.WHITE);
        area.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        add(scroll, BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        south.setBackground(EstilosUTS.FONDO_CLARO);
        JButton btnVolver = new JButton("Volver al Panel Principal");
        EstilosUTS.estilizarBoton(btnVolver, new Color(225, 215, 215), EstilosUTS.TEXTO_OSCURO);
        btnVolver.addActionListener(e -> { new FrmDashboard(usuarioActual).setVisible(true); dispose(); });
        south.add(btnVolver);
        add(south, BorderLayout.SOUTH);
    }
}
