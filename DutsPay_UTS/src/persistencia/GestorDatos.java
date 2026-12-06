package persistencia;

import excepciones.DutsException;
import modelo.*;
import java.io.*;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

public class GestorDatos implements IPersistencia {
    private static GestorDatos instancia;

    private ArrayList<Persona> listaPersonas;
    private HashMap<String, Persona> mapaUsuarios;
    private ArrayList<Movimiento> listaMovimientos;
    private ArrayList<Novedad> listaNovedades;
    private ArrayList<Inscripcion> listaInscripciones;

    private final String ARCH_USUARIOS = "usuarios.txt";
    private final String ARCH_MOVIMIENTOS = "movimientos.txt";
    private final String ARCH_NOVEDADES = "novedades.txt";
    private final String ARCH_INSCRIPCIONES = "inscripciones.txt";

    private GestorDatos() {
        listaPersonas = new ArrayList<>();
        mapaUsuarios = new HashMap<>();
        listaMovimientos = new ArrayList<>();
        listaNovedades = new ArrayList<>();
        listaInscripciones = new ArrayList<>();
        cargarTodo();
        if (listaPersonas.isEmpty()) {
            limpiarListas();
            cargarDatosIniciales();
            guardarTodo();
        }
    }

    private void limpiarListas() {
        listaPersonas.clear();
        mapaUsuarios.clear();
        listaMovimientos.clear();
        listaNovedades.clear();
        listaInscripciones.clear();
    }

    // ===================== Utilidades internas =====================

    /** Genera un id MOV-n que nunca se repite (aunque se hayan eliminado movimientos). */
    private String siguienteIdMovimiento() {
        int max = 100;
        for (Movimiento m : listaMovimientos) {
            String id = m.getIdMovimiento();
            if (id != null && id.startsWith("MOV-")) {
                try {
                    max = Math.max(max, Integer.parseInt(id.substring(4)));
                } catch (NumberFormatException e) {
                    // id con otro formato: se ignora
                }
            }
        }
        return "MOV-" + (max + 1);
    }

    private static boolean montoInvalido(double monto) {
        return Double.isNaN(monto) || Double.isInfinite(monto) || monto <= 0;
    }

    /** Muestra 28500 en lugar de 28500.0 cuando el valor es entero. */
    private static String fmt(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.valueOf(v);
    }

    private static boolean esIngreso(Movimiento m) {
        return m.getTipo().equals("INGRESO") || m.getTipo().equals("EVENTO") || m.getTipo().equals("TRANSFERENCIA_RECIBIDA");
    }

    /** Los movimientos de eventos y transferencias estan ligados a otros registros: no se editan ni borran a mano. */
    private static boolean esMovimientoProtegido(Movimiento m) {
        return m.getTipo().equals("EVENTO") || m.getTipo().startsWith("TRANSFERENCIA");
    }

