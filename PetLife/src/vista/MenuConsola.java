package vista;

import estructuras.lineales.ListaEnlazadaSimple;
import excepciones.PetLifeException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import modelo.Cita;
import modelo.Consulta;
import modelo.Dueno;
import modelo.Especie;
import modelo.EstadoCita;
import modelo.Mascota;
import modelo.Prioridad;
import modelo.RegistroClinico;
import modelo.Tratamiento;
import modelo.Turno;
import modelo.Vacunacion;
import modelo.Veterinario;
import servicio.AccionRegistro;
import servicio.GestorCitas;
import servicio.SistemaPetLife;

public class MenuConsola {

    @FunctionalInterface
    private interface Accion {
        void ejecutar() throws PetLifeException;
    }

    private final SistemaPetLife sistema;
    private final Scanner entrada = new Scanner(System.in);

    public MenuConsola(SistemaPetLife sistema) {
        this.sistema = sistema;
    }

    public void ejecutar() {
        System.out.println("==========================================");
        System.out.println("   PetLife - Clínica Veterinaria");
        System.out.println("==========================================");
        submenu("Menú principal", "Salir",
                new String[]{"Dueños y mascotas", "Historial clínico", "Citas",
                    "Fila de espera", "Veterinarios", "Reportes",
                    "Cargar datos de demostración"},
                new Accion[]{this::menuDuenosYMascotas, this::menuHistorial, this::menuCitas,
                    this::menuFila, this::menuVeterinarios, this::menuReportes,
                    this::cargarDatosDemo});
        System.out.println("¡Hasta pronto!");
    }

    private void menuDuenosYMascotas() {
        submenu("Dueños y mascotas", "Volver",
                new String[]{"Registrar dueño", "Buscar dueño por DNI", "Listar dueños (por apellido)",
                    "Actualizar contacto de un dueño", "Eliminar dueño", "Registrar mascota",
                    "Buscar mascota por código", "Listar mascotas", "Eliminar mascota"},
                new Accion[]{this::registrarDueno, this::buscarDueno, this::listarDuenos,
                    this::actualizarContacto, this::eliminarDueno, this::registrarMascota,
                    this::buscarMascota, this::listarMascotas, this::eliminarMascota});
    }

    private void menuHistorial() {
        submenu("Historial clínico", "Volver",
                new String[]{"Registrar consulta", "Registrar tratamiento", "Registrar vacuna",
                    "Ver historial de una mascota", "Deshacer el último registro"},
                new Accion[]{this::registrarConsulta, this::registrarTratamiento,
                    this::registrarVacuna, this::verHistorial, this::deshacerUltimoRegistro});
    }

    private void menuCitas() {
        submenu("Citas", "Volver",
                new String[]{"Programar cita", "Agenda de un día", "Citas de un veterinario",
                    "Reprogramar cita", "Cancelar cita", "Últimas citas programadas"},
                new Accion[]{this::programarCita, this::agendaDelDia, this::citasDeVeterinario,
                    this::reprogramarCita, this::cancelarCita, this::ultimasCitas});
    }

    private void menuFila() {
        submenu("Fila de espera", "Volver",
                new String[]{"Registrar llegada sin cita", "Registrar llegada con cita (de hoy)",
                    "Ver fila de espera", "Atender al siguiente"},
                new Accion[]{this::llegadaSinCita, this::llegadaConCita,
                    this::verFila, this::atenderSiguiente});
    }

    private void menuVeterinarios() {
        submenu("Veterinarios", "Volver",
                new String[]{"Registrar veterinario", "Listar veterinarios"},
                new Accion[]{this::registrarVeterinario, this::listarVeterinarios});
    }

    private void menuReportes() {
        submenu("Reportes", "Volver",
                new String[]{"Mascotas atendidas en una fecha", "Mascotas atendidas por un veterinario",
                    "Citas por estado"},
                new Accion[]{this::reporteMascotasPorFecha, this::reporteMascotasPorVeterinario,
                    this::reporteCitasPorEstado});
    }

