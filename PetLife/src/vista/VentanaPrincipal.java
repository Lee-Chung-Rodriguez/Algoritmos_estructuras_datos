package vista;

import estructuras.lineales.ListaEnlazadaSimple;
import excepciones.PetLifeException;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.*;
import servicio.*;

public class VentanaPrincipal extends JFrame {

    private final SistemaPetLife sistema;

    // Modelos de tablas para actualizar vistas en tiempo real
    private DefaultTableModel modeloDuenos;
    private DefaultTableModel modeloMascotas;
    private DefaultTableModel modeloCitas;
    private DefaultTableModel modeloFila;
    private DefaultTableModel modeloVets;
    private JTextArea areaHistorial;
    private JTextArea areaReportes;

    public VentanaPrincipal(SistemaPetLife sistema) {
        this.sistema = sistema;
        configurarVentana();
        inicializarComponentes();
    }

    private void configurarVentana() {
        setTitle("PetLife - Sistema de Gestión Veterinaria");
        setSize(980, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    }

    private void inicializarComponentes() {
        // Barra superior con título y botón de datos demo
        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBackground(new Color(34, 112, 147));
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JLabel lblTitulo = new JLabel("PetLife - Clínica Veterinaria");
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        panelSuperior.add(lblTitulo, BorderLayout.WEST);

        JButton btnDemo = new JButton("Cargar Datos Demo");
        btnDemo.setFocusPainted(false);
        btnDemo.addActionListener(e -> ejecutarAccion(() -> {
            sistema.cargarDatosDemo();
            refrescarTodo();
            mostrarInfo("Datos de demostración cargados correctamente.");
        }));
        panelSuperior.add(btnDemo, BorderLayout.EAST);

        add(panelSuperior, BorderLayout.NORTH);

        // Pestañas principales (igual que tus submenús)
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        pestanas.addTab("Dueños y Mascotas", crearPanelDuenosYMascotas());
        pestanas.addTab("Historial Clínico", crearPanelHistorial());
        pestanas.addTab("Citas", crearPanelCitas());
        pestanas.addTab("Fila de Espera", crearPanelFila());
        pestanas.addTab("Veterinarios", crearPanelVeterinarios());
        pestanas.addTab("Reportes", crearPanelReportes());

        add(pestanas, BorderLayout.CENTER);
    }

    // =========================================================================
    // 1. PESTAÑA: DUEÑOS Y MASCOTAS
    // =========================================================================
    private JPanel crearPanelDuenosYMascotas() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- Subpanel Dueños ---
        JPanel panelDuenos = new JPanel(new BorderLayout(5, 5));
        panelDuenos.setBorder(BorderFactory.createTitledBorder("Gestión de Dueños"));

        modeloDuenos = new DefaultTableModel(new String[]{"Código", "DNI", "Nombre Completo", "Teléfono", "Mascotas"}, 0);
        JTable tablaDuenos = new JTable(modeloDuenos);
        panelDuenos.add(new JScrollPane(tablaDuenos), BorderLayout.CENTER);

        JPanel botonesDuenos = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRegDueno = new JButton("Registrar Dueño");
        JButton btnBuscarDueno = new JButton("Buscar por DNI");
        JButton btnActDueno = new JButton("Actualizar Contacto");
        JButton btnElimDueno = new JButton("Eliminar Dueño");

        btnRegDueno.addActionListener(e -> ejecutarAccion(this::dialogoRegistrarDueno));
        btnBuscarDueno.addActionListener(e -> ejecutarAccion(this::dialogoBuscarDueno));
        btnActDueno.addActionListener(e -> ejecutarAccion(this::dialogoActualizarContacto));
        btnElimDueno.addActionListener(e -> ejecutarAccion(this::dialogoEliminarDueno));

        botonesDuenos.add(btnRegDueno);
        botonesDuenos.add(btnBuscarDueno);
        botonesDuenos.add(btnActDueno);
        botonesDuenos.add(btnElimDueno);
        panelDuenos.add(botonesDuenos, BorderLayout.SOUTH);

        // --- Subpanel Mascotas ---
        JPanel panelMascotas = new JPanel(new BorderLayout(5, 5));
        panelMascotas.setBorder(BorderFactory.createTitledBorder("Gestión de Mascotas"));

        modeloMascotas = new DefaultTableModel(new String[]{"Código", "Nombre", "Especie", "Raza", "Sexo", "Edad", "Peso (kg)", "Dueño"}, 0);
        JTable tablaMascotas = new JTable(modeloMascotas);
        panelMascotas.add(new JScrollPane(tablaMascotas), BorderLayout.CENTER);

        JPanel botonesMascotas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRegMascota = new JButton("Registrar Mascota");
        JButton btnBuscarMascota = new JButton("Buscar por Código");
        JButton btnElimMascota = new JButton("Eliminar Mascota");

        btnRegMascota.addActionListener(e -> ejecutarAccion(this::dialogoRegistrarMascota));
        btnBuscarMascota.addActionListener(e -> ejecutarAccion(this::dialogoBuscarMascota));
        btnElimMascota.addActionListener(e -> ejecutarAccion(this::dialogoEliminarMascota));

        botonesMascotas.add(btnRegMascota);
        botonesMascotas.add(btnBuscarMascota);
        botonesMascotas.add(btnElimMascota);
        panelMascotas.add(botonesMascotas, BorderLayout.SOUTH);

        panel.add(panelDuenos);
        panel.add(panelMascotas);
        return panel;
    }

