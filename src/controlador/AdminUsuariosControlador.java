package controlador;

import datos.GestorRutinasCSV;
import datos.GestorUsuariosCSV;
import modelo.Rutinas;
import modelo.Usuario;
import java.util.List;

public class AdminUsuariosControlador {
    private GestorUsuariosCSV gestorCSV;
    private GestorRutinasCSV gestorRuntina;

    public AdminUsuariosControlador(){
        this.gestorCSV = new GestorUsuariosCSV();
        this.gestorRuntina = new GestorRutinasCSV();
    }

    public List<Usuario> obtenerTodosLosUsuarios() {
        return gestorCSV.leerUsuarios();
    }

    // --- ELIMINAR ---
    //(true si lo logró, false si falló)
    public boolean eliminarUsuario(String matricula) {
        List<Usuario> usuarios = gestorCSV.leerUsuarios();
        boolean encontrado = false;

        // Busca el usuario por matricula y lo removemos de la lista en memoria
        for (int i = 0; i < usuarios.size(); i++) {
            if (usuarios.get(i).getMatricula().equals(matricula)) {
                usuarios.remove(i);
                encontrado = true;
                break;
            }
        }
        
        if (encontrado) {
            gestorCSV.guardarListaCompletaCSV(usuarios);
            return true;
        }
        return false;

    }
//////////////////////////////////////////////////////////////////////////
    public boolean elimnarRutina(String matricula){
        List<Usuario> usuarios = gestorCSV.leerUsuarios();
        boolean encontrado = false;

        for (int i = 0; i < usuarios.size(); i++) {
            if (usuarios.get(i).getMatricula().equals(matricula)) {
                usuarios.remove(i);
                encontrado = true;
                break;
            }
        }

        if (encontrado) {
            gestorCSV.guardarListaCompletaCSV(usuarios);
            gestorRuntina.eliminarRutina(matricula); // Limpieza en cascada de su rutina
            return true;
        }
        return false;
    }

    // --- GESTIÓN DE RUTINAS / EJERCICIOS ---

    public List<String> obtenerTodasLasRutinas() {
        return gestorRuntina.leerTodasLasRutinas();
    }

    public boolean eliminarRutina(String matricula) {
        return gestorRuntina.eliminarRutina(matricula);
    }
    ////////////////////////////////////////////////////////////////////////////////777

}