    private void submenu(String titulo, String textoSalida, String[] textos, Accion[] acciones) {
        while (true) {
            System.out.println();
            System.out.println("--- " + titulo.toUpperCase() + " ---");
            for (int i = 0; i < textos.length; i++) {
                System.out.printf(" %d. %s%n", i + 1, textos[i]);
            }
            System.out.printf(" 0. %s%n", textoSalida);
            int opcion = leerEntero("Opción: ");
            if (opcion == 0) {
                return;
            }
            if (opcion < 1 || opcion > acciones.length) {
                System.out.println("[!] Opción inválida.");
            } else {
                intentar(acciones[opcion - 1]);
            }
        }
    }

    private void intentar(Accion accion) {
        try {
            accion.ejecutar();
        } catch (PetLifeException | IllegalArgumentException | IllegalStateException e) {
            System.out.println("[!] " + e.getMessage());
        }
    }

    private void registrarDueno() throws PetLifeException {
        String dni = leerTexto("DNI (8 dígitos): ");
        String nombres = leerTexto("Nombres: ");
        String apellidos = leerTexto("Apellidos: ");
        String telefono = leerTexto("Teléfono (opcional): ");
        String direccion = leerTexto("Dirección (opcional): ");
        String email = leerTexto("Correo (opcional): ");
        Dueno dueno = new Dueno(dni, nombres, apellidos, telefono,
                sistema.getDuenos().generarCodigo(), direccion, email);
        sistema.getDuenos().registrar(dueno);
        System.out.println("[OK] Dueño registrado con código " + dueno.getCodigoCliente());
    }

    private void buscarDueno() throws PetLifeException {
        mostrarDueno(sistema.getDuenos().obtenerPorDni(leerTexto("DNI del dueño: ")));
    }

    private void listarDuenos() {
        ListaEnlazadaSimple<Dueno> lista = sistema.getDuenos().listarOrdenadosPorApellido();
        if (lista.estaVacia()) {
            System.out.println("No hay dueños registrados.");
            return;
        }
        for (Dueno d : lista) {
            System.out.printf("%s | %s | %d mascota(s)%n", d.getCodigoCliente(), d, d.cantidadMascotas());
        }
    }

    private void actualizarContacto() throws PetLifeException {
        String dni = leerTexto("DNI del dueño: ");
        sistema.getDuenos().obtenerPorDni(dni);
        String telefono = leerTexto("Nuevo teléfono: ");
        String direccion = leerTexto("Nueva dirección: ");
        String email = leerTexto("Nuevo correo: ");
        sistema.getDuenos().actualizarContacto(dni, telefono, direccion, email);
        System.out.println("[OK] Datos de contacto actualizados.");
    }

    private void eliminarDueno() {
        boolean eliminado = sistema.getDuenos().eliminar(leerTexto("DNI del dueño a eliminar: "));
        System.out.println(eliminado ? "[OK] Dueño eliminado." : "[!] No existe un dueño con ese DNI.");
    }

    private void registrarMascota() throws PetLifeException {
        Dueno dueno = sistema.getDuenos().obtenerPorDni(leerTexto("DNI del dueño: "));
        String nombre = leerTexto("Nombre de la mascota: ");
        Especie especie = elegirEspecie();
        String raza = leerTexto("Raza (opcional): ");
        String sexo = leerTexto("Sexo (M/F): ");
        LocalDate nacimiento = leerFecha("Fecha de nacimiento (aaaa-mm-dd): ");
        double peso = leerDecimal("Peso en kg: ");
        Mascota mascota = new Mascota(sistema.getMascotas().generarCodigo(), nombre, especie, raza,
                sexo.isEmpty() ? ' ' : sexo.charAt(0), nacimiento, peso);
        sistema.getMascotas().registrar(dueno, mascota);
        System.out.println("[OK] Mascota registrada con código " + mascota.getCodigo());
    }

    private void buscarMascota() throws PetLifeException {
        mostrarMascota(pedirMascota());
    }

