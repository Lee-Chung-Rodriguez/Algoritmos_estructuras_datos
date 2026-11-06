package vista;

import servicio.SistemaPetLife;

public class App {

    public static void main(String[] args) {
        SistemaPetLife sistema = new SistemaPetLife();
        new MenuConsola(sistema).ejecutar();
    }
}
