package vista;

import modelo.*;
import persistencia.GestorDatos;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;

public class FrmHistorial extends JFrame {
    private Estudiante estudiante;
    private DefaultTableModel modelo;

    public FrmHistorial(Estudiante estudiante) {
        this.estudiante = estudiante;
        setTitle("DutsPay UTS - Historial de Movimientos");
        setSize(760, 460);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        inicializarComponentes();
        cargarHistorial();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(EstilosUTS.FONDO_CLARO);

        JLabel lblHeader = new JLabel("HISTORIAL COMPLETO DE MOVIMIENTOS DUTS", SwingConstants.CENTER);
        lblHeader.setOpaque(true);
        lblHeader.setBackground(EstilosUTS.ROJO_PRINCIPAL);
        lblHeader.setForeground(Color.WHITE);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblHeader.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        add(lblHeader, BorderLayout.NORTH);

        modelo = new DefaultTableModel(new String[]{"ID", "Fecha", "Tipo de Movimiento", "Valor DUTS", "Descripción"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabla = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        add(scroll, BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        south.setBackground(EstilosUTS.FONDO_CLARO);

        JButton btnExportar = new JButton("Exportar Historial a Archivo .TXT");
        EstilosUTS.estilizarBoton(btnExportar, EstilosUTS.ROJO_PRINCIPAL, Color.WHITE);
        btnExportar.addActionListener(e -> {
            try {
                File f = new File("Historial_" + estudiante.getUsuario() + ".txt");
                GestorDatos.getInstancia().exportarHistorialTxt(estudiante, f);
                JOptionPane.showMessageDialog(this, "Historial exportado correctamente en:\n" + f.getAbsolutePath());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al exportar: " + ex.getMessage());
            }
        });

        JButton btnVolver = new JButton("Volver al Panel Principal");
        EstilosUTS.estilizarBoton(btnVolver, new Color(225, 215, 215), EstilosUTS.TEXTO_OSCURO);
        btnVolver.addActionListener(e -> { new FrmDashboard(estudiante).setVisible(true); dispose(); });

        south.add(btnExportar);
        south.add(btnVolver);
        add(south, BorderLayout.SOUTH);
    }

    private void cargarHistorial() {
        modelo.setRowCount(0);
        for (Movimiento m : GestorDatos.getInstancia().getListaMovimientos()) {
            if (m.getUsuarioPropietario().equals(estudiante.getUsuario())) {
                modelo.addRow(new Object[]{m.getIdMovimiento(), m.getFecha(), m.getTipo(), EstilosUTS.duts(m.getValor()), m.getDescripcion()});
            }
        }
    }
}