    private void listarMascotas() {
        ListaEnlazadaSimple<Mascota> lista = sistema.getMascotas().listarOrdenadas();
        if (lista.estaVacia()) {
            System.out.println("No hay mascotas registradas.");
            return;
        }
        for (Mascota m : lista) {
            System.out.println(resumen(m));
        }
    }

    private void eliminarMascota() {
        boolean eliminada = sistema.getMascotas().eliminar(leerTexto("Código de la mascota: "));
        System.out.println(eliminada ? "[OK] Mascota eliminada." : "[!] No existe una mascota con ese código.");
    }

    private void registrarConsulta() throws PetLifeException {
        registrarConsultaDe(pedirMascota());
    }

    private void registrarConsultaDe(Mascota mascota) throws PetLifeException {
        Veterinario vet = elegirVeterinario();
        LocalDate fecha = leerFechaOHoy("Fecha (aaaa-mm-dd, Enter = hoy): ");
        String motivo = leerTexto("Motivo de la consulta: ");
        String diagnostico = leerTexto("Diagnóstico (opcional): ");
        double peso = leerDecimal("Peso de la mascota hoy (kg): ");
        String observaciones = leerTexto("Observaciones (opcional): ");
        sistema.getHistorial().registrarConsulta(mascota, new Consulta(
                sistema.getHistorial().generarId(), fecha, vet, observaciones, motivo, diagnostico, peso));
        System.out.println("[OK] Consulta registrada en el historial de " + mascota.getNombre());
    }

    private void registrarTratamiento() throws PetLifeException {
        Mascota mascota = pedirMascota();
        Veterinario vet = elegirVeterinario();
        LocalDate fecha = leerFechaOHoy("Fecha (aaaa-mm-dd, Enter = hoy): ");
        String medicamento = leerTexto("Medicamento: ");
        String dosis = leerTexto("Dosis: ");
        int dias = leerEntero("Duración en días: ");
        String observaciones = leerTexto("Observaciones (opcional): ");
        sistema.getHistorial().registrarTratamiento(mascota, new Tratamiento(
                sistema.getHistorial().generarId(), fecha, vet, observaciones, medicamento, dosis, dias));
        System.out.println("[OK] Tratamiento registrado en el historial de " + mascota.getNombre());
    }

    private void registrarVacuna() throws PetLifeException {
        Mascota mascota = pedirMascota();
        Veterinario vet = elegirVeterinario();
        LocalDate fecha = leerFechaOHoy("Fecha (aaaa-mm-dd, Enter = hoy): ");
        String vacuna = leerTexto("Nombre de la vacuna: ");
        String lote = leerTexto("Lote (opcional): ");
        LocalDate proxima = leerFechaOpcional("Fecha de la próxima dosis (opcional): ");
        sistema.getHistorial().registrarVacuna(mascota, new Vacunacion(
                sistema.getHistorial().generarId(), fecha, vet, "", vacuna, lote, proxima));
        System.out.println("[OK] Vacuna registrada en el historial de " + mascota.getNombre());
    }

    private void verHistorial() throws PetLifeException {
        Mascota mascota = pedirMascota();
        System.out.println(resumen(mascota));
        ListaEnlazadaSimple<RegistroClinico> registros =
                sistema.getHistorial().consultarHistorial(mascota.getCodigo());
        if (registros.estaVacia()) {
            System.out.println("Sin registros clínicos.");
            return;
        }
        System.out.println("Historial (" + registros.tamanio() + " registros, del más antiguo al más reciente):");
        for (RegistroClinico r : registros) {
            System.out.println("  - " + r + "  [" + r.getVeterinario() + "]");
        }
    }

    private void deshacerUltimoRegistro() {
        AccionRegistro ultima = sistema.getHistorial().verUltimaAccion();
        if (ultima == null) {
            System.out.println("No hay registros para deshacer.");
            return;
        }
        if (confirmar("¿Deshacer \"" + ultima + "\"?")) {
            sistema.getHistorial().deshacerUltimoRegistro();
            System.out.println("[OK] Registro deshecho.");
        }
    }

