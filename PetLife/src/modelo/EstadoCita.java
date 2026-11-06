package modelo;

public enum EstadoCita {
    PROGRAMADA("Programada"),
    EN_ESPERA("En espera"),
    ATENDIDA("Atendida"),
    CANCELADA("Cancelada");

    private final String etiqueta;

    EstadoCita(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
