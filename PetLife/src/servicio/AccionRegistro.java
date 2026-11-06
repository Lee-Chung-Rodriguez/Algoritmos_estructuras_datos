package servicio;

import modelo.Mascota;
import modelo.RegistroClinico;

public final class AccionRegistro {

    private final Mascota mascota;
    private final RegistroClinico registro;

    public AccionRegistro(Mascota mascota, RegistroClinico registro) {
        this.mascota = mascota;
        this.registro = registro;
    }

    public Mascota getMascota() {
        return mascota;
    }

    public RegistroClinico getRegistro() {
        return registro;
    }

    @Override
    public String toString() {
        return registro + " (" + mascota.getNombre() + ")";
    }
}