    private void programarCita() throws PetLifeException {
        Mascota mascota = pedirMascota();
        LocalDate fecha = leerFecha("Fecha (aaaa-mm-dd): ");
        LocalTime hora = leerHora("Hora (HH:mm, de " + GestorCitas.HORA_INICIO + " a "
                + GestorCitas.HORA_FIN.minusMinutes(GestorCitas.MINUTOS_POR_FRANJA)
                + ", cada " + GestorCitas.MINUTOS_POR_FRANJA + " min): ");
        Veterinario vet;
        if (confirmar("¿Asignar veterinario automáticamente (por turnos)?")) {
            vet = sistema.getVeterinarios().asignarSiguiente();
            System.out.println("Veterinario asignado: " + vet);
        } else {
            vet = elegirVeterinario();
        }
        String motivo = leerTexto("Motivo: ");
        Cita cita = new Cita(sistema.getCitas().generarId(), fecha, hora, mascota, vet, motivo);
        sistema.getCitas().programar(cita);
        System.out.println("[OK] Cita programada: " + describir(cita));
    }

    private void agendaDelDia() {
        LocalDate fecha = leerFechaOHoy("Fecha (aaaa-mm-dd, Enter = hoy): ");
        mostrarCitas(sistema.getCitas().citasDelDia(fecha), "No hay citas para el " + fecha + ".");
    }

    private void citasDeVeterinario() throws PetLifeException {
        Veterinario vet = elegirVeterinario();
        mostrarCitas(sistema.getCitas().citasPorVeterinario(vet), vet + " no tiene citas vigentes.");
    }

    private void reprogramarCita() throws PetLifeException {
        String id = leerTexto("Id de la cita: ");
        LocalDate fecha = leerFecha("Nueva fecha (aaaa-mm-dd): ");
        LocalTime hora = leerHora("Nueva hora (HH:mm): ");
        sistema.getCitas().reprogramar(id, fecha, hora);
        System.out.println("[OK] Cita reprogramada: " + describir(sistema.getCitas().obtenerPorId(id)));
    }

    private void cancelarCita() throws PetLifeException {
        sistema.getCitas().cancelar(leerTexto("Id de la cita: "));
        System.out.println("[OK] Cita cancelada.");
    }

    private void ultimasCitas() {
        mostrarCitas(sistema.getCitas().ultimasCitas(5), "Aún no hay citas programadas.");
    }

    private void llegadaSinCita() throws PetLifeException {
        Mascota mascota = pedirMascota();
        Prioridad prioridad = elegirPrioridad();
        String motivo = leerTexto("Motivo: ");
        Turno turno = sistema.getFila().registrarLlegada(mascota, prioridad, motivo);
        System.out.println("[OK] Turno registrado: " + turno);
    }

    private void llegadaConCita() throws PetLifeException {
        Cita cita = sistema.getCitas().obtenerPorId(leerTexto("Id de la cita: "));
        Turno turno = sistema.getFila().registrarLlegadaConCita(cita);
        System.out.println("[OK] Turno registrado: " + turno);
    }

    private void verFila() {
        ListaEnlazadaSimple<Turno> turnos = sistema.getFila().listarFila();
        if (turnos.estaVacia()) {
            System.out.println("La fila de espera está vacía.");
            return;
        }
        System.out.println("Fila de espera (en orden de atención):");
        int posicion = 1;
        for (Turno t : turnos) {
            System.out.printf(" %d. %s%n", posicion++, t);
        }
    }

    private void atenderSiguiente() throws PetLifeException {
        Turno turno = sistema.getFila().atenderSiguiente();
        if (turno == null) {
            System.out.println("No hay mascotas en espera.");
            return;
        }
        System.out.println("Atendiendo: " + turno);
        if (confirmar("¿Registrar la consulta ahora?")) {
            registrarConsultaDe(turno.getMascota());
        }
    }

