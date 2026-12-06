package vista;

import excepciones.DutsException;
import modelo.Estudiante;
import persistencia.GestorDatos;
import javax.swing.*;
import java.awt.*;

public class FrmTransferencias extends JFrame {
    private Estudiante estudiante;
    private JTextField txtDestino, txtMonto;
    private JTextArea txtComprobante;
    private JLabel lblSaldo;

    public FrmTransferencias(Estudiante estudiante) {
        this.estudiante = estudiante;
        setTitle("DutsPay UTS - Enviar DUTS a Compañero");
        setSize(520, 440);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(EstilosUTS.FONDO_CLARO);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(EstilosUTS.ROJO_PRINCIPAL);
        top.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        JLabel lblTit = new JLabel("TRANSFERENCIA DE DUTS");
        lblTit.setForeground(Color.WHITE);
        lblTit.setFont(new Font("Segoe UI", Font.BOLD, 16));

        lblSaldo = new JLabel("Disponible: " + EstilosUTS.duts(estudiante.getCuenta().getSaldoActual()) + " DUTS");
        lblSaldo.setForeground(new Color(255, 220, 220));
        lblSaldo.setFont(new Font("Segoe UI", Font.BOLD, 14));

        top.add(lblTit, BorderLayout.WEST);
        top.add(lblSaldo, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(10, 10));
        centro.setBackground(EstilosUTS.FONDO_CLARO);
        centro.setBorder(BorderFactory.createEmptyBorder(15, 25, 10, 25));

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.setBackground(EstilosUTS.FONDO_CLARO);
        txtDestino = new JTextField();
        txtMonto = new JTextField();

        form.add(new JLabel("Usuario Destinatario (ej: laura, carlos):")); form.add(txtDestino);
        form.add(new JLabel("Cantidad de DUTS a enviar:")); form.add(txtMonto);

        JButton btnEnviar = new JButton("Transferir Ahora");
        EstilosUTS.estilizarBoton(btnEnviar, EstilosUTS.ROJO_PRINCIPAL, Color.WHITE);
        btnEnviar.addActionListener(e -> transferir());
        form.add(new JLabel("")); form.add(btnEnviar);

        centro.add(form, BorderLayout.NORTH);

        txtComprobante = new JTextArea("Aquí aparecerá su comprobante de transferencia...");
        txtComprobante.setEditable(false);
        txtComprobante.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtComprobante.setBorder(BorderFactory.createTitledBorder("Comprobante de Transferencia"));
        centro.add(new JScrollPane(txtComprobante), BorderLayout.CENTER);

        add(centro, BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        south.setBackground(EstilosUTS.FONDO_CLARO);
        JButton btnVolver = new JButton("Volver al Panel Principal");
        EstilosUTS.estilizarBoton(btnVolver, new Color(225, 215, 215), EstilosUTS.TEXTO_OSCURO);
        btnVolver.addActionListener(e -> { new FrmDashboard(estudiante).setVisible(true); dispose(); });
        south.add(btnVolver);
        add(south, BorderLayout.SOUTH);
    }

    private void transferir() {
        try {
            String dest = txtDestino.getText().trim();
            double monto = Double.parseDouble(txtMonto.getText().trim());
            String comp = GestorDatos.getInstancia().transferirDuts(estudiante, dest, monto);
            txtComprobante.setText(comp);
            lblSaldo.setText("Disponible: " + EstilosUTS.duts(estudiante.getCuenta().getSaldoActual()) + " DUTS");
            txtDestino.setText(""); txtMonto.setText("");
            JOptionPane.showMessageDialog(this, "Transferencia realizada con éxito.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese un valor numérico válido.");
        } catch (DutsException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
