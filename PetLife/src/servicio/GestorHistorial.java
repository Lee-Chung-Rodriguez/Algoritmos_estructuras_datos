package servicio;

import estructuras.lineales.ListaEnlazadaSimple;
import estructuras.lineales.PilaDinamica;
import excepciones.NoEncontradoException;
import java.util.Objects;
import modelo.Consulta;
import modelo.Mascota;
import modelo.RegistroClinico;
import modelo.Tratamiento;
import modelo.Vacunacion;

public class GestorHistorial {

    private final PilaDinamica<AccionRegistro> deshacer = new PilaDinamica<>();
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
        return accion.getMascota().getHistorial().eliminarRegistro(accion.getRegistro());
    }

    public AccionRegistro verUltimaAccion() {
        return deshacer.estaVacia() ? null : deshacer.peek();
    }

    public String generarId() {
        return String.format("R-%04d", ++contadorId);
    }
}
