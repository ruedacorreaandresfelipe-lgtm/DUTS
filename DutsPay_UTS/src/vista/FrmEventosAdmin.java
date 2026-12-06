package vista;

import excepciones.DutsException;
import modelo.*;
import persistencia.GestorDatos;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class FrmEventosAdmin extends JFrame {
    private Administrador admin;
    private GestorDatos gestor;
    private JTextField txtCod, txtTit, txtCat, txtFecha, txtDuts, txtCupos;
    private DefaultTableModel modelo;
    private JTable tabla;

    public FrmEventosAdmin(Administrador admin) {
        this.admin = admin;
        this.gestor = GestorDatos.getInstancia();

        setTitle("DutsPay UTS - Gestión CRUD de Eventos Institucionales");
        setSize(840, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        inicializarComponentes();
        cargarTabla();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(EstilosUTS.FONDO_CLARO);

        JLabel lblHeader = new JLabel("ADMINISTRACIÓN CRUD DE NOVEDADES Y EVENTOS UTS", SwingConstants.CENTER);
        lblHeader.setOpaque(true);
        lblHeader.setBackground(EstilosUTS.ROJO_PRINCIPAL);
        lblHeader.setForeground(Color.WHITE);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblHeader.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        add(lblHeader, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(3, 4, 10, 8));
        form.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        form.setBackground(EstilosUTS.FONDO_CLARO);

        txtCod = new JTextField(); txtTit = new JTextField(); txtCat = new JTextField();
        txtFecha = new JTextField("2026-12-05"); txtDuts = new JTextField(); txtCupos = new JTextField();

        form.add(new JLabel("Código Evento:")); form.add(txtCod);
        form.add(new JLabel("Nombre Evento:")); form.add(txtTit);
        form.add(new JLabel("Categoría:")); form.add(txtCat);
        form.add(new JLabel("Fecha (AAAA-MM-DD):")); form.add(txtFecha);
        form.add(new JLabel("Recompensa DUTS:")); form.add(txtDuts);
        form.add(new JLabel("Cupos Totales:")); form.add(txtCupos);

        modelo = new DefaultTableModel(new String[]{"Código", "Evento", "Categoría", "Fecha", "DUTS", "Cupos Tot.", "Cupos Disp."}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            int f = tabla.getSelectedRow();
            if (f >= 0) {
                txtCod.setText(modelo.getValueAt(f, 0).toString());
                txtTit.setText(modelo.getValueAt(f, 1).toString());
                txtCat.setText(modelo.getValueAt(f, 2).toString());
                txtFecha.setText(modelo.getValueAt(f, 3).toString());
                txtDuts.setText(modelo.getValueAt(f, 4).toString());
                txtCupos.setText(modelo.getValueAt(f, 5).toString());
            }
        });

        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.setBackground(EstilosUTS.FONDO_CLARO);
        centro.add(form, BorderLayout.NORTH);
        centro.add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        south.setBackground(EstilosUTS.FONDO_CLARO);
        JButton btnAdd = new JButton("Crear Evento");
        JButton btnUpd = new JButton("Actualizar Evento");
        JButton btnDel = new JButton("Eliminar Evento");
        JButton btnVolver = new JButton("Volver al Panel");

        EstilosUTS.estilizarBoton(btnAdd, EstilosUTS.ROJO_PRINCIPAL, Color.WHITE);
        EstilosUTS.estilizarBoton(btnUpd, EstilosUTS.ROJO_SUAVE, Color.WHITE);
        EstilosUTS.estilizarBoton(btnDel, new Color(110, 20, 20), Color.WHITE);
        EstilosUTS.estilizarBoton(btnVolver, new Color(225, 215, 215), EstilosUTS.TEXTO_OSCURO);

        btnAdd.addActionListener(e -> {
            try {
                gestor.agregarNovedad(new Novedad(
                    txtCod.getText().trim(), txtTit.getText().trim(), txtCat.getText().trim(),
                    txtFecha.getText().trim(), Double.parseDouble(txtDuts.getText().trim()),
                    Integer.parseInt(txtCupos.getText().trim()), Integer.parseInt(txtCupos.getText().trim())
                ));
                cargarTabla();
                JOptionPane.showMessageDialog(this, "Evento creado.");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Recompensa DUTS y Cupos Totales deben ser números válidos.");
            } catch (DutsException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        btnUpd.addActionListener(e -> {
            try {
                gestor.actualizarNovedad(
                    txtCod.getText().trim(), txtTit.getText().trim(), txtCat.getText().trim(),
                    txtFecha.getText().trim(), Double.parseDouble(txtDuts.getText().trim()),
                    Integer.parseInt(txtCupos.getText().trim())
                );
                cargarTabla();
                JOptionPane.showMessageDialog(this, "Evento actualizado.");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Recompensa DUTS y Cupos Totales deben ser números válidos.");
            } catch (DutsException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        btnDel.addActionListener(e -> {
            try {
                gestor.eliminarNovedad(txtCod.getText().trim());
                cargarTabla();
                JOptionPane.showMessageDialog(this, "Evento eliminado.");
            } catch (DutsException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        btnVolver.addActionListener(e -> { new FrmDashboard(admin).setVisible(true); dispose(); });

        south.add(btnAdd); south.add(btnUpd); south.add(btnDel); south.add(btnVolver);
        add(south, BorderLayout.SOUTH);
    }

    private void cargarTabla() {
        modelo.setRowCount(0);
        for (Novedad n : gestor.getListaNovedades()) {
            modelo.addRow(new Object[]{n.getCodigo(), n.getTitulo(), n.getCategoria(), n.getFecha(), EstilosUTS.duts(n.getRecompensaDuts()), n.getCuposTotales(), n.getCuposDisponibles()});
        }
    }
}
