package Tests;

import estructuras.arboles.*;
import estructuras.lineales.*;
import java.time.*;
import java.util.*;

public class Prueba {
    static void ok(boolean c, String m) { if (!c) throw new AssertionError(m); }
    public static void main(String[] a) {
        ListaEnlazadaSimple<Integer> l = new ListaEnlazadaSimple<>();
        for (int x : new int[]{5,3,9,1,7}) l.insertarFinal(x);
        l.insertarInicio(0); l.ordenar();
        ok(toList(l).equals(List.of(0,1,3,5,7,9)), "ordenar");
        l.insertarOrdenado(4); l.insertarOrdenado(10); l.insertarOrdenado(-1);
        ok(toList(l).equals(List.of(-1,0,1,3,4,5,7,9,10)), "insertarOrdenado " + toList(l));
        ok(l.eliminar(10) && l.eliminar(-1) && l.eliminar(4) && !l.eliminar(99), "eliminar");
        l.insertarFinal(11); ok(l.obtener(l.tamanio()-1) == 11, "cola tras eliminar");
        l.invertir(); l.insertarFinal(100);
        ok(toList(l).equals(List.of(11,9,7,5,3,1,0,100)), "invertir " + toList(l));
        ok(l.buscar(7) == 7 && l.buscar(8) == null, "buscar");
        ListaEnlazadaSimple<Integer> v = new ListaEnlazadaSimple<>();
        v.insertarFinal(1); v.eliminar(1); v.insertarFinal(2); ok(v.tamanio()==1 && v.obtener(0)==2, "vaciar y reinsertar");
        ListaDoble<String> d = new ListaDoble<>();
        d.insertarFinal("b"); d.insertarFinal("c"); d.insertarInicio("a");
        StringBuilder s = new StringBuilder(); d.recorrerAtras(s::append);
        ok(s.toString().equals("cba"), "atras");
        d.eliminar("b"); d.eliminar("a"); d.eliminar("c"); ok(d.estaVacia(), "doble vacia");
        ListaCircular<String> c = new ListaCircular<>();
        c.insertarFinal("A"); c.insertarFinal("B"); c.insertarFinal("C");
        ok(c.siguienteTurno().equals("A") && c.siguienteTurno().equals("B") && c.siguienteTurno().equals("C") && c.siguienteTurno().equals("A"), "round robin");
        ok(c.eliminar("B") && c.tamanio()==2 && c.buscar("C") != null, "circ eliminar");
        c.eliminar("A"); c.eliminar("C"); ok(c.estaVacia(), "circ vacia");
        for (Pila<Integer> p : List.<Pila<Integer>>of(new PilaArreglo<>(3), new PilaDinamica<>())) {
            p.push(1); p.push(2); p.push(3);
            ok(p.pop()==3 && p.peek()==2 && p.tamanio()==2, "pila");
            p.pop(); p.pop(); ok(p.estaVacia(), "pila vacia");
            try { p.pop(); ok(false, "debio fallar"); } catch (NoSuchElementException e) {}
        }
        PilaArreglo<Integer> pa = new PilaArreglo<>(1); pa.push(1);
        try { pa.push(2); ok(false,"llena"); } catch (IllegalStateException e) {}
        for (Cola<Integer> q : List.<Cola<Integer>>of(new ColaArreglo<>(3), new ColaDinamica<>())) {
            q.enqueue(1); q.enqueue(2); q.enqueue(3);
            ok(q.dequeue()==1, "cola"); q.enqueue(4);
            ok(q.dequeue()==2 && q.dequeue()==3 && q.dequeue()==4 && q.estaVacia(), "cola circular");
        }
        ColaPrioridad<String> cp = new ColaPrioridad<>();
        cp.enqueue("normal1", 2); cp.enqueue("emerg", 0); cp.enqueue("normal2", 2); cp.enqueue("urg", 1);
        ok(toList(cp.listarPorPrioridad()).equals(List.of("emerg","urg","normal1","normal2")), "listar prio");
        ok(cp.tamanio()==4 && cp.dequeue().equals("emerg") && cp.dequeue().equals("urg") && cp.dequeue().equals("normal1"), "prio");
        ABB<Integer> abb = new ABB<>();
        for (int x : new int[]{50,30,70,20,40,60,80}) abb.insertar(x);
        ok(!abb.insertar(40), "duplicado");
        List<Integer> in = new ArrayList<>(), pre = new ArrayList<>(), post = new ArrayList<>();
        abb.inorden(in::add); abb.preorden(pre::add); abb.postorden(post::add);
        ok(in.equals(List.of(20,30,40,50,60,70,80)), "inorden");
        ok(pre.equals(List.of(50,30,20,40,70,60,80)), "preorden");
        ok(post.equals(List.of(20,40,30,60,80,70,50)), "postorden");
        ok(abb.altura()==3 && abb.contarNodos()==7 && abb.minimo()==20 && abb.maximo()==80, "medidas");
        ok(abb.eliminar(50) && abb.eliminar(20) && !abb.eliminar(99), "eliminar abb");
        in.clear(); abb.inorden(in::add); ok(in.equals(List.of(30,40,60,70,80)), "tras eliminar " + in);
        ArbolAVL<Integer> avl = new ArbolAVL<>();
        for (int i = 1; i <= 1000; i++) avl.insertar(i);
        ok(avl.contarNodos()==1000 && avl.altura() <= 10, "avl altura " + avl.altura());
        Random r = new Random(7); Set<Integer> ref = new TreeSet<>();
        ArbolAVL<Integer> av2 = new ArbolAVL<>();
        for (int i = 0; i < 5000; i++) {
            int x = r.nextInt(800);
            if (r.nextBoolean()) { ok(av2.insertar(x) == ref.add(x), "ins"); }
            else { ok(av2.eliminar(x) == ref.remove(x), "del"); }
        }
        in.clear(); av2.inorden(in::add);
        ok(in.equals(new ArrayList<>(ref)), "avl igual a TreeSet");
        ok(av2.altura() <= 1.45 * Math.log(ref.size() + 2) / Math.log(2) + 1, "avl equilibrado");
        System.out.println("TODAS LAS PRUEBAS OK");
    }
    static <T> List<T> toList(Iterable<T> it) { List<T> r = new ArrayList<>(); it.forEach(r::add); return r; }
}
