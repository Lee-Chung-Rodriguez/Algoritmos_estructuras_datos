package servicio;

import excepciones.PetLifeException;
import java.time.LocalDate;
import java.time.LocalTime;
import modelo.Cita;
import modelo.Consulta;
import modelo.Dueno;
import modelo.Especie;
import modelo.Mascota;
import modelo.Tratamiento;
import modelo.Vacunacion;
import modelo.Veterinario;

public class SistemaPetLife {

    private final GestorDuenos duenos = new GestorDuenos();
    private final GestorMascotas mascotas = new GestorMascotas(duenos);
    private final GestorHistorial historial = new GestorHistorial(mascotas);
    private final GestorVeterinarios veterinarios = new GestorVeterinarios();
    private final GestorCitas citas = new GestorCitas();
    private final GestorFilaEspera fila = new GestorFilaEspera();
    private final GestorReportes reportes = new GestorReportes(mascotas, citas);

    public GestorDuenos getDuenos() {
        return duenos;
    }

    public GestorMascotas getMascotas() {
        return mascotas;
    }

    public GestorHistorial getHistorial() {
        return historial;
    }

    public GestorVeterinarios getVeterinarios() {
        return veterinarios;
    }

    public GestorCitas getCitas() {
        return citas;
    }

    public GestorFilaEspera getFila() {
        return fila;
    }

    public GestorReportes getReportes() {
        return reportes;
    }

    public void cargarDatosDemo() throws PetLifeException {
        LocalDate hoy = LocalDate.now();

        Veterinario luis = new Veterinario("40123456", "Luis", "Rojas", "987000111",
                veterinarios.generarCodigo(), "CMVP-1234", "Medicina general");
        veterinarios.registrar(luis);
        Veterinario maria = new Veterinario("41234567", "María", "Quispe", "987000222",
                veterinarios.generarCodigo(), "CMVP-2345", "Dermatología");
        veterinarios.registrar(maria);
        Veterinario carlos = new Veterinario("42345678", "Carlos", "Vega", "987000333",
                veterinarios.generarCodigo(), "CMVP-3456", "Cirugía");
        veterinarios.registrar(carlos);

        Dueno ana = new Dueno("12345678", "Ana", "Pérez", "999111222",
                duenos.generarCodigo(), "Av. Arequipa 123, Lima", "ana.perez@mail.com");
        duenos.registrar(ana);
        Dueno jorge = new Dueno("23456789", "Jorge", "Salas", "999333444",
                duenos.generarCodigo(), "Jr. Cusco 456, Lima", "");
        duenos.registrar(jorge);
        Dueno rosa = new Dueno("34567890", "Rosa", "Díaz", "999555666",
                duenos.generarCodigo(), "Calle Los Pinos 789, Lima", "rosa.diaz@mail.com");
        duenos.registrar(rosa);

        Mascota rex = new Mascota(mascotas.generarCodigo(), "Rex", Especie.PERRO, "Labrador",
                'M', hoy.minusYears(3), 25.5);
        mascotas.registrar(ana, rex);
        Mascota mia = new Mascota(mascotas.generarCodigo(), "Mía", Especie.GATO, "Siamés",
                'F', hoy.minusYears(2), 3.8);
        mascotas.registrar(ana, mia);
        Mascota toby = new Mascota(mascotas.generarCodigo(), "Toby", Especie.PERRO, "Poodle",
                'M', hoy.minusYears(5), 7.2);
        mascotas.registrar(jorge, toby);
        Mascota kiwi = new Mascota(mascotas.generarCodigo(), "Kiwi", Especie.AVE, "Canario",
                'M', hoy.minusYears(1), 0.03);
        mascotas.registrar(jorge, kiwi);
        Mascota luna = new Mascota(mascotas.generarCodigo(), "Luna", Especie.GATO, "Mestizo",
                'F', hoy.minusYears(1), 3.1);
        mascotas.registrar(rosa, luna);

        historial.registrarVacuna(rex, new Vacunacion(historial.generarId(), hoy.minusDays(60),
                luis, "", "Antirrábica", "L-2291", hoy.plusDays(305)));
        historial.registrarConsulta(rex, new Consulta(historial.generarId(), hoy.minusDays(30),
                luis, "", "Cojera en pata trasera", "Esguince leve", 25.0));
        historial.registrarTratamiento(rex, new Tratamiento(historial.generarId(), hoy.minusDays(30),
                luis, "", "Meloxicam", "1 tableta cada 24 h", 5));
        historial.registrarConsulta(toby, new Consulta(historial.generarId(), hoy.minusDays(10),
                maria, "", "Picazón en orejas", "Otitis externa", 7.1));
        historial.registrarVacuna(mia, new Vacunacion(historial.generarId(), hoy.minusDays(5),
                maria, "", "Triple felina", "L-0873", null));

        citas.programar(new Cita(citas.generarId(), hoy, LocalTime.of(9, 0),
                rex, luis, "Control de rutina"));
        citas.programar(new Cita(citas.generarId(), hoy, LocalTime.of(9, 30),
                mia, maria, "Refuerzo de vacuna"));
        citas.programar(new Cita(citas.generarId(), hoy, LocalTime.of(10, 0),
                toby, luis, "Revisión de oído"));
        citas.programar(new Cita(citas.generarId(), hoy.plusDays(1), LocalTime.of(11, 0),
                luna, carlos, "Evaluación para esterilización"));
    }
}
