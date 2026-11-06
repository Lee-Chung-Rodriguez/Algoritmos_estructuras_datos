package Tests;

import estructuras.lineales.ListaEnlazadaSimple;
import excepciones.*;
import java.time.*;
import modelo.*;
import servicio.*;

public class PruebaServicios {
    static void ok(boolean c, String m) { if (!c) throw new AssertionError(m); }
    interface Codigo { void run() throws Exception; }
    static void falla(Codigo r, Class<? extends Exception> tipo, String m) {
        try { r.run(); } catch (Exception e) { if (tipo.isInstance(e)) return; throw new AssertionError(m + " -> " + e); }
        throw new AssertionError("no falló: " + m);
    }
    public static void main(String[] a) throws Exception {
        SistemaPetLife s = new SistemaPetLife();
        LocalDate hoy = LocalDate.now();
        s.cargarDatosDemo();
        ok(s.getDuenos().cantidad() == 3 && s.getMascotas().cantidad() == 5 && s.getVeterinarios().cantidad() == 3, "demo");
        falla(s::cargarDatosDemo, EntidadDuplicadaException.class, "demo dos veces");

        GestorDuenos gd = s.getDuenos();
        StringBuilder ap = new StringBuilder();
        for (Dueno d : gd.listarOrdenadosPorApellido()) ap.append(d.getApellidos().charAt(0));
        ok(ap.toString().equals("DPS"), "orden por apellido (Díaz, Pérez, Salas) " + ap);
        falla(() -> gd.registrar(new Dueno("12345678", "X", "Y", "", "C-999", "", "")), EntidadDuplicadaException.class, "dni duplicado");
        falla(() -> gd.obtenerPorDni("00000000"), NoEncontradoException.class, "dueño inexistente");
        falla(() -> gd.eliminar("12345678"), IllegalStateException.class, "eliminar dueño con mascotas");
        gd.actualizarContacto("12345678", "911", "Nueva 1", "nuevo@mail.com");
        ok(gd.buscarPorDni("12345678").getTelefono().equals("911"), "actualizar");
        falla(() -> gd.actualizarContacto("12345678", "000", "x", "sin-arroba"), IllegalArgumentException.class, "email inválido");
        ok(gd.buscarPorDni("12345678").getTelefono().equals("911"), "no cambia si falla");
        ok(!gd.eliminar("99999999"), "eliminar inexistente");

        GestorMascotas gm = s.getMascotas();
        Mascota rex = gm.obtenerPorCodigo("m-001");
        ok(rex.getNombre().equals("Rex") && gm.buscarPorCodigo("M-999") == null, "buscar");
        ok(gm.buscarPorDniDueno("12345678").tamanio() == 2 && gm.buscarPorDniDueno("0").estaVacia(), "por dni dueño");
        falla(() -> gm.registrar(gd.buscarPorDni("23456789"), new Mascota("M-001", "Dup", Especie.GATO, "", 'F', hoy.minusYears(1), 2)), EntidadDuplicadaException.class, "mascota dup");
        Dueno jorge = gd.buscarPorDni("23456789");
        for (int i = 0; i < 200; i++) gm.registrar(jorge, new Mascota(gm.generarCodigo(), "P" + i, Especie.PERRO, "", 'M', hoy.minusYears(1), 5));
        ok(gm.cantidad() == 205 && gm.buscarPorCodigo("M-205") != null, "205 mascotas");
        ok(gm.eliminar("M-100") && gm.buscarPorCodigo("M-100") == null && gm.cantidad() == 204 && jorge.buscarMascota("M-100") == null, "eliminar mascota");
        String prev = ""; boolean orden = true;
        for (Mascota m : gm.listarOrdenadas()) { if (m.getCodigo().compareTo(prev) <= 0) orden = false; prev = m.getCodigo(); }
        ok(orden, "listarOrdenadas");

        GestorHistorial gh = s.getHistorial();
        Veterinario luis = s.getVeterinarios().obtenerPorCodigo("V-01");
        int antes = rex.getHistorial().totalRegistros();
        gh.registrarConsulta(rex, new Consulta(gh.generarId(), hoy, luis, "", "Control", "Sano", 26));
        gh.registrarVacuna(rex, new Vacunacion(gh.generarId(), hoy, luis, "", "Moquillo", "", null));
        ok(rex.getHistorial().totalRegistros() == antes + 2 && gh.consultarHistorial("M-001").tamanio() == antes + 2, "historial");
        ok(gh.verUltimaAccion().getRegistro().getTipo().equals("Vacunación"), "última acción");
        ok(gh.deshacerUltimoRegistro() && gh.deshacerUltimoRegistro() && rex.getHistorial().totalRegistros() == antes, "deshacer x2");
        GestorHistorial limpio = new SistemaPetLife().getHistorial();
        ok(!limpio.deshacerUltimoRegistro() && limpio.verUltimaAccion() == null, "pila vacía");
        falla(() -> gh.consultarHistorial("M-999"), NoEncontradoException.class, "historial inexistente");

        GestorVeterinarios gv = s.getVeterinarios();
        ok(gv.asignarSiguiente().getCodigo().equals("V-01") && gv.asignarSiguiente().getCodigo().equals("V-02")
           && gv.asignarSiguiente().getCodigo().equals("V-03") && gv.asignarSiguiente().getCodigo().equals("V-01"), "rotación");
        ok(luis.getIndiceAgenda() == 0 && gv.obtener(2).getIndiceAgenda() == 2, "índices");
        falla(() -> gv.registrar(new Veterinario("40123456", "A", "B", "", "V-77", "C-1", "")), EntidadDuplicadaException.class, "vet dni dup");
        for (int i = gv.cantidad(); i < GestorVeterinarios.MAX_VETERINARIOS; i++)
            gv.registrar(new Veterinario(String.format("5000000%d", i), "N", "A", "", gv.generarCodigo(), "CM" + i, ""));
        falla(() -> gv.registrar(new Veterinario("60000000", "N", "A", "", "V-99", "CM", "")), IllegalStateException.class, "máximo vets");
        falla(() -> new GestorVeterinarios().asignarSiguiente(), NoEncontradoException.class, "sin vets");

        GestorCitas gc = s.getCitas();
        Veterinario maria = gv.obtenerPorCodigo("V-02");
        Mascota luna = gm.obtenerPorCodigo("M-005");
        ok(gc.citasDelDia(hoy).tamanio() == 3 && gc.citasDelDia(hoy.plusDays(1)).tamanio() == 1, "citas demo");
        ok(gc.hayCruce(luis, hoy, LocalTime.of(9, 10)) && !gc.hayCruce(luis, hoy, LocalTime.of(11, 0)) && !gc.hayCruce(luis, hoy.plusDays(30), LocalTime.of(9, 0)), "hayCruce");
        falla(() -> gc.programar(new Cita(gc.generarId(), hoy, LocalTime.of(9, 0), luna, luis, "Cruce")), CruceHorarioException.class, "cruce");
        falla(() -> gc.programar(new Cita(gc.generarId(), hoy, LocalTime.of(18, 0), luna, luis, "Tarde")), IllegalArgumentException.class, "fuera de horario");
        falla(() -> gc.programar(new Cita(gc.generarId(), hoy.minusDays(1), LocalTime.of(9, 0), luna, luis, "Pasada")), IllegalArgumentException.class, "fecha pasada");
        Cita c5 = new Cita(gc.generarId(), hoy, LocalTime.of(8, 0), luna, maria, "Temprano");
        gc.programar(c5);
        ok(gc.citasDelDia(hoy).obtener(0) == c5, "orden por hora");
        gc.reprogramar(c5.getIdCita(), hoy, LocalTime.of(16, 30));
        ok(!gc.hayCruce(maria, hoy, LocalTime.of(8, 0)) && gc.hayCruce(maria, hoy, LocalTime.of(16, 30)), "reprogramar libera y ocupa");
        falla(() -> gc.reprogramar(c5.getIdCita(), hoy, LocalTime.of(9, 30)), CruceHorarioException.class, "reprogramar cruce");
        ok(gc.hayCruce(maria, hoy, LocalTime.of(16, 30)) && c5.getHora().equals(LocalTime.of(16, 30)), "cruce no altera la cita");
        gc.cancelar(c5.getIdCita());
        ok(!gc.hayCruce(maria, hoy, LocalTime.of(16, 30)) && gc.citasDelDia(hoy).tamanio() == 3, "cancelar libera");
        falla(() -> gc.cancelar(c5.getIdCita()), IllegalStateException.class, "doble cancelación");
        falla(() -> gc.reprogramar("CT-0001", hoy, LocalTime.of(0, 0)), IllegalArgumentException.class, "hora inválida sin efecto");
        ok(gc.hayCruce(luis, hoy, LocalTime.of(9, 0)), "cita intacta tras error");
        falla(() -> gc.obtenerPorId("XX"), NoEncontradoException.class, "cita inexistente");
        ok(gc.ultimasCitas(2).obtener(0) == c5 && gc.ultimasCitas(2).tamanio() == 2 && gc.ultimasCitas(99).tamanio() == 5, "últimas citas");
        ok(gc.citasPorVeterinario(luis).tamanio() == 2, "por vet");

        GestorFilaEspera gf = s.getFila();
        Mascota mia = gm.obtenerPorCodigo("M-002"), toby = gm.obtenerPorCodigo("M-003"), kiwi = gm.obtenerPorCodigo("M-004");
        Cita cRex = gc.obtenerPorId("CT-0001");
        gf.registrarLlegadaConCita(cRex);
        Turno tMia = gf.registrarLlegada(mia, Prioridad.URGENTE, "Vómitos");
        Turno tKiwi = gf.registrarLlegada(kiwi, Prioridad.EMERGENCIA, "No respira bien");
        Turno tToby = gf.registrarLlegada(toby, Prioridad.NORMAL, "Control");
        ok(cRex.getEstado() == EstadoCita.EN_ESPERA && gf.cantidadEnEspera() == 4, "llegadas");
        falla(() -> gf.registrarLlegada(mia, Prioridad.NORMAL, "otra vez"), IllegalStateException.class, "ya en fila");
        falla(() -> gf.registrarLlegadaConCita(gc.obtenerPorId("CT-0004")), IllegalArgumentException.class, "cita no es de hoy");
        ok(gf.verSiguiente() == tKiwi && gf.atenderSiguiente() == tKiwi && gf.atenderSiguiente() == tMia, "emergencia y urgente primero");
        ok(gf.atenderSiguiente().getCita() == cRex && cRex.getEstado() == EstadoCita.ATENDIDA, "con cita queda atendida");
        ok(gf.atenderSiguiente() == tToby && gf.atenderSiguiente() == null && gf.verSiguiente() == null, "fila vacía");
        falla(() -> gf.registrarLlegada(luna, Prioridad.NORMAL, " "), IllegalArgumentException.class, "motivo vacío");
        ok(gf.cantidadEnEspera() == 0, "fila intacta tras error");
        ok(gf.registrarLlegada(luna, Prioridad.NORMAL, "Control").getNumero() == 5, "numeración sin saltos");

        GestorReportes gr = s.getReportes();
        ok(gr.citasPorEstado(EstadoCita.ATENDIDA).tamanio() == 1 && gr.citasPorEstado(EstadoCita.CANCELADA).tamanio() == 1
           && gr.citasPorEstado(EstadoCita.EN_ESPERA).tamanio() == 0 && gr.citasPorEstado(EstadoCita.PROGRAMADA).tamanio() == 3, "citas por estado");
        ok(gr.mascotasAtendidasPorFecha(hoy.minusDays(30)).tamanio() == 1 && gr.mascotasAtendidasPorFecha(hoy.minusDays(30)).obtener(0) == rex, "por fecha");
        ok(gr.mascotasAtendidasPorVeterinario(luis).tamanio() == 1 && gr.mascotasAtendidasPorVeterinario(maria).tamanio() == 2, "por vet");
        System.out.println("SERVICIOS OK");
    }
}
