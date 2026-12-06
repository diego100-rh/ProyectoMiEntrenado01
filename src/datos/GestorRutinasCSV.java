package datos;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Guarda y recupera las rutinas en rutinas.csv.
 * Cada rutina se identifica mediante la matrícula del usuario.
 */

public class GestorRutinasCSV {
    private final String RUTA_ARCHIVO = "rutinas.csv";
    private final String DELIMITADOR = ";";

    // Añade una rutina al CSV y reemplaza los saltos de línea por @@.
    public void guardarRutina(String matricula, String rutinaCompleta) {
        // Reemplazamos saltos de línea para que todo quepa
        String rutinaParaCSV = rutinaCompleta.replace("\n", "@@");

        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(RUTA_ARCHIVO, true))) {
            escritor.write(matricula + DELIMITADOR + rutinaParaCSV);
            escritor.newLine();
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar la rutina.", e);
        }
    }

    // Recupera la primera rutina de la matrícula indicada.
   // Restaura los saltos de línea y devuelve null si no encuentra una rutina.
    public String leerRutina(String matricula) {
        try (BufferedReader lector =
                     new BufferedReader(new FileReader(RUTA_ARCHIVO))) {

            String linea;

            while ((linea = lector.readLine()) != null) {
                String[] datos = linea.split(DELIMITADOR, 2);

                if (datos.length == 2 && datos[0].equals(matricula)) {
                    return datos[1].replace("@@", "\n");
                }
            }

        } catch (FileNotFoundException e) {
            return null;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer la rutina.", e);
        }

        return null;
    }
////// Recupera todas las rutinas registradas en el CSV (para el panel de administración)//////////////////////////
    public List<String> leerTodasLasRutinas() {
        List<String> listaRutinas = new ArrayList<>();

        try (BufferedReader lector = new BufferedReader(new FileReader(RUTA_ARCHIVO))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                if (linea.isBlank()) continue;

                String[] datos = linea.split(DELIMITADOR, 2);
                if (datos.length == 2) {
                    String bloque = "Matrícula: " + datos[0] + "\n"
                            + datos[1].replace("@@", "\n");
                    listaRutinas.add(bloque);
                }
            }
        } catch (FileNotFoundException e) {
            return listaRutinas; // Retorna lista vacía si aún no existe el archivo
        } catch (IOException e) {
            throw new IllegalStateException("No se pudieron leer las rutinas.", e);
        }

        return listaRutinas;
    }

    // Elimina la rutina asociada a una matrícula reescribiendo el archivo sin esa fila.
    public boolean eliminarRutina(String matricula) {
        if (matricula == null || matricula.isBlank()) {
            return false;
        }

        List<String> lineasConservadas = new ArrayList<>();
        boolean eliminado = false;

        try (BufferedReader lector = new BufferedReader(new FileReader(RUTA_ARCHIVO))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                String[] datos = linea.split(DELIMITADOR, 2);
                if (datos.length >= 1 && datos[0].equals(matricula.trim())) {
                    eliminado = true; // Omitimos esta línea para borrarla
                } else {
                    lineasConservadas.add(linea);
                }
            }
        } catch (FileNotFoundException e) {
            return false;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer el archivo de rutinas.", e);
        }

        // Solo reescribimos el archivo si realmente se encontró y quitó la matrícula
        if (eliminado) {
            try (BufferedWriter escritor = new BufferedWriter(new FileWriter(RUTA_ARCHIVO, false))) {
                for (String linea : lineasConservadas) {
                    escritor.write(linea);
                    escritor.newLine();
                }
            } catch (IOException e) {
                throw new IllegalStateException("No se pudo actualizar el archivo de rutinas.", e);
            }
        }
        return eliminado;
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    }
}
