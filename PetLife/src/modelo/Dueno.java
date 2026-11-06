package modelo;

import estructuras.lineales.ListaEnlazadaSimple;

public class Dueno extends Persona implements Comparable<Dueno> {

    private final String codigoCliente;
    private String direccion;
    private String email;
    private final ListaEnlazadaSimple<Mascota> mascotas = new ListaEnlazadaSimple<>();

    public Dueno(String dni, String nombres, String apellidos, String telefono,
                 String codigoCliente, String direccion, String email) {
        super(dni, nombres, apellidos, telefono);
        this.codigoCliente = Validacion.texto(codigoCliente, "El código de cliente es");
        this.direccion = Validacion.textoOpcional(direccion);
        this.email = Validacion.emailOpcional(email);
    }

    public String getCodigoCliente() {
        return codigoCliente;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = Validacion.textoOpcional(direccion);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = Validacion.emailOpcional(email);
    }

    public ListaEnlazadaSimple<Mascota> getMascotas() {
        return mascotas;
    }

    public int cantidadMascotas() {
        return mascotas.tamanio();
    }

    public void agregarMascota(Mascota mascota) {
        Validacion.obligatorio(mascota, "La mascota");
        if (buscarMascota(mascota.getCodigo()) != null) {
            throw new IllegalArgumentException(
                    "El dueño ya tiene una mascota con código " + mascota.getCodigo());
        }
        if (mascota.getDueno() != null && mascota.getDueno() != this) {
            throw new IllegalArgumentException("La mascota ya pertenece a otro dueño");
        }
        mascotas.insertarFinal(mascota);
        mascota.setDueno(this);
    }

    public Mascota buscarMascota(String codigo) {
        for (Mascota m : mascotas) {
            if (m.getCodigo().equals(codigo)) {
                return m;
            }
        }
        return null;
    }

    public boolean eliminarMascota(String codigo) {
        Mascota mascota = buscarMascota(codigo);
        if (mascota == null) {
            return false;
        }
        mascotas.eliminar(mascota);
        mascota.setDueno(null);
        return true;
    }

    @Override
    public int compareTo(Dueno otro) {
        return getDni().compareTo(otro.getDni());
    }
}
