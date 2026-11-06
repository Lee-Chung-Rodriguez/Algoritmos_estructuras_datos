package modelo;

public enum Especie {
    PERRO("Perro"),
    GATO("Gato"),
    AVE("Ave"),
    ROEDOR("Roedor"),
    OTRO("Otro");

    private final String etiqueta;

    Especie(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
