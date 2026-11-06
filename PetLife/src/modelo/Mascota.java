package modelo;

import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;

public class Mascota implements Comparable<Mascota> {

    private final String codigo;
    private String nombre;
    private final Especie especie;
    private String raza;
    private final char sexo;
    private final LocalDate fechaNacimiento;
    private double pesoKg;
    private Dueno dueno;
    private final HistorialClinico historial = new HistorialClinico();

    public Mascota(String codigo, String nombre, Especie especie, String raza,
                   char sexo, LocalDate fechaNacimiento, double pesoKg) {
        this.codigo = Validacion.texto(codigo, "El código de la mascota es");
        this.nombre = Validacion.texto(nombre, "El nombre es");
        this.especie = Validacion.obligatorio(especie, "La especie");
        this.raza = Validacion.textoOpcional(raza);
        char s = Character.toUpperCase(sexo);
        if (s != 'M' && s != 'F') {
            throw new IllegalArgumentException("El sexo debe ser 'M' o 'F'");
        }
        this.sexo = s;
        Validacion.obligatorio(fechaNacimiento, "La fecha de nacimiento");
        if (fechaNacimiento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura");
        }
        this.fechaNacimiento = fechaNacimiento;
        this.pesoKg = Validacion.positivo(pesoKg, "El peso");
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = Validacion.texto(nombre, "El nombre es");
    }

    public Especie getEspecie() {
        return especie;
    }

    public String getRaza() {
        return raza;
    }

    public void setRaza(String raza) {
        this.raza = Validacion.textoOpcional(raza);
    }

    public char getSexo() {
        return sexo;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) {
        this.pesoKg = Validacion.positivo(pesoKg, "El peso");
    }

    public Dueno getDueno() {
        return dueno;
    }

    void setDueno(Dueno dueno) {
        this.dueno = dueno;
    }

    public HistorialClinico getHistorial() {
        return historial;
    }

    public int calcularEdad() {
        return Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }

    @Override
    public int compareTo(Mascota otra) {
        return codigo.compareTo(otra.codigo);
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Mascota m && codigo.equals(m.codigo));
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return nombre + " (" + codigo + ")";
    }
}
