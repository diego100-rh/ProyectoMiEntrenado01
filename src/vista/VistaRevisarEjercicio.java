package vista;

import javax.swing.*;
import java.awt.*;

public class VistaRevisarEjercicio extends JFrame {

    private JTextArea areaEjercicios;
    private JButton btnCargarEjercicios;
    private JButton btnEliminarPorMatricula;
    private JButton btnVolver;

    public void mostrarVentana() {
        setTitle("Menú de Administración - Ejercicios Disponibles");
        setSize(500, 550);
        setResizable(false);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        Color negroAdmin = new Color(30, 30, 30);
        Color doradoAdmin = new Color(212, 175, 55);
        getContentPane().setBackground(negroAdmin);

        // 1. Barra superior
        JPanel barraSuperior = Herramientas.crearPanel(doradoAdmin, 0, 0, 500, 60);
        JLabel lblTitulo = Herramientas.crearLabels(18, "Panel de Gestión de Ejercicios", 95, 10, 320, 40);
        lblTitulo.setForeground(Color.BLACK);
        barraSuperior.add(lblTitulo);
        add(barraSuperior);

        // 2. Molde central para listar los ejercicios/rutinas de los usuarios
        areaEjercicios = new JTextArea();
        areaEjercicios.setEditable(false);
        areaEjercicios.setBackground(new Color(45, 45, 45));
        areaEjercicios.setForeground(Color.WHITE);
        areaEjercicios.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaEjercicios.setText("Presione 'Ver Ejercicios' para cargar los registros disponibles...");

        JScrollPane scrollPane = new JScrollPane(areaEjercicios);
        scrollPane.setBounds(40, 80, 420, 270);
        add(scrollPane);

        // 3. Botones de acción (esqueleto listo para conectar al controlador)
        btnCargarEjercicios = Herramientas.crearBoton(
                "Ver Ejercicios", 40, 370, 200, 40, e -> btnCargarEjerciciosAccion()
        );
        btnEliminarPorMatricula = Herramientas.crearBoton(
                "Eliminar por Matrícula", 260, 370, 200, 40, e -> btnEliminarPorMatriculaAccion()
        );
        btnVolver = Herramientas.crearBoton(
                "Volver", 150, 435, 200, 40, e -> dispose()
        );

        add(btnCargarEjercicios);
        add(btnEliminarPorMatricula);
        add(btnVolver);

        // 4.después de agregar todos los componentes
        setVisible(true);
    }

    public void btnCargarEjerciciosAccion() {
        // Aquí luego llamarás al controlador para traer las rutinas/ejercicios por usuario
        // Ejemplo de cómo se verá el molde en pantalla:
        areaEjercicios.setText(
                "=== EJERCICIOS REGISTRADOS POR USUARIO ===\n\n"
                        + "Matrícula: [Pendiente de conexión con Controlador]\n"
                        + "Ejercicios asignados: ...\n"
        );
    }

    public void btnEliminarPorMatriculaAccion() {
        String matricula = JOptionPane.showInputDialog(
                this,
                "Ingrese la matrícula del usuario cuyos ejercicios desea eliminar:",
                "Eliminar Ejercicios",
                JOptionPane.QUESTION_MESSAGE
        );

        if (matricula != null && !matricula.trim().isEmpty()) {
            // Aquí conectarás después el método del controlador de administración
            JOptionPane.showMessageDialog(
                    this,
                    "Listo para conectar eliminación de ejercicios para matrícula: " + matricula.trim(),
                    "Esqueleto MVC",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }
}