    // =========================================================================
    // 2. PESTAÑA: HISTORIAL CLÍNICO
    // =========================================================================
    private JPanel crearPanelHistorial() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelTop = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField txtCodigoMascota = new JTextField(10);
        JButton btnVer = new JButton("Ver Historial");
        JButton btnConsulta = new JButton("+ Consulta");
        JButton btnTratamiento = new JButton("+ Tratamiento");
        JButton btnVacuna = new JButton("+ Vacuna");
        JButton btnDeshacer = new JButton("Deshacer Último");

        panelTop.add(new JLabel("Código Mascota (ej. M-001):"));
        panelTop.add(txtCodigoMascota);
        panelTop.add(btnVer);
        panelTop.add(btnConsulta);
        panelTop.add(btnTratamiento);
        panelTop.add(btnVacuna);
        panelTop.add(btnDeshacer);

        areaHistorial = new JTextArea();
        areaHistorial.setEditable(false);
        areaHistorial.setFont(new Font("Monospaced", Font.PLAIN, 13));

        btnVer.addActionListener(e -> ejecutarAccion(() -> cargarHistorialEnArea(txtCodigoMascota.getText().trim())));
        btnConsulta.addActionListener(e -> ejecutarAccion(() -> dialogoRegistrarConsulta(txtCodigoMascota.getText().trim())));
        btnTratamiento.addActionListener(e -> ejecutarAccion(() -> dialogoRegistrarTratamiento(txtCodigoMascota.getText().trim())));
        btnVacuna.addActionListener(e -> ejecutarAccion(() -> dialogoRegistrarVacuna(txtCodigoMascota.getText().trim())));
        btnDeshacer.addActionListener(e -> ejecutarAccion(() -> {
            AccionRegistro ultima = sistema.getHistorial().verUltimaAccion();
            if (ultima == null) {
                mostrarInfo("No hay registros para deshacer.");
                return;
            }
            int op = JOptionPane.showConfirmDialog(this, "¿Deshacer \"" + ultima + "\"?", "Confirmar", JOptionPane.YES_NO_OPTION);
            if (op == JOptionPane.YES_OPTION) {
                sistema.getHistorial().deshacerUltimoRegistro();
                mostrarInfo("Registro deshecho.");
                if (!txtCodigoMascota.getText().trim().isEmpty()) {
                    cargarHistorialEnArea(txtCodigoMascota.getText().trim());
                }
            }
        }));

        JButton btnRehacer = new JButton("Rehacer Último");
        btnRehacer.addActionListener(e -> ejecutarAccion(() -> {
            AccionRegistro ultima = sistema.getHistorial().verUltimaAccionRehacer();
            if (ultima == null) {
                mostrarInfo("No hay registros para rehacer.");
                return;
            }
            sistema.getHistorial().rehacerUltimoRegistro();
            mostrarInfo("Registro restaurado: " + ultima);
            if (!txtCodigoMascota.getText().trim().isEmpty()) {
                cargarHistorialEnArea(txtCodigoMascota.getText().trim());
            }
        }));
        JPanel filaRehacer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filaRehacer.add(btnRehacer);
        JPanel norteHistorial = new JPanel(new GridLayout(2, 1));
        norteHistorial.add(panelTop);
        norteHistorial.add(filaRehacer);

