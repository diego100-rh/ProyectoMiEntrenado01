package modelo;

import controlador.FuerzaControlador;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class FuerzaControladorTest {

    private static final String MATRICULA_TEST = "25999979090";
    private static final Path RUTA_RUTINAS = Paths.get("rutinas.csv");
    private static final Path RUTA_FUERZA = Paths.get("fuerza.json");

    private Usuario usuarioPrueba;
    private String respaldoFuerzaOriginal;

    @BeforeEach
    void prepararEntorno() throws Exception {
        usuarioPrueba = new Usuario("Tester", MATRICULA_TEST, "1234567911");

        // 1. Respaldamos fuerza.json si existe para no contaminar datos reales
        if (Files.exists(RUTA_FUERZA)) {
            respaldoFuerzaOriginal = Files.readString(RUTA_FUERZA, StandardCharsets.UTF_8);
        } else {
            respaldoFuerzaOriginal = null;
        }

        // 2. Inyectamos una rutina de prueba con un formato compatible con LectorEjerciciosRutina

        String lineaRutinaTest = MATRICULA_TEST + ";@@Lunes (PECHO):@@Press Banca con mancuernas - 3 series x 10 repeticiones (peso libre)\n";
        Files.writeString(
                RUTA_RUTINAS,
                lineaRutinaTest,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        );
    }

    @AfterEach
    void limpiarEntorno() throws Exception {
        // 1. Eliminamos la línea de prueba de rutinas.csv
        if (Files.exists(RUTA_RUTINAS)) {
            List<String> limpias = Files.readAllLines(RUTA_RUTINAS, StandardCharsets.UTF_8)
                    .stream()
                    .filter(linea -> !linea.startsWith(MATRICULA_TEST + ";"))
                    .collect(Collectors.toList());
            Files.write(RUTA_RUTINAS, limpias, StandardCharsets.UTF_8);
        }

        // 2. Restauramos fuerza.json a su estado exacto antes del test
        if (respaldoFuerzaOriginal != null) {
            Files.writeString(RUTA_FUERZA, respaldoFuerzaOriginal, StandardCharsets.UTF_8);
        } else {
            Files.deleteIfExists(RUTA_FUERZA);
        }
    }

    // --- TEST 1: Validación de sesión en el constructor ---
    @Test
    void constructor_UsuarioNulo_LanzaIllegalArgumentException() {
        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            new FuerzaControlador(null);
        });
        assertTrue(ex.getMessage().contains("sesión iniciada"));
    }

    // --- TEST 2: Usuario sin rutina generada ---
    @Test
    void obtenerEjerciciosAsignados_UsuarioSinRutina_LanzaIllegalStateException() {
        Usuario sinRutina = new Usuario("Nuevo", "25999979022", "1234567");
        FuerzaControlador controlador = new FuerzaControlador(sinRutina);

        assertThrows(IllegalStateException.class, controlador::obtenerEjerciciosAsignados);
    }

    // --- TEST 3: Cantidad de series distinta a la de la rutina (3 esperadas, 2 enviadas) ---
    @Test
    void guardarEntrenamiento_CantidadSeriesIncorrecta_LanzaExcepcion() {
        FuerzaControlador controlador = new FuerzaControlador(usuarioPrueba);
        List<LectorEjerciciosRutina.EjercicioRutina> ejercicios = controlador.obtenerEjerciciosAsignados();
        String ejercicioId = ejercicios.get(0).getIdentificador();

        List<String> pesosIncompletos = Arrays.asList("20", "20");
        List<String> repsIncompletas = Arrays.asList("10", "10");

        assertThrows(IllegalArgumentException.class, () -> {
            controlador.guardarEntrenamiento(ejercicioId, pesosIncompletos, repsIncompletas);
        });
    }

    // --- TEST 4: Peso negativo o texto inválido en una serie ---
    @Test
    void guardarEntrenamiento_PesoNegativoONoNumerico_LanzaExcepcion() {
        FuerzaControlador controlador = new FuerzaControlador(usuarioPrueba);
        String ejercicioId = controlador.obtenerEjerciciosAsignados().get(0).getIdentificador();

        List<String> pesosConError = Arrays.asList("20", "-5", "20");
        List<String> repsValidas = Arrays.asList("10", "10", "10");

        assertThrows(IllegalArgumentException.class, () -> {
            controlador.guardarEntrenamiento(ejercicioId, pesosConError, repsValidas);
        });
    }

    // --- TEST 5: Flujo completo exitoso (conexión Controlador -> Modelo -> JSON) ---
    @Test
    void guardarEntrenamiento_DatosValidosConComa_GuardaYRecuperaHistorial() {
        FuerzaControlador controlador = new FuerzaControlador(usuarioPrueba);
        String ejercicioId = controlador.obtenerEjerciciosAsignados().get(0).getIdentificador();

        // Probamos coma decimal ("22,5"), punto ("25.0") y peso corporal ("0")
        List<String> pesos = Arrays.asList("22,5", "25.0", "0");
        List<String> repeticiones = Arrays.asList("10", "8", "12");

        RegistroFuerza guardado = controlador.guardarEntrenamiento(ejercicioId, pesos, repeticiones);

        // Verificamos el modelo retornado
        assertNotNull(guardado);
        assertEquals(MATRICULA_TEST, guardado.getMatricula());
        assertEquals(3, guardado.getSeries().size());
        assertEquals(22.5, guardado.getSeries().get(0).getPeso(), 0.001);

        // Verificamos la persistencia real leyendo desde obtenerHistorial()
        List<RegistroFuerza> historial = controlador.obtenerHistorial(ejercicioId);
        assertFalse(historial.isEmpty());
        assertEquals(1, historial.size());
    }
}