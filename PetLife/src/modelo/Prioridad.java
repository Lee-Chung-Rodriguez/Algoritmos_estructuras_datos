package modelo;

public enum Prioridad {
    EMERGENCIA("Emergencia"),
    URGENTE("Urgente"),
    NORMAL("Normal");

    private final String etiqueta;

    Prioridad(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public int getNivel() {
        return ordinal();
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
