package vista;

import excepciones.DutsException;
import modelo.*;
import persistencia.GestorDatos;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class FrmAdministrarDuts extends JFrame {
    private Estudiante estudiante;
    private GestorDatos gestor;
    private JComboBox<String> cmbTipo;
    private JTextField txtMonto, txtDescripcion;
    private JLabel lblSaldo;
    private DefaultTableModel modelo;
    private JTable tabla;

    public FrmAdministrarDuts(Estudiante estudiante) {
        this.estudiante = estudiante;
        this.gestor = GestorDatos.getInstancia();

        setTitle("DutsPay UTS - Administración de DUTS (CRUD)");
        setSize(760, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        inicializarComponentes();
        cargarTabla();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(EstilosUTS.FONDO_CLARO);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(EstilosUTS.ROJO_PRINCIPAL);
        top.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel lblTit = new JLabel("ADMINISTRACIÓN DE DUTS (CREAR, CONSULTAR, ACTUALIZAR, ELIMINAR)");
        lblTit.setForeground(Color.WHITE);
        lblTit.setFont(new Font("Segoe UI", Font.BOLD, 14));

        lblSaldo = new JLabel("Saldo: " + EstilosUTS.duts(estudiante.getCuenta().getSaldoActual()) + " DUTS");
        lblSaldo.setForeground(new Color(255, 220, 220));
        lblSaldo.setFont(new Font("Segoe UI", Font.BOLD, 15));

        top.add(lblTit, BorderLayout.WEST);
        top.add(lblSaldo, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 8));
        form.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        form.setBackground(EstilosUTS.FONDO_CLARO);

        cmbTipo = new JComboBox<>(new String[]{"INGRESO", "EGRESO"});
        txtMonto = new JTextField();
        txtDescripcion = new JTextField();

        form.add(new JLabel("Tipo de Movimiento:")); form.add(cmbTipo);
        form.add(new JLabel("Cantidad de DUTS:")); form.add(txtMonto);
        form.add(new JLabel("Descripción / Concepto:")); form.add(txtDescripcion);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btns.setBackground(EstilosUTS.FONDO_CLARO);
        JButton btnCrear = new JButton("Crear");
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnEliminar = new JButton("Eliminar");
        EstilosUTS.estilizarBoton(btnCrear, EstilosUTS.ROJO_PRINCIPAL, Color.WHITE);
        EstilosUTS.estilizarBoton(btnActualizar, EstilosUTS.ROJO_SUAVE, Color.WHITE);
        EstilosUTS.estilizarBoton(btnEliminar, new Color(110, 20, 20), Color.WHITE);

        btnCrear.addActionListener(e -> crear());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());

        btns.add(btnCrear); btns.add(btnActualizar); btns.add(btnEliminar);
        form.add(new JLabel("Operaciones CRUD:")); form.add(btns);

        modelo = new DefaultTableModel(new String[]{"ID", "Fecha", "Tipo", "Valor DUTS", "Descripción"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            int f = tabla.getSelectedRow();
            if (f >= 0) {
                txtMonto.setText(modelo.getValueAt(f, 3).toString());
                txtDescripcion.setText(modelo.getValueAt(f, 4).toString());
            }
        });

        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.setBackground(EstilosUTS.FONDO_CLARO);
        centro.add(form, BorderLayout.NORTH);
        centro.add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        south.setBackground(EstilosUTS.FONDO_CLARO);
        JButton btnVolver = new JButton("Volver al Panel Principal");
        EstilosUTS.estilizarBoton(btnVolver, new Color(225, 215, 215), EstilosUTS.TEXTO_OSCURO);
        btnVolver.addActionListener(e -> { new FrmDashboard(estudiante).setVisible(true); dispose(); });
        south.add(btnVolver);
        add(south, BorderLayout.SOUTH);
    }

    private void cargarTabla() {
        modelo.setRowCount(0);
        for (Movimiento m : gestor.getListaMovimientos()) {
            if (m.getUsuarioPropietario().equals(estudiante.getUsuario())) {
                modelo.addRow(new Object[]{m.getIdMovimiento(), m.getFecha(), m.getTipo(), EstilosUTS.duts(m.getValor()), m.getDescripcion()});
            }
        }
        lblSaldo.setText("Saldo: " + EstilosUTS.duts(estudiante.getCuenta().getSaldoActual()) + " DUTS");
    }

    private void crear() {
        try {
            double monto = Double.parseDouble(txtMonto.getText().trim());
            String desc = txtDescripcion.getText().trim();
            if (desc.isEmpty()) throw new DutsException("Ingrese una descripción.");
            gestor.registrarMovimientoDuts(estudiante, (String) cmbTipo.getSelectedItem(), monto, desc);
            txtMonto.setText(""); txtDescripcion.setText("");
            cargarTabla();
            JOptionPane.showMessageDialog(this, "Movimiento registrado.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese un valor numérico válido.");
        } catch (DutsException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void actualizar() {
        try {
            int f = tabla.getSelectedRow();
            if (f < 0) throw new DutsException("Seleccione un registro de la tabla.");
            String id = modelo.getValueAt(f, 0).toString();
            double monto = Double.parseDouble(txtMonto.getText().trim());
            String desc = txtDescripcion.getText().trim();
            gestor.actualizarMovimiento(estudiante, id, monto, desc);
            cargarTabla();
            JOptionPane.showMessageDialog(this, "Movimiento actualizado.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Valor numérico inválido.");
        } catch (DutsException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void eliminar() {
        try {
            int f = tabla.getSelectedRow();
            if (f < 0) throw new DutsException("Seleccione un registro de la tabla.");
            String id = modelo.getValueAt(f, 0).toString();
            gestor.eliminarMovimiento(estudiante, id);
            cargarTabla();
            JOptionPane.showMessageDialog(this, "Movimiento eliminado.");
        } catch (DutsException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}