    /** Escapa ';' '\\' y saltos de linea para que el texto no rompa el formato de los .txt. */
    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace(";", "\\;").replace("\r", "").replace("\n", "\\n");
    }

    /** Separa una linea por ';' respetando los escapes y conservando campos vacios al final. */
    private static String[] dividir(String linea) {
        List<String> campos = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (c == '\\' && i + 1 < linea.length()) {
                char sig = linea.charAt(++i);
                sb.append(sig == 'n' ? '\n' : sig);
            } else if (c == ';') {
                campos.add(sb.toString());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        campos.add(sb.toString());
        return campos.toArray(new String[0]);
    }

    /** Lee en UTF-8; si el archivo es antiguo (Windows-1252) lo lee con esa codificacion. */
    private static List<String> leerLineas(File f) throws IOException {
        try {
            return Files.readAllLines(f.toPath(), StandardCharsets.UTF_8);
        } catch (CharacterCodingException e) {
            return Files.readAllLines(f.toPath(), Charset.forName("windows-1252"));
        }
    }

    private static void escribirLineas(String nombre, List<String> lineas) {
        try {
            Files.write(new File(nombre).toPath(), lineas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Error guardando " + nombre + ": " + e.getMessage());
        }
    }

    private void validarNovedad(String codigo, String titulo, String categoria, String fecha, double duts, int cupos) throws DutsException {
        if (codigo.trim().isEmpty() || titulo.trim().isEmpty() || categoria.trim().isEmpty()) {
            throw new DutsException("Código, nombre y categoría del evento son obligatorios.");
        }
        try {
            LocalDate.parse(fecha.trim());
        } catch (DateTimeParseException e) {
            throw new DutsException("La fecha debe tener el formato AAAA-MM-DD (ej: 2026-12-05).");
        }
        if (Double.isNaN(duts) || Double.isInfinite(duts) || duts < 0) {
            throw new DutsException("La recompensa en DUTS no puede ser negativa.");
        }
        if (cupos < 1) {
            throw new DutsException("El evento debe tener al menos 1 cupo.");
        }
    }

    public static GestorDatos getInstancia() {
        if (instancia == null) {
            instancia = new GestorDatos();
        }
        return instancia;
    }

    private void cargarDatosIniciales() {
        Administrador admin = new Administrador("1001", "Coordinador UTS", "admin", "1234", "admin@uts.edu.co", "Bienestar Institucional");
        Estudiante est1 = new Estudiante("1098765432", "Andrés Felipe Rueda Correa", "andres", "1234", "afrueda@uts.edu.co", "Tecnología en Sistemas Informáticos", 4, 28500);
        Estudiante est2 = new Estudiante("1098111222", "Laura Gómez", "laura", "1234", "lgomez@uts.edu.co", "Ingeniería de Sistemas", 6, 45000);
        Estudiante est3 = new Estudiante("1098333444", "Carlos Pérez", "carlos", "1234", "cperez@uts.edu.co", "Tecnología en Sistemas Informáticos", 3, 19200);

        registrarPersonaInterno(admin);
        registrarPersonaInterno(est1);
        registrarPersonaInterno(est2);
        registrarPersonaInterno(est3);

        listaNovedades.add(new Novedad("EVT-01", "Semana de la Ciencia UTS", "Académico", "2026-10-15", 3500, 50, 48));
        listaNovedades.add(new Novedad("EVT-02", "Feria Empresarial Uteísta", "Emprendimiento", "2026-10-22", 4000, 40, 39));
        listaNovedades.add(new Novedad("EVT-03", "Emprendimiento Uteísta", "Innovación", "2026-11-05", 2500, 30, 30));
        listaNovedades.add(new Novedad("EVT-04", "Jornada de Ingeniería UTS", "Tecnología", "2026-11-18", 5000, 60, 58));
        listaNovedades.add(new Novedad("EVT-05", "Charla Informativa Inducción", "Informativo", "2026-11-25", 0, 100, 95));

        listaMovimientos.add(new Movimiento("MOV-101", "andres", "INGRESO", 28500, "2026-09-01", "Saldo inicial acumulado"));
        listaMovimientos.add(new Movimiento("MOV-102", "laura", "INGRESO", 45000, "2026-09-01", "Saldo inicial acumulado"));
        listaMovimientos.add(new Movimiento("MOV-103", "carlos", "INGRESO", 19200, "2026-09-01", "Saldo inicial acumulado"));
    }

    private void registrarPersonaInterno(Persona p) {
        listaPersonas.add(p);
        mapaUsuarios.put(p.getUsuario().toLowerCase(), p);
    }

    public Persona iniciarSesion(String usuario, String clave) throws DutsException {
        if (usuario.trim().isEmpty() || clave.trim().isEmpty()) {
            throw new DutsException("Debe ingresar usuario y contraseña.");
        }
        Persona p = mapaUsuarios.get(usuario.trim().toLowerCase());
        if (p == null || !p.getClave().equals(clave)) {
            throw new DutsException("Usuario o contraseña incorrectos.");
        }
        return p;
    }

    public void registrarEstudiante(String doc, String nombre, String usuario, String clave, String correo, String carrera, int semestre) throws DutsException {
        doc = doc.trim();
        nombre = nombre.trim();
        usuario = usuario.trim();
        correo = correo.trim();
        if (doc.isEmpty() || nombre.isEmpty() || usuario.isEmpty() || clave.isEmpty() || correo.isEmpty()) {
            throw new DutsException("Todos los campos son obligatorios.");
        }
        if (clave.length() < 4) {
            throw new DutsException("La contraseña debe tener al menos 4 caracteres.");
        }
        if (mapaUsuarios.containsKey(usuario.toLowerCase())) {
            throw new DutsException("El nombre de usuario ya existe. Elija otro.");
        }
        for (Persona p : listaPersonas) {
            if (p.getDocumento().equals(doc)) {
                throw new DutsException("Ya existe un usuario registrado con ese documento.");
            }
        }
        Estudiante nuevo = new Estudiante(doc, nombre, usuario, clave, correo, carrera, semestre, 1000);
        registrarPersonaInterno(nuevo);
        listaMovimientos.add(new Movimiento(siguienteIdMovimiento(), usuario, "INGRESO", 1000, LocalDate.now().toString(), "Bono de bienvenida DutsPay"));
        guardarTodo();
    }

    public void registrarMovimientoDuts(Estudiante est, String tipo, double monto, String descripcion) throws DutsException {
        if (montoInvalido(monto)) {
            throw new DutsException("El valor de DUTS debe ser mayor a 0.");
        }
        if (!tipo.equals("INGRESO") && !tipo.equals("EGRESO")) {
            throw new DutsException("Tipo de movimiento no válido.");
        }
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new DutsException("Ingrese una descripción.");
        }
        if (tipo.equals("EGRESO") && est.getCuenta().getSaldoActual() < monto) {
            throw new DutsException("Saldo insuficiente para realizar este egreso.");
        }
        if (tipo.equals("INGRESO")) {
            est.getCuenta().sumarDuts(monto);
        } else {
            est.getCuenta().restarDuts(monto);
        }
        listaMovimientos.add(new Movimiento(siguienteIdMovimiento(), est.getUsuario(), tipo, monto, LocalDate.now().toString(), descripcion.trim()));
        guardarTodo();
    }

    public void actualizarMovimiento(Estudiante est, String idMov, double nuevoMonto, String nuevaDesc) throws DutsException {
        if (montoInvalido(nuevoMonto)) {
            throw new DutsException("El nuevo monto debe ser mayor a 0.");
        }
        if (nuevaDesc == null || nuevaDesc.trim().isEmpty()) {
            throw new DutsException("Ingrese una descripción.");
        }
        for (Movimiento m : listaMovimientos) {
            if (m.getIdMovimiento().equals(idMov) && m.getUsuarioPropietario().equals(est.getUsuario())) {
                if (esMovimientoProtegido(m)) {
                    throw new DutsException("Los movimientos de eventos y transferencias no se pueden editar.\nPara un evento use \"Cancelar Inscripción\".");
                }
                double diferencia = nuevoMonto - m.getValor();
                if (esIngreso(m)) {
                    if (est.getCuenta().getSaldoActual() + diferencia < 0) {
                        throw new DutsException("La edición dejaría el saldo negativo.");
                    }
                    est.getCuenta().sumarDuts(diferencia);
                } else {
                    if (est.getCuenta().getSaldoActual() - diferencia < 0) {
                        throw new DutsException("Saldo insuficiente para aumentar el egreso.");
                    }
                    est.getCuenta().restarDuts(diferencia);
                }
                m.setValor(nuevoMonto);
                m.setDescripcion(nuevaDesc.trim());
                guardarTodo();
                return;
            }
        }
        throw new DutsException("No se encontró el movimiento seleccionado.");
    }

    public void eliminarMovimiento(Estudiante est, String idMov) throws DutsException {
        Iterator<Movimiento> it = listaMovimientos.iterator();
        while (it.hasNext()) {
            Movimiento m = it.next();
            if (m.getIdMovimiento().equals(idMov) && m.getUsuarioPropietario().equals(est.getUsuario())) {
                if (esMovimientoProtegido(m)) {
                    throw new DutsException("Los movimientos de eventos y transferencias no se pueden eliminar.\nPara un evento use \"Cancelar Inscripción\".");
                }
                if (esIngreso(m)) {
                    if (est.getCuenta().getSaldoActual() < m.getValor()) {
                        throw new DutsException("No puede eliminar este ingreso porque ya gastó esos DUTS.");
                    }
                    est.getCuenta().restarDuts(m.getValor());
                } else {
                    est.getCuenta().sumarDuts(m.getValor());
                }
                it.remove();
                guardarTodo();
                return;
            }
        }
        throw new DutsException("Movimiento no encontrado.");
    }

    public String transferirDuts(Estudiante origen, String usuarioDestino, double monto) throws DutsException {
        if (montoInvalido(monto)) {
            throw new DutsException("El monto a transferir debe ser mayor a 0.");
        }
        if (usuarioDestino.trim().isEmpty()) {
            throw new DutsException("Ingrese el usuario destinatario.");
        }
        if (origen.getUsuario().equalsIgnoreCase(usuarioDestino.trim())) {
            throw new DutsException("No puede transferirse DUTS a sí mismo.");
        }
        Persona pDestino = mapaUsuarios.get(usuarioDestino.trim().toLowerCase());
        if (!(pDestino instanceof Estudiante)) {
            throw new DutsException("El usuario destino no existe o no es un estudiante.");
        }
        if (origen.getCuenta().getSaldoActual() < monto) {
            throw new DutsException("Saldo insuficiente. Su saldo actual es: " + fmt(origen.getCuenta().getSaldoActual()) + " DUTS.");
        }

        Estudiante destino = (Estudiante) pDestino;
        origen.getCuenta().restarDuts(monto);
        destino.getCuenta().sumarDuts(monto);

        String fecha = LocalDate.now().toString();
        listaMovimientos.add(new Movimiento(siguienteIdMovimiento(), origen.getUsuario(), "TRANSFERENCIA_ENVIADA", monto, fecha, "Enviado a " + destino.getNombre()));
        listaMovimientos.add(new Movimiento(siguienteIdMovimiento(), destino.getUsuario(), "TRANSFERENCIA_RECIBIDA", monto, fecha, "Recibido de " + origen.getNombre()));
        guardarTodo();

        return "=== COMPROBANTE DE TRANSFERENCIA DUTSPAY ===\n"
             + "Fecha: " + fecha + "\n"
             + "Origen: " + origen.getNombre() + " (@" + origen.getUsuario() + ")\n"
             + "Destino: " + destino.getNombre() + " (@" + destino.getUsuario() + ")\n"
             + "Monto transferido: " + fmt(monto) + " DUTS\n"
             + "Nuevo saldo: " + fmt(origen.getCuenta().getSaldoActual()) + " DUTS";
    }

    public void inscribirEnNovedad(Estudiante est, String codigoNovedad) throws DutsException {
        Novedad nov = buscarNovedad(codigoNovedad);
        if (nov == null) {
            throw new DutsException("Seleccione un evento válido.");
        }
        for (Inscripcion ins : listaInscripciones) {
            if (ins.getUsuarioEstudiante().equals(est.getUsuario()) && ins.getCodigoNovedad().equalsIgnoreCase(nov.getCodigo())) {
                throw new DutsException("Ya estás inscrito en este evento.");
            }
        }
        if (nov.getCuposDisponibles() <= 0) {
            throw new DutsException("No hay cupos disponibles para este evento.");
        }

        nov.setCuposDisponibles(nov.getCuposDisponibles() - 1);
        listaInscripciones.add(new Inscripcion(est.getUsuario(), nov.getCodigo(), LocalDate.now().toString()));

        if (nov.getRecompensaDuts() > 0) {
            est.getCuenta().sumarDuts(nov.getRecompensaDuts());
            listaMovimientos.add(new Movimiento(siguienteIdMovimiento(), est.getUsuario(), "EVENTO", nov.getRecompensaDuts(), LocalDate.now().toString(), "Participación: " + nov.getTitulo()));
        }
        guardarTodo();
    }

    public void darseDeBajaNovedad(Estudiante est, String codigoNovedad) throws DutsException {
        Novedad nov = buscarNovedad(codigoNovedad);
        if (nov == null) {
            throw new DutsException("Evento no encontrado.");
        }
        Iterator<Inscripcion> it = listaInscripciones.iterator();
        while (it.hasNext()) {
            Inscripcion ins = it.next();
            if (ins.getUsuarioEstudiante().equals(est.getUsuario()) && ins.getCodigoNovedad().equalsIgnoreCase(nov.getCodigo())) {
                if (nov.getRecompensaDuts() > 0) {
                    if (est.getCuenta().getSaldoActual() < nov.getRecompensaDuts()) {
                        throw new DutsException("No puede darse de baja porque ya utilizó los DUTS otorgados por este evento.");
                    }
                    est.getCuenta().restarDuts(nov.getRecompensaDuts());
                    listaMovimientos.add(new Movimiento(siguienteIdMovimiento(), est.getUsuario(), "EGRESO", nov.getRecompensaDuts(), LocalDate.now().toString(), "Baja de evento: " + nov.getTitulo()));
                }
                nov.setCuposDisponibles(nov.getCuposDisponibles() + 1);
                it.remove();
                guardarTodo();
                return;
            }
        }
        throw new DutsException("No tienes una inscripción activa en este evento.");
    }

    public void agregarNovedad(Novedad n) throws DutsException {
        validarNovedad(n.getCodigo(), n.getTitulo(), n.getCategoria(), n.getFecha(), n.getRecompensaDuts(), n.getCuposTotales());
        if (buscarNovedad(n.getCodigo()) != null) {
            throw new DutsException("Ya existe un evento con ese código.");
        }
        listaNovedades.add(n);
        guardarTodo();
    }

    public void actualizarNovedad(String codigo, String titulo, String categoria, String fecha, double duts, int cupos) throws DutsException {
        Novedad n = buscarNovedad(codigo);
        if (n == null) {
            throw new DutsException("No se encontró el evento.");
        }
        validarNovedad(codigo, titulo, categoria, fecha, duts, cupos);
        int inscritos = n.getCuposTotales() - n.getCuposDisponibles();
        if (cupos < inscritos) {
            throw new DutsException("No puede reducir los cupos a " + cupos + ": ya hay " + inscritos + " inscritos.");
        }
        n.setTitulo(titulo.trim());
        n.setCategoria(categoria.trim());
        n.setFecha(fecha.trim());
        n.setRecompensaDuts(duts);
        n.setCuposTotales(cupos);
        n.setCuposDisponibles(cupos - inscritos);
        guardarTodo();
    }

    public void eliminarNovedad(String codigo) throws DutsException {
        Novedad n = buscarNovedad(codigo);
        if (n == null) {
            throw new DutsException("Evento no encontrado.");
        }
        listaNovedades.remove(n);
        final String cod = n.getCodigo();
        listaInscripciones.removeIf(i -> i.getCodigoNovedad().equalsIgnoreCase(cod));
        guardarTodo();
    }

    public Novedad buscarNovedad(String codigo) {
        for (Novedad n : listaNovedades) {
            if (n.getCodigo().equalsIgnoreCase(codigo)) {
                return n;
            }
        }
        return null;
    }

    public List<Estudiante> obtenerTop5Estudiantes() {
        List<Estudiante> estudiantes = new ArrayList<>();
        for (Persona p : listaPersonas) {
            if (p instanceof Estudiante) {
                estudiantes.add((Estudiante) p);
            }
        }
        estudiantes.sort((a, b) -> Double.compare(b.getCuenta().getSaldoActual(), a.getCuenta().getSaldoActual()));
        return new ArrayList<>(estudiantes.subList(0, Math.min(5, estudiantes.size())));
    }

    public void exportarHistorialTxt(Estudiante est, File archivoDestino) throws IOException {
        List<String> lineas = new ArrayList<>();
        lineas.add("REPORTE DE HISTORIAL DE MOVIMIENTOS - DUTSPAY UTS");
        lineas.add("Estudiante: " + est.getNombre() + " | Documento: " + est.getDocumento());
        lineas.add("Carrera: " + est.getCarrera() + " | Semestre: " + est.getSemestre());
        lineas.add("Saldo Actual: " + fmt(est.getCuenta().getSaldoActual()) + " DUTS");
        lineas.add("------------------------------------------------------------------");
        for (Movimiento m : listaMovimientos) {
            if (m.getUsuarioPropietario().equals(est.getUsuario())) {
                lineas.add(m.getFecha() + " | " + m.getTipo() + " | " + fmt(m.getValor()) + " DUTS | " + m.getDescripcion());
            }
        }
        Files.write(archivoDestino.toPath(), lineas, StandardCharsets.UTF_8);
    }

    @Override
    public void guardarTodo() {
        List<String> lineas = new ArrayList<>();
        for (Persona p : listaPersonas) {
            if (p instanceof Estudiante) {
                Estudiante e = (Estudiante) p;
                lineas.add("EST;" + esc(e.getDocumento()) + ";" + esc(e.getNombre()) + ";" + esc(e.getUsuario()) + ";" + esc(e.getClave()) + ";"
                        + esc(e.getCorreo()) + ";" + esc(e.getCarrera()) + ";" + e.getSemestre() + ";" + e.getCuenta().getSaldoActual());
            } else if (p instanceof Administrador) {
                Administrador a = (Administrador) p;
                lineas.add("ADM;" + esc(a.getDocumento()) + ";" + esc(a.getNombre()) + ";" + esc(a.getUsuario()) + ";" + esc(a.getClave()) + ";"
                        + esc(a.getCorreo()) + ";" + esc(a.getDependencia()));
            }
        }
        escribirLineas(ARCH_USUARIOS, lineas);

        lineas = new ArrayList<>();
        for (Movimiento m : listaMovimientos) {
            lineas.add(esc(m.getIdMovimiento()) + ";" + esc(m.getUsuarioPropietario()) + ";" + esc(m.getTipo()) + ";" + m.getValor() + ";"
                    + esc(m.getFecha()) + ";" + esc(m.getDescripcion()));
        }
        escribirLineas(ARCH_MOVIMIENTOS, lineas);

        lineas = new ArrayList<>();
        for (Novedad n : listaNovedades) {
            lineas.add(esc(n.getCodigo()) + ";" + esc(n.getTitulo()) + ";" + esc(n.getCategoria()) + ";" + esc(n.getFecha()) + ";"
                    + n.getRecompensaDuts() + ";" + n.getCuposTotales() + ";" + n.getCuposDisponibles());
        }
        escribirLineas(ARCH_NOVEDADES, lineas);

        lineas = new ArrayList<>();
        for (Inscripcion i : listaInscripciones) {
            lineas.add(esc(i.getUsuarioEstudiante()) + ";" + esc(i.getCodigoNovedad()) + ";" + esc(i.getFechaInscripcion()));
        }
        escribirLineas(ARCH_INSCRIPCIONES, lineas);
    }

    @Override
    public void cargarTodo() {
        limpiarListas();

        File fUsuarios = new File(ARCH_USUARIOS);
        if (fUsuarios.exists()) {
            try {
                for (String linea : leerLineas(fUsuarios)) {
                    if (linea.trim().isEmpty()) continue;
                    try {
                        String[] d = dividir(linea);
                        if (d[0].equals("EST") && d.length == 9) {
                            registrarPersonaInterno(new Estudiante(d[1], d[2], d[3], d[4], d[5], d[6], Integer.parseInt(d[7]), Double.parseDouble(d[8])));
                        } else if (d[0].equals("ADM") && d.length == 7) {
                            registrarPersonaInterno(new Administrador(d[1], d[2], d[3], d[4], d[5], d[6]));
                        } else {
                            System.err.println("Línea de usuarios ignorada: " + linea);
                        }
                    } catch (NumberFormatException e) {
                        System.err.println("Línea de usuarios con número inválido, ignorada: " + linea);
                    }
                }
            } catch (IOException e) {
                System.err.println("Error cargando usuarios: " + e.getMessage());
            }
        }

        File fMov = new File(ARCH_MOVIMIENTOS);
        if (fMov.exists()) {
            try {
                for (String linea : leerLineas(fMov)) {
                    if (linea.trim().isEmpty()) continue;
                    try {
                        String[] d = dividir(linea);
                        if (d.length == 6) {
                            listaMovimientos.add(new Movimiento(d[0], d[1], d[2], Double.parseDouble(d[3]), d[4], d[5]));
                        } else {
                            System.err.println("Línea de movimientos ignorada: " + linea);
                        }
                    } catch (NumberFormatException e) {
                        System.err.println("Línea de movimientos con número inválido, ignorada: " + linea);
                    }
                }
            } catch (IOException e) {
                System.err.println("Error cargando movimientos: " + e.getMessage());
            }
        }

        File fNov = new File(ARCH_NOVEDADES);
        if (fNov.exists()) {
            try {
                for (String linea : leerLineas(fNov)) {
                    if (linea.trim().isEmpty()) continue;
                    try {
                        String[] d = dividir(linea);
                        if (d.length == 7) {
                            listaNovedades.add(new Novedad(d[0], d[1], d[2], d[3], Double.parseDouble(d[4]), Integer.parseInt(d[5]), Integer.parseInt(d[6])));
                        } else {
                            System.err.println("Línea de novedades ignorada: " + linea);
                        }
                    } catch (NumberFormatException e) {
                        System.err.println("Línea de novedades con número inválido, ignorada: " + linea);
                    }
                }
            } catch (IOException e) {
                System.err.println("Error cargando novedades: " + e.getMessage());
            }
        }

        File fIns = new File(ARCH_INSCRIPCIONES);
        if (fIns.exists()) {
            try {
                for (String linea : leerLineas(fIns)) {
                    if (linea.trim().isEmpty()) continue;
                    String[] d = dividir(linea);
                    if (d.length == 3) {
                        listaInscripciones.add(new Inscripcion(d[0], d[1], d[2]));
                    } else {
                        System.err.println("Línea de inscripciones ignorada: " + linea);
                    }
                }
            } catch (IOException e) {
                System.err.println("Error cargando inscripciones: " + e.getMessage());
            }
        }
    }

    public ArrayList<Movimiento> getListaMovimientos() { return listaMovimientos; }
    public ArrayList<Novedad> getListaNovedades() { return listaNovedades; }
    public ArrayList<Inscripcion> getListaInscripciones() { return listaInscripciones; }
}
