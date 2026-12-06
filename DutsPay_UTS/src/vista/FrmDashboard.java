package vista;

import modelo.*;
import persistencia.GestorDatos;
import javax.swing.*;
import java.awt.*;

public class FrmDashboard extends JFrame {
    private Persona usuarioActual;

    private JLabel lblSaldoActual, lblMetaDetalle, lblPromSemana, lblPromMes, lblPromAnio, lblPromSemestre;
    private JLabel lblTotalGanados, lblTotalEnviados;
    private JProgressBar barraMeta;

    public FrmDashboard(Persona usuarioActual) {
        this.usuarioActual = usuarioActual;
        setTitle("DutsPay UTS - Panel Principal (" + usuarioActual.obtenerRol() + ")");
        setSize(900, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        inicializarComponentes();
        actualizarDatos();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(EstilosUTS.FONDO_CLARO);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(EstilosUTS.ROJO_PRINCIPAL);
        topBar.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel lblBienvenida = new JLabel("DUTSPAY UTS | " + usuarioActual.getNombre() + " (" + usuarioActual.obtenerRol() + ")");
        lblBienvenida.setForeground(Color.WHITE);
        lblBienvenida.setFont(new Font("Segoe UI", Font.BOLD, 15));

        JButton btnCerrar = new JButton("Cerrar Sesión");
        EstilosUTS.estilizarBoton(btnCerrar, EstilosUTS.ROJO_SUAVE, Color.WHITE);
        btnCerrar.addActionListener(e -> {
            new FrmMenuInicial().setVisible(true);
            dispose();
        });

        topBar.add(lblBienvenida, BorderLayout.WEST);
        topBar.add(btnCerrar, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(12, 12));
        centro.setBackground(EstilosUTS.FONDO_CLARO);
        centro.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        if (usuarioActual instanceof Estudiante) {
            JPanel cardMeta = new JPanel(new GridLayout(3, 1, 6, 6));
            cardMeta.setBackground(Color.WHITE);
            cardMeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(EstilosUTS.ROJO_PRINCIPAL, 2),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
            ));

            lblSaldoActual = new JLabel("Saldo Actual: 0 DUTS");
            lblSaldoActual.setFont(new Font("Segoe UI", Font.BOLD, 22));
            lblSaldoActual.setForeground(EstilosUTS.ROJO_PRINCIPAL);

            barraMeta = new JProgressBar(0, 70000);
            barraMeta.setStringPainted(true);
            barraMeta.setForeground(EstilosUTS.ROJO_SUAVE);
            barraMeta.setFont(new Font("Segoe UI", Font.BOLD, 13));

            lblMetaDetalle = new JLabel("Meta de graduación: 70.000 DUTS");
            lblMetaDetalle.setFont(new Font("Segoe UI", Font.PLAIN, 13));

            cardMeta.add(lblSaldoActual);
            cardMeta.add(barraMeta);
            cardMeta.add(lblMetaDetalle);
            centro.add(cardMeta, BorderLayout.NORTH);

            JPanel gridStats = new JPanel(new GridLayout(2, 3, 12, 12));
            gridStats.setBackground(EstilosUTS.FONDO_CLARO);
            lblPromSemana = crearCard("Promedio / Semana", "0");
            lblPromMes = crearCard("Promedio / Mes", "0");
            lblPromAnio = crearCard("Promedio / Año", "0");
            lblPromSemestre = crearCard("Promedio / Semestre", "0");
            lblTotalGanados = crearCard("Total DUTS Ganados", "0");
            lblTotalEnviados = crearCard("Total DUTS Enviados", "0");

            gridStats.add(lblPromSemana); gridStats.add(lblPromMes); gridStats.add(lblPromAnio);
            gridStats.add(lblPromSemestre); gridStats.add(lblTotalGanados); gridStats.add(lblTotalEnviados);
            centro.add(gridStats, BorderLayout.CENTER);
        } else {
            JLabel lblAdmin = new JLabel("<html><center><h2>Panel de Administración Institucional UTS</h2><p>Desde el menú inferior puede gestionar las Novedades / Eventos UTS, consultar el Ranking, los Deberes y su Perfil.</p></center></html>", SwingConstants.CENTER);
            lblAdmin.setOpaque(true);
            lblAdmin.setBackground(Color.WHITE);
            lblAdmin.setBorder(BorderFactory.createLineBorder(EstilosUTS.ROJO_PRINCIPAL));
            centro.add(lblAdmin, BorderLayout.CENTER);
        }