        panel.add(norteHistorial, BorderLayout.NORTH);
        panel.add(new JScrollPane(areaHistorial), BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // 3. PESTAÑA: CITAS
    // =========================================================================
    private JPanel crearPanelCitas() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modeloCitas = new DefaultTableModel(new String[]{"ID", "Fecha", "Hora", "Mascota", "Veterinario", "Motivo", "Estado"}, 0);
        JTable tablaCitas = new JTable(modeloCitas);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnProgramar = new JButton("Programar Cita");
        JButton btnAgendaHoy = new JButton("Agenda de Hoy");
        JButton btnAgendaFecha = new JButton("Agenda por Fecha");
        JButton btnReprogramar = new JButton("Reprogramar");
        JButton btnCancelar = new JButton("Cancelar Cita");
        JButton btnUltimas = new JButton("Últimas 5 Citas");

        btnProgramar.addActionListener(e -> ejecutarAccion(this::dialogoProgramarCita));
        btnAgendaHoy.addActionListener(e -> actualizarTablaCitas(sistema.getCitas().citasDelDia(LocalDate.now())));
        btnAgendaFecha.addActionListener(e -> ejecutarAccion(() -> {
            String f = pedirTexto("Ingrese fecha (aaaa-mm-dd):");
            if (f != null) actualizarTablaCitas(sistema.getCitas().citasDelDia(LocalDate.parse(f)));
        }));
        btnReprogramar.addActionListener(e -> ejecutarAccion(this::dialogoReprogramarCita));
        btnCancelar.addActionListener(e -> ejecutarAccion(() -> {
            String id = pedirTexto("ID de la cita a cancelar:");
            if (id != null) {
                sistema.getCitas().cancelar(id);
                actualizarTablaCitas(sistema.getCitas().ultimasCitas(10));
                mostrarInfo("Cita cancelada.");
            }
        }));
        btnUltimas.addActionListener(e -> actualizarTablaCitas(sistema.getCitas().ultimasCitas(5)));

        panelBotones.add(btnProgramar);
        panelBotones.add(btnAgendaHoy);
        panelBotones.add(btnAgendaFecha);
        panelBotones.add(btnReprogramar);
        panelBotones.add(btnCancelar);
        panelBotones.add(btnUltimas);

        panel.add(new JScrollPane(tablaCitas), BorderLayout.CENTER);
        panel.add(panelBotones, BorderLayout.SOUTH);
        return panel;
    }

    // =========================================================================
    // 4. PESTAÑA: FILA DE ESPERA
    // =========================================================================
    private JPanel crearPanelFila() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modeloFila = new DefaultTableModel(new String[]{"Posición", "Detalle del Turno"}, 0);
        JTable tablaFila = new JTable(modeloFila);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSinCita = new JButton("Llegada Sin Cita");
        JButton btnConCita = new JButton("Llegada Con Cita");
        JButton btnAtender = new JButton("Atender Siguiente");

        btnSinCita.addActionListener(e -> ejecutarAccion(this::dialogoLlegadaSinCita));
        btnConCita.addActionListener(e -> ejecutarAccion(() -> {
            String id = pedirTexto("ID de la cita programada:");
            if (id != null) {
                Cita c = sistema.getCitas().obtenerPorId(id);
                Turno t = sistema.getFila().registrarLlegadaConCita(c);
                actualizarTablaFila();
                mostrarInfo("Turno registrado: " + t);
            }
        }));
        btnAtender.addActionListener(e -> ejecutarAccion(() -> {
            Turno t = sistema.getFila().atenderSiguiente();
            actualizarTablaFila();
            if (t == null) {
                mostrarInfo("No hay mascotas en espera.");
                return;
            }
            int op = JOptionPane.showConfirmDialog(this, "Atendiendo: " + t + "\n¿Registrar la consulta ahora?",
                    "Atención", JOptionPane.YES_NO_OPTION);
            if (op == JOptionPane.YES_OPTION) {
                dialogoRegistrarConsulta(t.getMascota().getCodigo());
            }
        }));

        JButton btnRecientes = new JButton("Últimos Atendidos");
        btnRecientes.addActionListener(e -> ejecutarAccion(() -> {
            ListaEnlazadaSimple<Turno> recientes = sistema.getFila().ultimosAtendidos();
            if (recientes.estaVacia()) {
                mostrarInfo("Aún no se ha atendido a ninguna mascota.");
                return;
            }
            StringBuilder sb = new StringBuilder("Últimos turnos atendidos (del más antiguo al más reciente):\n");
            for (Turno t : recientes) {
                sb.append(" - ").append(t).append("\n");
            }
            mostrarInfo(sb.toString());
        }));

        panelBotones.add(btnSinCita);
        panelBotones.add(btnConCita);
        panelBotones.add(btnAtender);
        panelBotones.add(btnRecientes);

