package modelo;

import controlador.RegistroControlador;
import datos.GestorUsuariosCSV;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RegistroControladorTest {

    private static final String MATRICULA_TEST = "25999979090";
    private static final Path RUTA_USUARIOS = Paths.get("usuarios.csv");

    private RegistroControlador controlador;
    private String respaldoUsuariosOriginal;

    @BeforeEach
    void prepararEntorno() throws Exception {
        // Respaldamos usuarios.csv completo antes de cada prueba y lo limpiamos para aislar el test
        if (Files.exists(RUTA_USUARIOS)) {
            respaldoUsuariosOriginal = Files.readString(RUTA_USUARIOS, StandardCharsets.UTF_8);
            Files.delete(RUTA_USUARIOS);
        } else {
            respaldoUsuariosOriginal = null;
        }

        // Constructor limpio sin acoplamiento a VistaRegistro
        controlador = new RegistroControlador();
    }

    @AfterEach
    void limpiarEntorno() throws Exception {
        // Restauramos usuarios.csv a su estado original
        if (respaldoUsuariosOriginal != null) {
            Files.writeString(RUTA_USUARIOS, respaldoUsuariosOriginal, StandardCharsets.UTF_8);
        } else {
            Files.deleteIfExists(RUTA_USUARIOS);
        }
    }

    // --- TEST 1: Edad con formato no numérico ---
    @Test
    void procesarRegistro_EdadNoNumerica_RetornaFalse() {
        boolean resultado = controlador.procesarRegistro(
                "Usuario Error", MATRICULA_TEST, "1234",
                "veinte", "1.75", "70.0", "M"
        );

        assertFalse(resultado, "Debe retornar false cuando la edad no es un entero válido.");
    }

    // --- TEST 2: Peso o altura con formato no numérico ---
    @Test
    void procesarRegistro_PesoOAlturaInvalidos_RetornaFalse() {
        boolean pesoInvalido = controlador.procesarRegistro(
                "Usuario Error", MATRICULA_TEST, "1234",
                "20", "1.75", "setenta", "F"
        );

        boolean alturaInvalida = controlador.procesarRegistro(
                "Usuario Error", MATRICULA_TEST, "1234",
                "20", "abc", "65.0", "F"
        );

        assertFalse(pesoInvalido);
        assertFalse(alturaInvalida);
    }

    // --- TEST 3: Uso de coma decimal (comportamiento estricto de Double.parseDouble) ---
    @Test
    void procesarRegistro_PesoConComaDecimal_RetornaFalse() {
        boolean resultado = controlador.procesarRegistro(
                "Usuario Coma", MATRICULA_TEST, "1234",
                "22", "1.80", "75,5", "M"
        );

        assertFalse(resultado, "Double.parseDouble debe rechazar comas decimales.");
    }

    // --- TEST 4: Registro válido y verificación de persistencia real en usuarios.csv ---
    @Test
    void procesarRegistro_DatosValidos_RetornaTrueYGuardaEnCSV() {
        boolean resultado = controlador.procesarRegistro(
                "Tester Registro", MATRICULA_TEST, "claveSegura",
                "21", "1.78", "74.5", "M"
        );

        assertTrue(resultado, "El registro con datos válidos debe retornar true.");

        // Verificamos mediante GestorUsuariosCSV que el usuario quedó escrito y se lee bien
        GestorUsuariosCSV gestor = new GestorUsuariosCSV();
        List<Usuario> usuarios = gestor.leerUsuarios();

        Usuario encontrado = usuarios.stream()
                .filter(u -> MATRICULA_TEST.equals(u.getMatricula()))
                .findFirst()
                .orElse(null);

        assertNotNull(encontrado, "El usuario registrado debe existir en usuarios.csv.");
        assertEquals("Tester Registro", encontrado.getNombre());
        assertEquals(21, encontrado.getEdad());
        assertEquals(74.5, encontrado.getPeso(), 0.001);
        assertEquals("M", encontrado.getGenero());
    }
}