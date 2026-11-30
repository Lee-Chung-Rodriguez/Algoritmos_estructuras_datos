package Tests;

import estructuras.arboles.ArbolGeneral;
import estructuras.estaticas.OperacionesArreglo;
import estructuras.estaticas.OperacionesMatriz;
import estructuras.lineales.ColaArreglo;
import estructuras.lineales.ListaEnlazadaSimple;
import java.time.LocalDate;
import java.util.*;
import modelo.*;
import servicio.*;

public class PruebaAlgoritmosNuevos {
    static void ok(boolean c, String m) { if (!c) throw new AssertionError(m); }

    public static void main(String[] a) throws Exception {
        // Arreglos
        Integer[] x = {1, 4, 9}, y = {2, 4, 10, 11};
        ok(Arrays.equals(OperacionesArreglo.fusionar(x, y), new Integer[]{1, 2, 4, 4, 9, 10, 11}), "fusionar");
        ok(OperacionesArreglo.fusionar(new Integer[0], y).length == 4, "fusionar vacio");
        Integer[] c = OperacionesArreglo.copiar(y, 2);
        ok(Arrays.equals(c, new Integer[]{2, 4}) && c != y, "copiar");
        ok(OperacionesArreglo.sonIguales(x, new Integer[]{1, 4, 9}) && !OperacionesArreglo.sonIguales(x, y)
                && !OperacionesArreglo.sonIguales(x, new Integer[]{1, 4, 8}), "sonIguales");
        // Matriz
        Integer[][] m = {{1, 2, 3}, {4, 5, 6}};
        Integer[][] t = OperacionesMatriz.transponer(m, Integer.class);
        ok(t.length == 3 && t[0].length == 2 && t[2][0] == 3 && t[1][1] == 5 && t[0][1] == 4, "transponer");
        // Árbol general
        ArbolGeneral<String> g = new ArbolGeneral<>("R");
        var h1 = g.agregarHijo(g.getRaiz(), "A"); var h2 = g.agregarHijo(g.getRaiz(), "B");
        g.agregarHijo(h1, "A1"); g.agregarHijo(h1, "A2"); g.agregarHijo(h2, "B1");
        StringBuilder pro = new StringBuilder(), anc = new StringBuilder();
        g.recorrerProfundidad((d, n) -> pro.append(d));
        g.recorrerAnchura((d, n) -> anc.append(d).append(n));
        ok(pro.toString().equals("RAA1A2BB1"), "profundidad " + pro);
        ok(anc.toString().equals("R0A1B1A12A22B12"), "anchura " + anc);
        ok(g.altura() == 3 && g.contarNodos() == 6 && g.buscarHijo(g.getRaiz(), "B") == h2 && g.buscarHijo(g.getRaiz(), "Z") == null, "arbol general");
        // Cola circular
        ColaArreglo<Integer> q = new ColaArreglo<>(3);
        q.enqueue(1); q.enqueue(2); q.enqueue(3); q.dequeue(); q.enqueue(4);
        List<Integer> l = new ArrayList<>(); for (int v : q) l.add(v);
        ok(l.equals(List.of(2, 3, 4)), "iterador cola circular " + l);
        // ordenar(Comparator)
        ListaEnlazadaSimple<String> ls = new ListaEnlazadaSimple<>();
        for (String s : new String[]{"pera", "fig", "manzana", "uva"}) ls.insertarFinal(s);
        ls.ordenar(Comparator.comparingInt(String::length)); ls.insertarFinal("kiwi");
        List<String> r = new ArrayList<>(); for (String s : ls) r.add(s);
        ok(r.equals(List.of("fig", "uva", "pera", "manzana", "kiwi")), "ordenar comparator " + r);

        // Servicios integrados
        SistemaPetLife sis = new SistemaPetLife();
        sis.cargarDatosDemo();
        // Dueños con índice AVL
        ok(sis.getDuenos().buscarPorDni("12345678").getNombres().equals("Ana"), "buscar dueno");
        ok(sis.getDuenos().buscarPorDni("00000000") == null && sis.getDuenos().buscarPorDni(null) == null, "dueno inexistente");
        var ordenados = sis.getDuenos().listarOrdenadosPorApellido();
        StringBuilder ap = new StringBuilder(); for (Dueno d : ordenados) ap.append(d.getApellidos()).append(",");
        ok(ap.toString().equals("Díaz,Pérez,Salas,"), "orden apellido " + ap);
        // Rosa tiene mascota Luna -> no se puede eliminar; eliminar Luna y luego Rosa
        try { sis.getDuenos().eliminar("34567890"); ok(false, "debio fallar"); } catch (IllegalStateException e) { }
        ok(sis.getDuenos().buscarPorDni("34567890") != null, "sigue en indice");
        sis.getMascotas().eliminar("M-005");
        ok(sis.getDuenos().eliminar("34567890") && sis.getDuenos().buscarPorDni("34567890") == null && sis.getDuenos().cantidad() == 2, "eliminar dueno e indice");
        // Rehacer
        Mascota rex = sis.getMascotas().obtenerPorCodigo("M-001");
        int antes = rex.getHistorial().totalRegistros();
        sis.getHistorial().registrarConsulta(rex, new Consulta(sis.getHistorial().generarId(), LocalDate.now(), sis.getVeterinarios().obtener(0), "", "motivo", "dx", 25.0));
        ok(sis.getHistorial().deshacerUltimoRegistro() && rex.getHistorial().totalRegistros() == antes, "deshacer");
        ok(sis.getHistorial().verUltimaAccionRehacer() != null, "hay rehacer");
        ok(sis.getHistorial().rehacerUltimoRegistro() && rex.getHistorial().totalRegistros() == antes + 1, "rehacer");
        ok(!sis.getHistorial().rehacerUltimoRegistro(), "rehacer vacio");
        sis.getHistorial().deshacerUltimoRegistro();
        sis.getHistorial().registrarConsulta(rex, new Consulta(sis.getHistorial().generarId(), LocalDate.now(), sis.getVeterinarios().obtener(0), "", "otro", "dx", 25.0));
        ok(sis.getHistorial().verUltimaAccionRehacer() == null, "nuevo registro limpia rehacer");
        // Fila: últimos atendidos (máximo 5)
        Mascota[] ms = {sis.getMascotas().obtenerPorCodigo("M-001"), sis.getMascotas().obtenerPorCodigo("M-002"), sis.getMascotas().obtenerPorCodigo("M-003"), sis.getMascotas().obtenerPorCodigo("M-004")};
        for (int i = 0; i < 7; i++) {
            Mascota mm = ms[i % 4];
            sis.getFila().registrarLlegada(mm, Prioridad.NORMAL, "m" + i);
            sis.getFila().atenderSiguiente();
        }
        var rec = sis.getFila().ultimosAtendidos();
        ok(rec.tamanio() == 5, "recientes max 5: " + rec.tamanio());
        ok(rec.obtener(4).getMotivo().equals("m6") && rec.obtener(0).getMotivo().equals("m2"), "orden recientes");
        // Reportes
        String comp = sis.getReportes().compararVeterinarios(sis.getVeterinarios().obtener(0), sis.getVeterinarios().obtener(1), LocalDate.now());
        ok(comp.contains("Mismos horarios ocupados: no") && comp.indexOf("09:00") < comp.indexOf("09:30") && comp.indexOf("09:30") < comp.indexOf("10:00"), "comparar\n" + comp);
        String ocu = sis.getReportes().ocupacionDelDia(LocalDate.now(), sis.getVeterinarios().listar());
        ok(ocu.contains("09:00 X") && ocu.contains("08:00 .") , "ocupacion\n" + ocu);
        ok(sis.getReportes().ocupacionDelDia(LocalDate.now().plusDays(30), sis.getVeterinarios().listar()).contains("No hay citas"), "sin agenda");
        String tax = sis.getReportes().taxonomiaDeMascotas();
        ok(tax.contains("Perro") && tax.contains("Labrador") && tax.contains("M-001 Rex") && tax.contains("Altura: 4"), "taxonomia\n" + tax);
        String avl = sis.getReportes().indiceMascotasAVL();
        ok(avl.contains("Mínimo: M-001") && avl.contains("Máximo: M-004") && avl.contains("Mascotas: 4") && avl.contains("Inorden  : M-001 M-002 M-003 M-004"), "avl\n" + avl);
        System.out.println(comp); System.out.println(ocu); System.out.println(tax); System.out.println(avl);
        System.out.println("ALGORITMOS NUEVOS OK");
    }
}