        add(centro, BorderLayout.CENTER);

        JPanel nav = new JPanel(new GridLayout(3, 3, 10, 10));
        nav.setBackground(EstilosUTS.FONDO_CLARO);
        nav.setBorder(BorderFactory.createEmptyBorder(5, 20, 20, 20));

        if (usuarioActual instanceof Estudiante) {
            JButton btnCrudDuts = new JButton("1. Administrar DUTS (CRUD)");
            JButton btnTransferir = new JButton("2. Enviar DUTS a Compañero");
            JButton btnEventos = new JButton("3. Novedades y Eventos UTS");
            JButton btnHistorial = new JButton("4. Historial y Exportar TXT");
            JButton btnRanking = new JButton("5. Ranking Top 5 UTS");
            JButton btnPerfil = new JButton("6. Mi Perfil y Contraseña");
            JButton btnDeberes = new JButton("7. Deberes de Sociedad");

            EstilosUTS.estilizarBoton(btnCrudDuts, EstilosUTS.ROJO_PRINCIPAL, Color.WHITE);
            EstilosUTS.estilizarBoton(btnTransferir, EstilosUTS.ROJO_PRINCIPAL, Color.WHITE);
            EstilosUTS.estilizarBoton(btnEventos, EstilosUTS.ROJO_PRINCIPAL, Color.WHITE);
            EstilosUTS.estilizarBoton(btnHistorial, EstilosUTS.ROJO_SUAVE, Color.WHITE);
            EstilosUTS.estilizarBoton(btnRanking, EstilosUTS.ROJO_SUAVE, Color.WHITE);
            EstilosUTS.estilizarBoton(btnPerfil, EstilosUTS.ROJO_SUAVE, Color.WHITE);
            EstilosUTS.estilizarBoton(btnDeberes, new Color(130, 30, 30), Color.WHITE);

            btnCrudDuts.addActionListener(e -> { new FrmAdministrarDuts((Estudiante) usuarioActual).setVisible(true); dispose(); });
            btnTransferir.addActionListener(e -> { new FrmTransferencias((Estudiante) usuarioActual).setVisible(true); dispose(); });
            btnEventos.addActionListener(e -> { new FrmEventosEstudiante((Estudiante) usuarioActual).setVisible(true); dispose(); });
            btnHistorial.addActionListener(e -> { new FrmHistorial((Estudiante) usuarioActual).setVisible(true); dispose(); });
            btnRanking.addActionListener(e -> { new FrmRanking(usuarioActual).setVisible(true); dispose(); });
            btnPerfil.addActionListener(e -> { new FrmPerfil(usuarioActual).setVisible(true); dispose(); });
            btnDeberes.addActionListener(e -> { new FrmDeberes(usuarioActual).setVisible(true); dispose(); });

            nav.add(btnCrudDuts); nav.add(btnTransferir); nav.add(btnEventos);
            nav.add(btnHistorial); nav.add(btnRanking); nav.add(btnPerfil);
            nav.add(btnDeberes);
        } else {
            JButton btnEventosAdmin = new JButton("1. Gestionar Eventos UTS (CRUD)");
            JButton btnRanking = new JButton("2. Ranking Top 5 Estudiantes");
            JButton btnPerfil = new JButton("3. Perfil Administrador");
            JButton btnDeberes = new JButton("4. Deberes de Sociedad");

            EstilosUTS.estilizarBoton(btnEventosAdmin, EstilosUTS.ROJO_PRINCIPAL, Color.WHITE);
            EstilosUTS.estilizarBoton(btnRanking, EstilosUTS.ROJO_SUAVE, Color.WHITE);
            EstilosUTS.estilizarBoton(btnPerfil, EstilosUTS.ROJO_SUAVE, Color.WHITE);
            EstilosUTS.estilizarBoton(btnDeberes, new Color(130, 30, 30), Color.WHITE);

            btnEventosAdmin.addActionListener(e -> { new FrmEventosAdmin((Administrador) usuarioActual).setVisible(true); dispose(); });
            btnRanking.addActionListener(e -> { new FrmRanking(usuarioActual).setVisible(true); dispose(); });
            btnPerfil.addActionListener(e -> { new FrmPerfil(usuarioActual).setVisible(true); dispose(); });
            btnDeberes.addActionListener(e -> { new FrmDeberes(usuarioActual).setVisible(true); dispose(); });

            nav.add(btnEventosAdmin); nav.add(btnRanking); nav.add(btnPerfil); nav.add(btnDeberes);
        }

