package servicio;

import estructuras.lineales.ListaEnlazadaSimple;
import estructuras.lineales.PilaArreglo;
import estructuras.lineales.PilaDinamica;
import excepciones.NoEncontradoException;
import java.util.Objects;
import modelo.Consulta;
import modelo.Mascota;
import modelo.RegistroClinico;
import modelo.Tratamiento;
import modelo.Vacunacion;

public class GestorHistorial {

    public static final int CAPACIDAD_REHACER = 50;

    private final PilaDinamica<AccionRegistro> deshacer = new PilaDinamica<>();
    private final PilaArreglo<AccionRegistro> rehacer = new PilaArreglo<>(CAPACIDAD_REHACER);
    private final GestorMascotas mascotas;
    private int contadorId;

    public GestorHistorial(GestorMascotas mascotas) {
        this.mascotas = Objects.requireNonNull(mascotas);
    }

    public void registrarConsulta(Mascota mascota, Consulta consulta) {
        registrar(mascota, consulta);
    }

    public void registrarTratamiento(Mascota mascota, Tratamiento tratamiento) {
        registrar(mascota, tratamiento);
    }

    public void registrarVacuna(Mascota mascota, Vacunacion vacuna) {
        registrar(mascota, vacuna);
    }

    private void registrar(Mascota mascota, RegistroClinico registro) {
        Objects.requireNonNull(mascota, "La mascota es obligatoria");
        mascota.getHistorial().agregarRegistro(registro);
        deshacer.push(new AccionRegistro(mascota, registro));
        while (!rehacer.estaVacia()) {
            rehacer.pop();
        }
    }

    public ListaEnlazadaSimple<RegistroClinico> consultarHistorial(String codigoMascota)
            throws NoEncontradoException {
        return mascotas.obtenerPorCodigo(codigoMascota).getHistorial().listarCronologico();
    }

    public boolean deshacerUltimoRegistro() {
        if (deshacer.estaVacia()) {
            return false;
        }
        AccionRegistro accion = deshacer.pop();
        boolean eliminado = accion.getMascota().getHistorial().eliminarRegistro(accion.getRegistro());
        if (eliminado && !rehacer.estaLlena()) {
            rehacer.push(accion);
        }
        return eliminado;
    }

    public boolean rehacerUltimoRegistro() {
        if (rehacer.estaVacia()) {
            return false;
        }
        AccionRegistro accion = rehacer.pop();
        accion.getMascota().getHistorial().agregarRegistro(accion.getRegistro());
        deshacer.push(accion);
        return true;
    }

    public AccionRegistro verUltimaAccionRehacer() {
        return rehacer.estaVacia() ? null : rehacer.peek();
    }

    public AccionRegistro verUltimaAccion() {
        return deshacer.estaVacia() ? null : deshacer.peek();
    }

    public String generarId() {
        return String.format("R-%04d", ++contadorId);
    }
}
