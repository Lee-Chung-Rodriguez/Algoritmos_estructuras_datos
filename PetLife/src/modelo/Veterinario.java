package modelo;

public class Veterinario extends Persona {

    private final String codigo;
    private final String nroColegiatura;
    private String especialidad;
    private int indiceAgenda = -1;

    public Veterinario(String dni, String nombres, String apellidos, String telefono,
                       String codigo, String nroColegiatura, String especialidad) {
        super(dni, nombres, apellidos, telefono);
        this.codigo = Validacion.texto(codigo, "El código del veterinario es");
        this.nroColegiatura = Validacion.texto(nroColegiatura, "El número de colegiatura es");
        this.especialidad = Validacion.textoOpcional(especialidad);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNroColegiatura() {
        return nroColegiatura;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = Validacion.textoOpcional(especialidad);
    }

    public int getIndiceAgenda() {
        return indiceAgenda;
    }

    public void setIndiceAgenda(int indiceAgenda) {
        this.indiceAgenda = indiceAgenda;
    }

    @Override
    public String toString() {
        return "Dr(a). " + getNombreCompleto();
    }
}
