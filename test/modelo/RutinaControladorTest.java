package modelo;

import controlador.RutinaControlador;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RutinaControladorTest {

    private static final String MATRICULA_TEST = "TEST-RUTINA-999";
    private static final Path RUTA_RUTINAS = Paths.get("rutinas.csv");

    private Usuario usuarioPrueba;
    private String respaldoRutinasOriginal;

    @BeforeEach
    void prepararEntorno() throws Exception {
        usuarioPrueba = new Usuario("TesterRutina", MATRICULA_TEST, "1234");

        // Respaldamos el archivo rutinas.csv completo si existe
        if (Files.exists(RUTA_RUTINAS)) {
            respaldoRutinasOriginal = Files.readString(RUTA_RUTINAS, StandardCharsets.UTF_8);
        } else {
            respaldoRutinasOriginal = null;
        }
    }

    @AfterEach
    void limpiarEntorno() throws Exception {
        // Restauramos rutinas.csv a su estado exacto previo al test
        if (respaldoRutinasOriginal != null) {
            Files.writeString(RUTA_RUTINAS, respaldoRutinasOriginal, StandardCharsets.UTF_8);
        } else {
            Files.deleteIfExists(RUTA_RUTINAS);
        }
    }

    // --- TEST 1: Validación de sesión en constructor ---
    @Test
    void constructor_UsuarioNulo_LanzaIllegalArgumentException() {
        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            new RutinaControlador(null);
        });
        assertTrue(ex.getMessage().contains("sesión iniciada"));
    }

    // --- TEST 2: Cantidad de días distinta a 4 ---
    @Test
    void generarYGuardarRutina_MenosDeCuatroDias_LanzaExcepcion() {
        RutinaControlador controlador = new RutinaControlador(usuarioPrueba);
        List<Integer> tresDias = Arrays.asList(1, 3, 5);

        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            controlador.generarYGuardarRutina(tresDias);
        });
        assertTrue(ex.getMessage().contains("exactamente cuatro días"));
    }

    // --- TEST 3: Días fuera del rango válido (1 a 7) ---
    @Test
    void generarYGuardarRutina_DiaFueraDeRango_LanzaExcepcion() {
        RutinaControlador controlador = new RutinaControlador(usuarioPrueba);
        List<Integer> diasInvalidos = Arrays.asList(1, 2, 5, 8); // 8 no es un día válido

        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            controlador.generarYGuardarRutina(diasInvalidos);
        });
        assertTrue(ex.getMessage().contains("lunes y domingo"));
    }

    // --- TEST 4: Días repetidos ---
    @Test
    void generarYGuardarRutina_DiasRepetidos_LanzaExcepcion() {
        RutinaControlador controlador = new RutinaControlador(usuarioPrueba);
        List<Integer> diasDuplicados = Arrays.asList(1, 1, 4, 6);

        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            controlador.generarYGuardarRutina(diasDuplicados);
        });
        assertTrue(ex.getMessage().contains("deben ser distintos"));
    }

    // --- TEST 5: Flujo exitoso (ordenamiento, persistencia y bloqueo de duplicado) ---
    @Test
    void generarYGuardarRutina_DiasValidosDesordenados_GeneraGuardaYBloqueaReescritura() {
        RutinaControlador controlador = new RutinaControlador(usuarioPrueba);
        // Enviamos los días desordenados (Viernes, Lunes, Domingo, Miércoles)
        List<Integer> diasDesordenados = Arrays.asList(5, 1, 7, 3);

        String rutinaGenerada = controlador.generarYGuardarRutina(diasDesordenados);

        // 1. Verifica que se generó texto de rutina y no mutó la lista original
        assertNotNull(rutinaGenerada);
        assertFalse(rutinaGenerada.isBlank());
        assertEquals(5, diasDesordenados.get(0));

        // 2. Verifica persistencia real leyendo desde el CSV
        String rutinaLeida = controlador.obtenerRutina();
        assertEquals(rutinaGenerada, rutinaLeida);

        // 3. Verifica que no permita generar una segunda rutina si ya existe una
        Exception exDuplicada = assertThrows(IllegalArgumentException.class, () -> {
            controlador.generarYGuardarRutina(Arrays.asList(2, 4, 6, 7));
        });
        assertTrue(exDuplicada.getMessage().contains("Ya tienes una rutina guardada"));
    }
}