package vista;

import modelo.*;
import persistencia.GestorDatos;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class FrmRanking extends JFrame {
    private Persona usuarioActual;
    private DefaultTableModel modelo;

    public FrmRanking(Persona usuarioActual) {
        this.usuarioActual = usuarioActual;
        setTitle("DutsPay UTS - Ranking Top 5 Estudiantes");
        setSize(680, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        inicializarComponentes();
        cargarRanking();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(EstilosUTS.FONDO_CLARO);

        JLabel lblHeader = new JLabel("RANKING TOP 5 ESTUDIANTES CON MÁS DUTS ACUMULADOS", SwingConstants.CENTER);
        lblHeader.setOpaque(true);
        lblHeader.setBackground(EstilosUTS.ROJO_PRINCIPAL);
        lblHeader.setForeground(Color.WHITE);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblHeader.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        add(lblHeader, BorderLayout.NORTH);

        modelo = new DefaultTableModel(new String[]{"Puesto", "Estudiante", "Programa Académico", "Semestre", "Saldo DUTS"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabla = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        add(scroll, BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 12));
        south.setBackground(EstilosUTS.FONDO_CLARO);
        JButton btnVolver = new JButton("Volver al Panel Principal");
        EstilosUTS.estilizarBoton(btnVolver, new Color(225, 215, 215), EstilosUTS.TEXTO_OSCURO);
        btnVolver.addActionListener(e -> { new FrmDashboard(usuarioActual).setVisible(true); dispose(); });
        south.add(btnVolver);
        add(south, BorderLayout.SOUTH);
    }

    private void cargarRanking() {
        modelo.setRowCount(0);
        List<Estudiante> top = GestorDatos.getInstancia().obtenerTop5Estudiantes();
        int puesto = 1;
        for (Estudiante e : top) {
            modelo.addRow(new Object[]{"#" + puesto++, e.getNombre(), e.getCarrera(), e.getSemestre(), EstilosUTS.duts(e.getCuenta().getSaldoActual())});
        }
    }
}