    private void registrarVeterinario() throws PetLifeException {
        String dni = leerTexto("DNI (8 dígitos): ");
        String nombres = leerTexto("Nombres: ");
        String apellidos = leerTexto("Apellidos: ");
        String telefono = leerTexto("Teléfono (opcional): ");
        String colegiatura = leerTexto("N.º de colegiatura (CMVP): ");
        String especialidad = leerTexto("Especialidad (opcional): ");
        Veterinario vet = new Veterinario(dni, nombres, apellidos, telefono,
                sistema.getVeterinarios().generarCodigo(), colegiatura, especialidad);
        sistema.getVeterinarios().registrar(vet);
        System.out.println("[OK] Veterinario registrado con código " + vet.getCodigo());
    }

    private void listarVeterinarios() {
        Veterinario[] lista = sistema.getVeterinarios().listar();
        if (lista.length == 0) {
            System.out.println("No hay veterinarios registrados.");
            return;
        }
        for (Veterinario v : lista) {
            System.out.printf("%s | %s | %s | %s%n", v.getCodigo(), v, v.getNroColegiatura(),
                    v.getEspecialidad().isEmpty() ? "-" : v.getEspecialidad());
        }
    }

    private void reporteMascotasPorFecha() {
        LocalDate fecha = leerFechaOHoy("Fecha (aaaa-mm-dd, Enter = hoy): ");
        mostrarMascotas(sistema.getReportes().mascotasAtendidasPorFecha(fecha),
                "Ninguna mascota fue atendida el " + fecha + ".");
    }

    private void reporteMascotasPorVeterinario() throws PetLifeException {
        Veterinario vet = elegirVeterinario();
        mostrarMascotas(sistema.getReportes().mascotasAtendidasPorVeterinario(vet),
                vet + " aún no ha atendido mascotas.");
    }

    private void reporteCitasPorEstado() {
        for (EstadoCita estado : EstadoCita.values()) {
            System.out.println("== " + estado + " ==");
            mostrarCitas(sistema.getReportes().citasPorEstado(estado), "  (ninguna)");
        }
    }

    private void cargarDatosDemo() throws PetLifeException {
        sistema.cargarDatosDemo();
        System.out.println("[OK] Datos de demostración cargados (3 veterinarios, 3 dueños, 5 mascotas y 4 citas).");
    }

    private void mostrarDueno(Dueno d) {
        System.out.println(d.getCodigoCliente() + " | " + d);
        System.out.println("  Teléfono: " + vacio(d.getTelefono()) + " | Correo: " + vacio(d.getEmail()));
        System.out.println("  Dirección: " + vacio(d.getDireccion()));
        if (d.getMascotas().estaVacia()) {
            System.out.println("  Sin mascotas registradas.");
        }
        for (Mascota m : d.getMascotas()) {
            System.out.println("  - " + resumen(m));
        }
    }

    private void mostrarMascota(Mascota m) {
        System.out.println(resumen(m));
        System.out.println("  Dueño: " + m.getDueno() + " | Tel: " + vacio(m.getDueno().getTelefono()));
        System.out.println("  Registros clínicos: " + m.getHistorial().totalRegistros());
    }

    private String resumen(Mascota m) {
        return String.format("%s %s - %s %s, %s, %d año(s), %.2f kg", m.getCodigo(), m.getNombre(),
                m.getEspecie(), vacio(m.getRaza()), m.getSexo() == 'M' ? "macho" : "hembra",
                m.calcularEdad(), m.getPesoKg());
    }

    private String describir(Cita c) {
        return String.format("%s | %s %s | %s con %s | %s [%s]", c.getIdCita(), c.getFecha(), c.getHora(),
                c.getMascota().getNombre(), c.getVeterinario(), c.getMotivo(), c.getEstado());
    }

    private void mostrarCitas(ListaEnlazadaSimple<Cita> citas, String mensajeVacio) {
        if (citas.estaVacia()) {
            System.out.println(mensajeVacio);
            return;
        }
        for (Cita c : citas) {
            System.out.println(" " + describir(c));
        }
    }

