package modelo;

import java.util.Objects;

public abstract class Persona {

    private final String dni;
    private String nombres;
    private String apellidos;
    private String telefono;

    protected Persona(String dni, String nombres, String apellidos, String telefono) {
        this.dni = Validacion.dni(dni);
        this.nombres = Validacion.texto(nombres, "Los nombres son");
        this.apellidos = Validacion.texto(apellidos, "Los apellidos son");
        this.telefono = Validacion.textoOpcional(telefono);
    }

    public String getDni() {
        return dni;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = Validacion.texto(nombres, "Los nombres son");
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = Validacion.texto(apellidos, "Los apellidos son");
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = Validacion.textoOpcional(telefono);
    }

    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return dni.equals(((Persona) o).dni);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), dni);
    }

    @Override
    public String toString() {
        return getNombreCompleto() + " (DNI " + dni + ")";
    }
}
