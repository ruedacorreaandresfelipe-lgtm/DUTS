package vista;

import excepciones.DutsException;
import modelo.*;
import persistencia.GestorDatos;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class FrmEventosEstudiante extends JFrame {
    private Estudiante estudiante;
    private GestorDatos gestor;
    private JTextField txtBuscar;
    private JCheckBox chkSoloDuts;
    private DefaultTableModel modelo;
    private JTable tabla;

    public FrmEventosEstudiante(Estudiante estudiante) {
        this.estudiante = estudiante;
        this.gestor = GestorDatos.getInstancia();

        setTitle("DutsPay UTS - Novedades e Eventos Institucionales");
        setSize(820, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        inicializarComponentes();
        cargarTabla();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(EstilosUTS.FONDO_CLARO);

        JLabel lblHeader = new JLabel("NOVEDADES E EVENTOS UTS - OBTÉN DUTS PARTICIPANDO", SwingConstants.CENTER);
        lblHeader.setOpaque(true);
        lblHeader.setBackground(EstilosUTS.ROJO_PRINCIPAL);
        lblHeader.setForeground(Color.WHITE);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblHeader.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        add(lblHeader, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.setBackground(EstilosUTS.FONDO_CLARO);
        centro.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filtros.setBackground(EstilosUTS.FONDO_CLARO);
        filtros.add(new JLabel("Buscar por nombre:"));
        txtBuscar = new JTextField(18);
        JButton btnBuscar = new JButton("Buscar");
        chkSoloDuts = new JCheckBox("Filtrar solo eventos con DUTS");

        btnBuscar.addActionListener(e -> cargarTabla());
        chkSoloDuts.addActionListener(e -> cargarTabla());

        filtros.add(txtBuscar); filtros.add(btnBuscar); filtros.add(chkSoloDuts);
        centro.add(filtros, BorderLayout.NORTH);

        modelo = new DefaultTableModel(new String[]{"Código", "Evento", "Categoría", "Fecha", "DUTS", "Cupos Disp.", "Estado"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        centro.add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        south.setBackground(EstilosUTS.FONDO_CLARO);

        JButton btnInscribir = new JButton("Inscribirme en Evento");
        JButton btnBaja = new JButton("Cancelar Inscripción");
        JButton btnVolver = new JButton("Volver al Panel Principal");

        EstilosUTS.estilizarBoton(btnInscribir, EstilosUTS.ROJO_PRINCIPAL, Color.WHITE);
        EstilosUTS.estilizarBoton(btnBaja, new Color(110, 20, 20), Color.WHITE);
        EstilosUTS.estilizarBoton(btnVolver, new Color(225, 215, 215), EstilosUTS.TEXTO_OSCURO);

        btnInscribir.addActionListener(e -> inscribir());
        btnBaja.addActionListener(e -> baja());
        btnVolver.addActionListener(e -> { new FrmDashboard(estudiante).setVisible(true); dispose(); });

        south.add(btnInscribir); south.add(btnBaja); south.add(btnVolver);
        add(south, BorderLayout.SOUTH);
    }

    private void cargarTabla() {
        int filaSel = tabla.getSelectedRow();
        String codSel = filaSel >= 0 ? modelo.getValueAt(filaSel, 0).toString() : null;
        modelo.setRowCount(0);
        String q = txtBuscar.getText().trim().toLowerCase();
        boolean soloDuts = chkSoloDuts.isSelected();

        for (Novedad n : gestor.getListaNovedades()) {
            if (!q.isEmpty() && !n.getTitulo().toLowerCase().contains(q)) continue;
            if (soloDuts && n.getRecompensaDuts() <= 0) continue;

            boolean inscrito = false;
            for (Inscripcion ins : gestor.getListaInscripciones()) {
                if (ins.getUsuarioEstudiante().equals(estudiante.getUsuario()) && ins.getCodigoNovedad().equals(n.getCodigo())) {
                    inscrito = true;
                    break;
                }
            }
            modelo.addRow(new Object[]{
                n.getCodigo(), n.getTitulo(), n.getCategoria(), n.getFecha(),
                EstilosUTS.duts(n.getRecompensaDuts()), n.getCuposDisponibles() + "/" + n.getCuposTotales(),
                inscrito ? "INSCRITO" : "DISPONIBLE"
            });
        }
        if (codSel != null) {
            for (int i = 0; i < modelo.getRowCount(); i++) {
                if (modelo.getValueAt(i, 0).toString().equals(codSel)) {
                    tabla.setRowSelectionInterval(i, i);
                    break;
                }
            }
        }
    }

    private void inscribir() {
        try {
            int f = tabla.getSelectedRow();
            if (f < 0) throw new DutsException("Seleccione un evento de la tabla.");
            String cod = modelo.getValueAt(f, 0).toString();
            gestor.inscribirEnNovedad(estudiante, cod);
            cargarTabla();
            JOptionPane.showMessageDialog(this, "¡Inscripción confirmada! Recompensa acreditada en tu cuenta.");
        } catch (DutsException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void baja() {
        try {
            int f = tabla.getSelectedRow();
            if (f < 0) throw new DutsException("Seleccione un evento de la tabla.");
            String cod = modelo.getValueAt(f, 0).toString();
            gestor.darseDeBajaNovedad(estudiante, cod);
            cargarTabla();
            JOptionPane.showMessageDialog(this, "Inscripción cancelada correctamente.");
        } catch (DutsException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}