    private void mostrarMascotas(ListaEnlazadaSimple<Mascota> mascotas, String mensajeVacio) {
        if (mascotas.estaVacia()) {
            System.out.println(mensajeVacio);
            return;
        }
        for (Mascota m : mascotas) {
            System.out.println(" " + resumen(m) + " | Dueño: " + m.getDueno().getNombreCompleto());
        }
    }

    private String vacio(String texto) {
        return texto.isEmpty() ? "-" : texto;
    }

    private Mascota pedirMascota() throws PetLifeException {
        return sistema.getMascotas().obtenerPorCodigo(leerTexto("Código de la mascota (ej. M-001): "));
    }

    private Veterinario elegirVeterinario() throws PetLifeException {
        Veterinario[] lista = sistema.getVeterinarios().listar();
        if (lista.length == 0) {
            throw new excepciones.NoEncontradoException("Primero registre un veterinario");
        }
        for (int i = 0; i < lista.length; i++) {
            System.out.printf(" %d. %s (%s)%n", i + 1, lista[i], lista[i].getEspecialidad());
        }
        int opcion = leerEntero("Veterinario: ");
        if (opcion < 1 || opcion > lista.length) {
            throw new IllegalArgumentException("Veterinario inválido");
        }
        return lista[opcion - 1];
    }

    private Especie elegirEspecie() {
        Especie[] especies = Especie.values();
        for (int i = 0; i < especies.length; i++) {
            System.out.printf(" %d. %s%n", i + 1, especies[i]);
        }
        int opcion = leerEntero("Especie: ");
        if (opcion < 1 || opcion > especies.length) {
            throw new IllegalArgumentException("Especie inválida");
        }
        return especies[opcion - 1];
    }

    private Prioridad elegirPrioridad() {
        Prioridad[] prioridades = Prioridad.values();
        for (int i = 0; i < prioridades.length; i++) {
            System.out.printf(" %d. %s%n", i + 1, prioridades[i]);
        }
        int opcion = leerEntero("Prioridad: ");
        if (opcion < 1 || opcion > prioridades.length) {
            throw new IllegalArgumentException("Prioridad inválida");
        }
        return prioridades[opcion - 1];
    }

    private String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return entrada.nextLine().trim();
    }

    private int leerEntero(String mensaje) {
        while (true) {
            try {
                return Integer.parseInt(leerTexto(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("[!] Ingrese un número entero.");
            }
        }
    }

    private double leerDecimal(String mensaje) {
        while (true) {
            try {
                return Double.parseDouble(leerTexto(mensaje).replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("[!] Ingrese un número (ejemplo: 12.5).");
            }
        }
    }

    private LocalDate leerFechaOpcional(String mensaje) {
        while (true) {
            String texto = leerTexto(mensaje);
            if (texto.isEmpty()) {
                return null;
            }
            try {
                return LocalDate.parse(texto);
            } catch (DateTimeParseException e) {
                System.out.println("[!] Formato inválido. Use aaaa-mm-dd (ejemplo: 2026-11-05).");
            }
        }
    }

    private LocalDate leerFecha(String mensaje) {
        LocalDate fecha;
        do {
            fecha = leerFechaOpcional(mensaje);
        } while (fecha == null);
        return fecha;
    }

    private LocalDate leerFechaOHoy(String mensaje) {
        LocalDate fecha = leerFechaOpcional(mensaje);
        return fecha == null ? LocalDate.now() : fecha;
    }

    private LocalTime leerHora(String mensaje) {
        while (true) {
            try {
                return LocalTime.parse(leerTexto(mensaje));
            } catch (DateTimeParseException e) {
                System.out.println("[!] Formato inválido. Use HH:mm (ejemplo: 09:30).");
            }
        }
    }

    private boolean confirmar(String pregunta) {
        String respuesta = leerTexto(pregunta + " (s/n): ");
        return respuesta.equalsIgnoreCase("s") || respuesta.equalsIgnoreCase("si")
                || respuesta.equalsIgnoreCase("sí");
    }
}
