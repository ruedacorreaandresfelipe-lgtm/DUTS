package vista;

import java.awt.*;
import javax.swing.*;

public class EstilosUTS {
    public static final Color ROJO_PRINCIPAL = new Color(180, 28, 28);
    public static final Color ROJO_SUAVE = new Color(235, 87, 87);
    public static final Color FONDO_CLARO = new Color(250, 245, 245);
    public static final Color TEXTO_OSCURO = new Color(45, 35, 35);

    /** Muestra 28500 en lugar de 28500.0 cuando el valor es entero (sin separador de miles, para poder reescribirlo en un campo). */
    public static String duts(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.valueOf(v);
    }

    public static void estilizarBoton(JButton btn, Color fondo, Color texto) {
        btn.setBackground(fondo);
        btn.setForeground(texto);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}
