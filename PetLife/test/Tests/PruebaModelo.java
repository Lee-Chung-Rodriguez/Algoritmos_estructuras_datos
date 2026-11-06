package Tests;

import estructuras.estaticas.AgendaDia;
import estructuras.lineales.*;
import java.time.*;
import modelo.*;

public class PruebaModelo {
    static void ok(boolean c, String m) { if (!c) throw new AssertionError(m); }
    static void falla(Runnable r, Class<? extends Exception> tipo, String m) {
        try { r.run(); } catch (Exception e) { if (tipo.isInstance(e)) return; throw new AssertionError(m + " -> " + e); }
        throw new AssertionError("no falló: " + m);
    }
    public static void main(String[] a) {
        Dueno d = new Dueno("12345678", "Ana", "Pérez", "999111222", "C-001", "Av. Lima 123", "ana@mail.com");
        Veterinario v = new Veterinario("87654321", "Luis", "Rojas", "988", "V-01", "CMVP-1234", "Medicina general");
        Mascota rex = new Mascota("M-001", "Rex", Especie.PERRO, "Labrador", 'm', LocalDate.now().minusYears(3), 25.5);
        Mascota mia = new Mascota("M-002", "Mía", Especie.GATO, "", 'F', LocalDate.now().minusMonths(8), 3.2);
        d.agregarMascota(rex); d.agregarMascota(mia);
        ok(rex.getDueno() == d && d.cantidadMascotas() == 2 && rex.calcularEdad() == 3 && rex.getSexo() == 'M', "dueño-mascota");
        falla(() -> d.agregarMascota(rex), IllegalArgumentException.class, "mascota duplicada");
        Dueno otro = new Dueno("11112222", "Pedro", "Soto", "", "C-002", "", "");
        falla(() -> otro.agregarMascota(mia), IllegalArgumentException.class, "mascota de otro dueño");
        ok(d.buscarMascota("M-002") == mia && d.buscarMascota("X") == null, "buscarMascota");
        ok(d.eliminarMascota("M-002") && mia.getDueno() == null && d.cantidadMascotas() == 1, "eliminarMascota");
        falla(() -> new Dueno("123", "A", "B", "", "C", "", ""), IllegalArgumentException.class, "dni inválido");
        falla(() -> new Mascota("M", "X", Especie.GATO, "", 'Z', LocalDate.now(), 1), IllegalArgumentException.class, "sexo");
        falla(() -> new Mascota("M", "X", Especie.GATO, "", 'M', LocalDate.now().plusDays(1), 1), IllegalArgumentException.class, "fecha futura");
        falla(() -> new Mascota("M", "X", Especie.GATO, "", 'M', LocalDate.now(), 0), IllegalArgumentException.class, "peso");
        HistorialClinico h = rex.getHistorial();
        LocalDate hoy = LocalDate.now();
        h.agregarRegistro(new Vacunacion("R3", hoy.minusDays(10), v, "", "Rabia", "L1", hoy.plusDays(355)));
        h.agregarRegistro(new Consulta("R1", hoy.minusDays(30), v, "", "Control", "Sano", 25));
        h.agregarRegistro(new Consulta("R2", hoy, v, "", "Cojera", "Esguince", 25.5));
        h.agregarRegistro(new Tratamiento("R4", hoy, v, "", "Meloxicam", "1 tab/día", 5));
        falla(() -> h.agregarRegistro(new Consulta("R1", hoy.minusDays(30), v, "", "x", "", 1)), IllegalArgumentException.class, "registro duplicado");
        StringBuilder orden = new StringBuilder();
        for (RegistroClinico r : h.listarCronologico()) orden.append(r.getIdRegistro());
        ok(orden.toString().equals("R1R3R2R4"), "cronológico " + orden);
        ok(h.totalRegistros() == 4 && h.ultimoRegistro().getIdRegistro().equals("R4"), "total/último");
        ok(h.buscarPorFecha(hoy).tamanio() == 2 && h.buscarPorFecha(hoy.minusDays(1)).tamanio() == 0, "buscarPorFecha");
        RegistroClinico ult = h.ultimoRegistro();
        ok(h.eliminarRegistro(ult) && h.totalRegistros() == 3 && h.ultimoRegistro().getIdRegistro().equals("R2"), "deshacer");
        ok(new HistorialClinico().ultimoRegistro() == null, "vacío");
        falla(() -> new Vacunacion("R9", hoy, v, "", "X", "", hoy), IllegalArgumentException.class, "próxima dosis");
        Cita c1 = new Cita("CT-1", hoy, LocalTime.of(9, 0), rex, v, "Control");
        Cita c2 = new Cita("CT-2", hoy, LocalTime.of(8, 30), rex, v, "Vacuna");
        ListaEnlazadaSimple<Cita> citas = new ListaEnlazadaSimple<>();
        citas.insertarFinal(c1); citas.insertarFinal(c2); citas.ordenar();
        ok(citas.obtener(0) == c2, "orden de citas");
        c1.reprogramar(hoy.plusDays(1), LocalTime.of(10, 0));
        c1.marcarEnEspera(); c1.marcarAtendida();
        falla(c1::cancelar, IllegalStateException.class, "cancelar atendida");
        falla(() -> c1.reprogramar(hoy, LocalTime.NOON), IllegalStateException.class, "reprogramar atendida");
        c2.cancelar(); ok(c2.getEstado() == EstadoCita.CANCELADA, "cancelar");
        ColaPrioridad<Turno> fila = new ColaPrioridad<>();
        Turno t1 = new Turno(1, rex, Prioridad.NORMAL, "Control");
        Turno t2 = new Turno(2, rex, Prioridad.EMERGENCIA, "Atropello");
        Turno t3 = new Turno(3, rex, Prioridad.URGENTE, "Vómitos");
        for (Turno t : new Turno[]{t1, t2, t3}) fila.enqueue(t, t.getPrioridad().getNivel());
        ok(fila.dequeue() == t2 && fila.dequeue() == t3 && fila.dequeue() == t1, "fila por prioridad");
        ok(t2.compareTo(t1) < 0 && t3.compareTo(t1) < 0, "compareTo turno");
        AgendaDia ag = new AgendaDia(hoy, 1, LocalTime.of(8, 0), LocalTime.of(18, 0), 30);
        ok(ag.reservar(0, c2) && !ag.reservar(0, new Cita("CT-9", hoy, LocalTime.of(8, 45), rex, v, "X")), "agenda");
        System.out.println("MODELO OK");
    }
}
