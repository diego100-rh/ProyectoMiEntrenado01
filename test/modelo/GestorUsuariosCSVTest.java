package modelo;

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

public class GestorUsuariosCSVTest {

    private static final Path RUTA_USUARIOS = Paths.get("usuarios.csv");
    private String respaldoUsuariosOriginal;

    @BeforeEach
    void prepararEntorno() throws Exception {
        // Respaldamos usuarios.csv y lo limpiamos temporalmente para aislar la prueba
        if (Files.exists(RUTA_USUARIOS)) {
            respaldoUsuariosOriginal = Files.readString(RUTA_USUARIOS, StandardCharsets.UTF_8);
            Files.delete(RUTA_USUARIOS);
        } else {
            respaldoUsuariosOriginal = null;
        }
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

    @Test
    public void testGuardarYLeerUsuario() {
        // 1. Instanciamos el gestor y usamos una matrícula numérica válida (11 dígitos)
        GestorUsuariosCSV gestor = new GestorUsuariosCSV();
        String matriculaUnica = "25999988881";

        Usuario usuarioPrueba = new Usuario("Estudiante Prueba", matriculaUnica, "clave12345");
        usuarioPrueba.setEdad(20);
        usuarioPrueba.setPeso(70.5);
        usuarioPrueba.setGenero("M");
        usuarioPrueba.setNivel("PRINCIPIANTE");
        usuarioPrueba.setDiasDisponibles("1,2,3,4");

        // 2. Guardamos el usuario en el CSV y leemos el archivo completo
        gestor.guardarUsuario(usuarioPrueba);
        List<Usuario> listaUsuarios = gestor.leerUsuarios();

        // 3. Verificamos que el usuario se haya guardado y leído con sus columnas intactas
        boolean usuarioEncontrado = false;

        for (Usuario u : listaUsuarios) {
            if (u.getMatricula().equals(matriculaUnica)) {
                usuarioEncontrado = true;
                assertEquals("Estudiante Prueba", u.getNombre(), "El nombre no se guardó/leyó bien");
                assertEquals("PRINCIPIANTE", u.getNivel(), "El nivel no se guardó/leyó bien");
                break;
            }
        }

        assertTrue(usuarioEncontrado, "El usuario guardado no apareció al volver a leer el CSV");
    }
}