        add(nav, BorderLayout.SOUTH);
    }

    private JLabel crearCard(String titulo, String val) {
        JLabel l = new JLabel("<html><center><span style='color:#555;'>" + titulo + "</span><br><b style='font-size:15px; color:#B41C1C;'>" + val + " DUTS</b></center></html>", SwingConstants.CENTER);
        l.setOpaque(true);
        l.setBackground(Color.WHITE);
        l.setBorder(BorderFactory.createLineBorder(new Color(230, 210, 210)));
        return l;
    }

    private void actualizarDatos() {
        if (!(usuarioActual instanceof Estudiante)) return;
        Estudiante est = (Estudiante) usuarioActual;
        double saldo = est.getCuenta().getSaldoActual();
        double faltante = Math.max(0, 70000 - saldo);
        double pct = Math.min(100.0, (saldo / 70000.0) * 100.0);

        lblSaldoActual.setText("Saldo Actual: " + EstilosUTS.duts(saldo) + " DUTS");
        barraMeta.setValue((int) Math.min(70000, saldo));
        barraMeta.setString(String.format("%.1f%% hacia la meta de graduación", pct));
        lblMetaDetalle.setText("Meta: 70.000 DUTS | Te faltan: " + EstilosUTS.duts(faltante) + " DUTS");

        int sem = Math.max(1, est.getSemestre());
        double pSemestre = saldo / sem;
        double pAnio = pSemestre * 2;
        double pMes = pSemestre / 4.0;
        double pSemana = pSemestre / 16.0;

        lblPromSemana.setText(String.format("<html><center><span style='color:#555;'>Promedio / Semana</span><br><b style='font-size:15px; color:#B41C1C;'>%.1f DUTS</b></center></html>", pSemana));
        lblPromMes.setText(String.format("<html><center><span style='color:#555;'>Promedio / Mes</span><br><b style='font-size:15px; color:#B41C1C;'>%.1f DUTS</b></center></html>", pMes));
        lblPromAnio.setText(String.format("<html><center><span style='color:#555;'>Promedio / Año</span><br><b style='font-size:15px; color:#B41C1C;'>%.1f DUTS</b></center></html>", pAnio));
        lblPromSemestre.setText(String.format("<html><center><span style='color:#555;'>Promedio / Semestre</span><br><b style='font-size:15px; color:#B41C1C;'>%.1f DUTS</b></center></html>", pSemestre));

        double ganados = 0, enviados = 0;
        for (Movimiento m : GestorDatos.getInstancia().getListaMovimientos()) {
            if (m.getUsuarioPropietario().equals(est.getUsuario())) {
                if (m.getTipo().equals("INGRESO") || m.getTipo().equals("EVENTO") || m.getTipo().equals("TRANSFERENCIA_RECIBIDA")) {
                    ganados += m.getValor();
                } else {
                    enviados += m.getValor();
                }
            }
        }
        lblTotalGanados.setText("<html><center><span style='color:#555;'>Total DUTS Ganados</span><br><b style='font-size:15px; color:#B41C1C;'>" + EstilosUTS.duts(ganados) + " DUTS</b></center></html>");
        lblTotalEnviados.setText("<html><center><span style='color:#555;'>Total DUTS Enviados/Gastados</span><br><b style='font-size:15px; color:#B41C1C;'>" + EstilosUTS.duts(enviados) + " DUTS</b></center></html>");
    }
}