        panel.add(new JScrollPane(tablaFila), BorderLayout.CENTER);
        panel.add(panelBotones, BorderLayout.SOUTH);
        return panel;
    }

    // =========================================================================
    // 5. PESTAÑA: VETERINARIOS
    // =========================================================================
    private JPanel crearPanelVeterinarios() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modeloVets = new DefaultTableModel(new String[]{"Código", "Nombre", "Colegiatura (CMVP)", "Especialidad"}, 0);
        JTable tablaVets = new JTable(modeloVets);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRegVet = new JButton("Registrar Veterinario");
        btnRegVet.addActionListener(e -> ejecutarAccion(this::dialogoRegistrarVeterinario));
        panelBotones.add(btnRegVet);

        panel.add(new JScrollPane(tablaVets), BorderLayout.CENTER);
        panel.add(panelBotones, BorderLayout.SOUTH);
        return panel;
    }

    // =========================================================================
    // 6. PESTAÑA: REPORTES
    // =========================================================================
    private JPanel crearPanelReportes() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRepFecha = new JButton("Mascotas por Fecha");
        JButton btnRepVet = new JButton("Mascotas por Veterinario");
        JButton btnRepEstado = new JButton("Citas por Estado");

        areaReportes = new JTextArea();
        areaReportes.setEditable(false);
        areaReportes.setFont(new Font("Monospaced", Font.PLAIN, 13));

        btnRepFecha.addActionListener(e -> ejecutarAccion(() -> {
            String f = pedirTexto("Fecha (aaaa-mm-dd, vacío = hoy):");
            if (f == null) return;
            LocalDate fecha = f.isEmpty() ? LocalDate.now() : LocalDate.parse(f);
            ListaEnlazadaSimple<Mascota> lista = sistema.getReportes().mascotasAtendidasPorFecha(fecha);
            StringBuilder sb = new StringBuilder("=== MASCOTAS ATENDIDAS EL " + fecha + " ===\n");
            if (lista.estaVacia()) sb.append("Ninguna mascota fue atendida.\n");
            for (Mascota m : lista) sb.append(" - ").append(m.getCodigo()).append(" ").append(m.getNombre()).append("\n");
            areaReportes.setText(sb.toString());
        }));

        btnRepVet.addActionListener(e -> ejecutarAccion(() -> {
            Veterinario vet = seleccionarVeterinario();
            if (vet == null) return;
            ListaEnlazadaSimple<Mascota> lista = sistema.getReportes().mascotasAtendidasPorVeterinario(vet);
            StringBuilder sb = new StringBuilder("=== MASCOTAS ATENDIDAS POR " + vet + " ===\n");
            if (lista.estaVacia()) sb.append("Aún no ha atendido mascotas.\n");
            for (Mascota m : lista) sb.append(" - ").append(m.getCodigo()).append(" ").append(m.getNombre()).append("\n");
            areaReportes.setText(sb.toString());
        }));

        btnRepEstado.addActionListener(e -> {
            StringBuilder sb = new StringBuilder("=== REPORTE DE CITAS POR ESTADO ===\n\n");
            for (EstadoCita estado : EstadoCita.values()) {
                sb.append("== ").append(estado).append(" ==\n");
                ListaEnlazadaSimple<Cita> citas = sistema.getReportes().citasPorEstado(estado);
                if (citas.estaVacia()) sb.append("  (ninguna)\n");
                for (Cita c : citas) {
                    sb.append(String.format("  %s | %s %s | %s con %s%n",
                            c.getIdCita(), c.getFecha(), c.getHora(), c.getMascota().getNombre(), c.getVeterinario()));
                }
                sb.append("\n");
            }
            areaReportes.setText(sb.toString());
        });

        panelBotones.add(btnRepFecha);
        panelBotones.add(btnRepVet);
        panelBotones.add(btnRepEstado);

        JButton btnRepComparar = new JButton("Comparar Veterinarios");
        JButton btnRepOcupacion = new JButton("Ocupación del Día");
        JButton btnRepTaxonomia = new JButton("Taxonomía de Pacientes");
        JButton btnRepIndice = new JButton("Índice de Mascotas (AVL)");

        btnRepComparar.addActionListener(e -> ejecutarAccion(() -> {
            Veterinario a = seleccionarVeterinario();
            if (a == null) return;
            Veterinario b = seleccionarVeterinario();
            if (b == null) return;
            if (a.equals(b)) {
                throw new IllegalArgumentException("Seleccione dos veterinarios distintos.");
            }
            String f = pedirTexto("Fecha (aaaa-mm-dd, vacío = hoy):");
            if (f == null) return;
            LocalDate fecha = f.isEmpty() ? LocalDate.now() : LocalDate.parse(f);
            areaReportes.setText(sistema.getReportes().compararVeterinarios(a, b, fecha));
        }));
        btnRepOcupacion.addActionListener(e -> ejecutarAccion(() -> {
            String f = pedirTexto("Fecha (aaaa-mm-dd, vacío = hoy):");
            if (f == null) return;
            LocalDate fecha = f.isEmpty() ? LocalDate.now() : LocalDate.parse(f);
            areaReportes.setText(sistema.getReportes().ocupacionDelDia(fecha, sistema.getVeterinarios().listar()));
        }));
        btnRepTaxonomia.addActionListener(e -> areaReportes.setText(sistema.getReportes().taxonomiaDeMascotas()));
        btnRepIndice.addActionListener(e -> areaReportes.setText(sistema.getReportes().indiceMascotasAVL()));

        JPanel panelBotones2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBotones2.add(btnRepComparar);
        panelBotones2.add(btnRepOcupacion);
        panelBotones2.add(btnRepTaxonomia);
        panelBotones2.add(btnRepIndice);
        JPanel norteReportes = new JPanel(new GridLayout(2, 1));
        norteReportes.add(panelBotones);
        norteReportes.add(panelBotones2);

        panel.add(norteReportes, BorderLayout.NORTH);
        panel.add(new JScrollPane(areaReportes), BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // DIÁLOGOS DE FORMULARIO (CONECTADOS DIRECTAMENTE A TU LÓGICA)
    // =========================================================================
    private void dialogoRegistrarDueno() throws PetLifeException {
        JTextField dni = new JTextField();
        JTextField nombres = new JTextField();
        JTextField apellidos = new JTextField();
        JTextField telefono = new JTextField();
        JTextField direccion = new JTextField();
        JTextField email = new JTextField();

        Object[] campos = {
            "DNI (8 dígitos):", dni, "Nombres:", nombres, "Apellidos:", apellidos,
            "Teléfono:", telefono, "Dirección:", direccion, "Correo:", email
        };

        if (JOptionPane.showConfirmDialog(this, campos, "Registrar Dueño", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            Dueno d = new Dueno(dni.getText().trim(), nombres.getText().trim(), apellidos.getText().trim(),
                    telefono.getText().trim(), sistema.getDuenos().generarCodigo(),
                    direccion.getText().trim(), email.getText().trim());
            sistema.getDuenos().registrar(d);
            actualizarTablaDuenos();
            mostrarInfo("Dueño registrado con código: " + d.getCodigoCliente());
        }
    }

    private void dialogoBuscarDueno() throws PetLifeException {
        String dni = pedirTexto("DNI del dueño:");
        if (dni != null) {
            Dueno d = sistema.getDuenos().obtenerPorDni(dni);
            mostrarInfo(d.getCodigoCliente() + " | " + d + "\nTel: " + d.getTelefono() + "\nMascotas: " + d.cantidadMascotas());
        }
    }

    private void dialogoActualizarContacto() throws PetLifeException {
        String dni = pedirTexto("DNI del dueño:");
        if (dni == null) return;
        sistema.getDuenos().obtenerPorDni(dni);
        JTextField tel = new JTextField();
        JTextField dir = new JTextField();
        JTextField mail = new JTextField();
        Object[] campos = {"Nuevo teléfono:", tel, "Nueva dirección:", dir, "Nuevo correo:", mail};
        if (JOptionPane.showConfirmDialog(this, campos, "Actualizar Contacto", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            sistema.getDuenos().actualizarContacto(dni, tel.getText().trim(), dir.getText().trim(), mail.getText().trim());
            actualizarTablaDuenos();
            mostrarInfo("Contacto actualizado.");
        }
    }

    private void dialogoEliminarDueno() {
        String dni = pedirTexto("DNI del dueño a eliminar:");
        if (dni != null) {
            boolean ok = sistema.getDuenos().eliminar(dni);
            actualizarTablaDuenos();
            mostrarInfo(ok ? "Dueño eliminado." : "No existe un dueño con ese DNI.");
        }
    }

    private void dialogoRegistrarMascota() throws PetLifeException {
        JTextField dniDueno = new JTextField();
        JTextField nombre = new JTextField();
        JComboBox<Especie> cbEspecie = new JComboBox<>(Especie.values());
        JTextField raza = new JTextField();
        JComboBox<String> cbSexo = new JComboBox<>(new String[]{"M", "F"});
        JTextField nacimiento = new JTextField("2024-01-01");
        JTextField peso = new JTextField();

        Object[] campos = {
            "DNI del dueño:", dniDueno, "Nombre mascota:", nombre, "Especie:", cbEspecie,
            "Raza:", raza, "Sexo:", cbSexo, "Nacimiento (aaaa-mm-dd):", nacimiento, "Peso (kg):", peso
        };

        if (JOptionPane.showConfirmDialog(this, campos, "Registrar Mascota", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            Dueno dueno = sistema.getDuenos().obtenerPorDni(dniDueno.getText().trim());
            Mascota m = new Mascota(sistema.getMascotas().generarCodigo(), nombre.getText().trim(),
                    (Especie) cbEspecie.getSelectedItem(), raza.getText().trim(),
                    cbSexo.getSelectedItem().toString().charAt(0),
                    LocalDate.parse(nacimiento.getText().trim()),
                    Double.parseDouble(peso.getText().trim().replace(',', '.')));
            sistema.getMascotas().registrar(dueno, m);
            actualizarTablaMascotas();
            actualizarTablaDuenos();
            mostrarInfo("Mascota registrada con código: " + m.getCodigo());
        }
    }

    private void dialogoBuscarMascota() throws PetLifeException {
        String cod = pedirTexto("Código de mascota (ej. M-001):");
        if (cod != null) {
            Mascota m = sistema.getMascotas().obtenerPorCodigo(cod);
            mostrarInfo(m.getCodigo() + " - " + m.getNombre() + " (" + m.getEspecie() + ")\nDueño: " + m.getDueno());
        }
    }

    private void dialogoEliminarMascota() {
        String cod = pedirTexto("Código de mascota:");
        if (cod != null) {
            boolean ok = sistema.getMascotas().eliminar(cod);
            actualizarTablaMascotas();
            actualizarTablaDuenos();
            mostrarInfo(ok ? "Mascota eliminada." : "No existe una mascota con ese código.");
        }
    }

    private void dialogoRegistrarConsulta(String codigoMascota) throws PetLifeException {
        if (codigoMascota.isEmpty()) codigoMascota = pedirTexto("Código de mascota:");
        if (codigoMascota == null) return;
        Mascota m = sistema.getMascotas().obtenerPorCodigo(codigoMascota);
        Veterinario vet = seleccionarVeterinario();
        if (vet == null) return;

        JTextField motivo = new JTextField();
        JTextField diag = new JTextField();
        JTextField peso = new JTextField(String.valueOf(m.getPesoKg()));
        JTextField obs = new JTextField();

        Object[] campos = {"Motivo:", motivo, "Diagnóstico:", diag, "Peso hoy (kg):", peso, "Observaciones:", obs};
        if (JOptionPane.showConfirmDialog(this, campos, "Registrar Consulta - " + m.getNombre(), JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            sistema.getHistorial().registrarConsulta(m, new Consulta(
                    sistema.getHistorial().generarId(), LocalDate.now(), vet,
                    obs.getText().trim(), motivo.getText().trim(), diag.getText().trim(),
                    Double.parseDouble(peso.getText().trim().replace(',', '.'))));
            cargarHistorialEnArea(m.getCodigo());
            mostrarInfo("Consulta registrada.");
        }
    }

    private void dialogoRegistrarTratamiento(String codigoMascota) throws PetLifeException {
        if (codigoMascota.isEmpty()) codigoMascota = pedirTexto("Código de mascota:");
        if (codigoMascota == null) return;
        Mascota m = sistema.getMascotas().obtenerPorCodigo(codigoMascota);
        Veterinario vet = seleccionarVeterinario();
        if (vet == null) return;

        JTextField med = new JTextField();
        JTextField dosis = new JTextField();
        JTextField dias = new JTextField();
        JTextField obs = new JTextField();

        Object[] campos = {"Medicamento:", med, "Dosis:", dosis, "Duración (días):", dias, "Observaciones:", obs};
        if (JOptionPane.showConfirmDialog(this, campos, "Registrar Tratamiento - " + m.getNombre(), JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            sistema.getHistorial().registrarTratamiento(m, new Tratamiento(
                    sistema.getHistorial().generarId(), LocalDate.now(), vet,
                    obs.getText().trim(), med.getText().trim(), dosis.getText().trim(),
                    Integer.parseInt(dias.getText().trim())));
            cargarHistorialEnArea(m.getCodigo());
            mostrarInfo("Tratamiento registrado.");
        }
    }

    private void dialogoRegistrarVacuna(String codigoMascota) throws PetLifeException {
        if (codigoMascota.isEmpty()) codigoMascota = pedirTexto("Código de mascota:");
        if (codigoMascota == null) return;
        Mascota m = sistema.getMascotas().obtenerPorCodigo(codigoMascota);
        Veterinario vet = seleccionarVeterinario();
        if (vet == null) return;

        JTextField vacuna = new JTextField();
        JTextField lote = new JTextField();
        JTextField proxima = new JTextField();

        Object[] campos = {"Vacuna:", vacuna, "Lote:", lote, "Próxima dosis (aaaa-mm-dd, opcional):", proxima};
        if (JOptionPane.showConfirmDialog(this, campos, "Registrar Vacuna - " + m.getNombre(), JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            LocalDate prox = proxima.getText().trim().isEmpty() ? null : LocalDate.parse(proxima.getText().trim());
            sistema.getHistorial().registrarVacuna(m, new Vacunacion(
                    sistema.getHistorial().generarId(), LocalDate.now(), vet, "",
                    vacuna.getText().trim(), lote.getText().trim(), prox));
            cargarHistorialEnArea(m.getCodigo());
            mostrarInfo("Vacuna registrada.");
        }
    }

    private void dialogoProgramarCita() throws PetLifeException {
        JTextField codMascota = new JTextField();
        JTextField fecha = new JTextField(LocalDate.now().toString());
        JTextField hora = new JTextField("09:00");
        JCheckBox chkAuto = new JCheckBox("Asignar veterinario automáticamente", true);
        JTextField motivo = new JTextField();

        Object[] campos = {"Código Mascota:", codMascota, "Fecha (aaaa-mm-dd):", fecha, "Hora (HH:mm):", hora, chkAuto, "Motivo:", motivo};
        if (JOptionPane.showConfirmDialog(this, campos, "Programar Cita", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            Mascota m = sistema.getMascotas().obtenerPorCodigo(codMascota.getText().trim());
            Veterinario vet = chkAuto.isSelected() ? sistema.getVeterinarios().asignarSiguiente() : seleccionarVeterinario();
            if (vet == null) return;

            Cita cita = new Cita(sistema.getCitas().generarId(), LocalDate.parse(fecha.getText().trim()),
                    LocalTime.parse(hora.getText().trim()), m, vet, motivo.getText().trim());
            sistema.getCitas().programar(cita);
            actualizarTablaCitas(sistema.getCitas().ultimasCitas(10));
            mostrarInfo("Cita programada con " + vet);
        }
    }

    private void dialogoReprogramarCita() throws PetLifeException {
        JTextField id = new JTextField();
        JTextField fecha = new JTextField(LocalDate.now().toString());
        JTextField hora = new JTextField("10:00");
        Object[] campos = {"ID Cita:", id, "Nueva fecha (aaaa-mm-dd):", fecha, "Nueva hora (HH:mm):", hora};
        if (JOptionPane.showConfirmDialog(this, campos, "Reprogramar Cita", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            sistema.getCitas().reprogramar(id.getText().trim(), LocalDate.parse(fecha.getText().trim()), LocalTime.parse(hora.getText().trim()));
            actualizarTablaCitas(sistema.getCitas().ultimasCitas(10));
            mostrarInfo("Cita reprogramada.");
        }
    }

    private void dialogoLlegadaSinCita() throws PetLifeException {
        JTextField cod = new JTextField();
        JComboBox<Prioridad> cbPrio = new JComboBox<>(Prioridad.values());
        JTextField motivo = new JTextField();
        Object[] campos = {"Código Mascota:", cod, "Prioridad:", cbPrio, "Motivo:", motivo};
        if (JOptionPane.showConfirmDialog(this, campos, "Llegada Sin Cita", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            Mascota m = sistema.getMascotas().obtenerPorCodigo(cod.getText().trim());
            Turno t = sistema.getFila().registrarLlegada(m, (Prioridad) cbPrio.getSelectedItem(), motivo.getText().trim());
            actualizarTablaFila();
            mostrarInfo("Turno registrado: " + t);
        }
    }

    private void dialogoRegistrarVeterinario() throws PetLifeException {
        JTextField dni = new JTextField();
        JTextField nombres = new JTextField();
        JTextField apellidos = new JTextField();
        JTextField tel = new JTextField();
        JTextField cmvp = new JTextField();
        JTextField esp = new JTextField();
        Object[] campos = {"DNI:", dni, "Nombres:", nombres, "Apellidos:", apellidos, "Teléfono:", tel, "Colegiatura (CMVP):", cmvp, "Especialidad:", esp};
        if (JOptionPane.showConfirmDialog(this, campos, "Registrar Veterinario", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            Veterinario v = new Veterinario(dni.getText().trim(), nombres.getText().trim(), apellidos.getText().trim(),
                    tel.getText().trim(), sistema.getVeterinarios().generarCodigo(), cmvp.getText().trim(), esp.getText().trim());
            sistema.getVeterinarios().registrar(v);
            actualizarTablaVets();
            mostrarInfo("Veterinario registrado: " + v.getCodigo());
        }
    }

    // =========================================================================
    // MÉTODOS AUXILIARES DE ACTUALIZACIÓN Y VALIDACIÓN
    // =========================================================================
    private void refrescarTodo() {
        actualizarTablaDuenos();
        actualizarTablaMascotas();
        actualizarTablaCitas(sistema.getCitas().ultimasCitas(10));
        actualizarTablaFila();
        actualizarTablaVets();
    }

    private void actualizarTablaDuenos() {
        modeloDuenos.setRowCount(0);
        for (Dueno d : sistema.getDuenos().listarOrdenadosPorApellido()) {
            modeloDuenos.addRow(new Object[]{d.getCodigoCliente(), d.getDni(), d.toString(), d.getTelefono(), d.cantidadMascotas()});
        }
    }

    private void actualizarTablaMascotas() {
        modeloMascotas.setRowCount(0);
        for (Mascota m : sistema.getMascotas().listarOrdenadas()) {
            modeloMascotas.addRow(new Object[]{
                m.getCodigo(), m.getNombre(), m.getEspecie(), m.getRaza(),
                m.getSexo() == 'M' ? "Macho" : "Hembra", m.calcularEdad() + " años", m.getPesoKg(), m.getDueno()
            });
        }
    }

    private void actualizarTablaCitas(ListaEnlazadaSimple<Cita> lista) {
        modeloCitas.setRowCount(0);
        for (Cita c : lista) {
            modeloCitas.addRow(new Object[]{c.getIdCita(), c.getFecha(), c.getHora(), c.getMascota().getNombre(), c.getVeterinario(), c.getMotivo(), c.getEstado()});
        }
    }

    private void actualizarTablaFila() {
        modeloFila.setRowCount(0);
        int pos = 1;
        for (Turno t : sistema.getFila().listarFila()) {
            modeloFila.addRow(new Object[]{pos++, t.toString()});
        }
    }

    private void actualizarTablaVets() {
        modeloVets.setRowCount(0);
        for (Veterinario v : sistema.getVeterinarios().listar()) {
            modeloVets.addRow(new Object[]{v.getCodigo(), v.toString(), v.getNroColegiatura(), v.getEspecialidad()});
        }
    }

    private void cargarHistorialEnArea(String codigo) throws PetLifeException {
        Mascota m = sistema.getMascotas().obtenerPorCodigo(codigo);
        ListaEnlazadaSimple<RegistroClinico> registros = sistema.getHistorial().consultarHistorial(m.getCodigo());
        StringBuilder sb = new StringBuilder();
        sb.append("Mascota: ").append(m.getCodigo()).append(" - ").append(m.getNombre())
          .append(" (").append(m.getEspecie()).append(")\n");
        sb.append("Dueño: ").append(m.getDueno()).append("\n");
        sb.append("-------------------------------------------------------------\n");
        if (registros.estaVacia()) {
            sb.append("Sin registros clínicos.\n");
        } else {
            for (RegistroClinico r : registros) {
                sb.append(" • ").append(r).append("  [").append(r.getVeterinario()).append("]\n");
            }
        }
        areaHistorial.setText(sb.toString());
    }

    private Veterinario seleccionarVeterinario() throws PetLifeException {
        Veterinario[] lista = sistema.getVeterinarios().listar();
        if (lista.length == 0) {
            throw new excepciones.NoEncontradoException("Primero registre un veterinario.");
        }
        return (Veterinario) JOptionPane.showInputDialog(this, "Seleccione un veterinario:",
                "Veterinarios", JOptionPane.QUESTION_MESSAGE, null, lista, lista[0]);
    }

    @FunctionalInterface
    private interface AccionUI {
        void ejecutar() throws Exception;
    }

    private void ejecutarAccion(AccionUI accion) {
        try {
            accion.ejecutar();
        } catch (PetLifeException | IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Formato de fecha u hora inválido.", "Error de formato", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error inesperado: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String pedirTexto(String mensaje) {
        String res = JOptionPane.showInputDialog(this, mensaje);
        return res == null ? null : res.trim();
    }

    private void mostrarInfo(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "PetLife", JOptionPane.INFORMATION_MESSAGE);
    }
}