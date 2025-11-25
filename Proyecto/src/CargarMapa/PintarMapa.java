//package CargarMapa;
//
//import Modelo.*;
//import javax.swing.*;
//import java.awt.*;
//
 ///**
// * Clase encargada de crear y actualizar la representación visual de la matriz
// * del ecosistema
// */
//public class PintarMapa {
//
//    // Matriz visual de JLabels (10x10)
//    private JLabel[][] celdas;
//
//    // Tamaño de cada celda en píxeles
//    private static final int TAMANO_CELDA = 50;
//
//    // Colores del ecosistema
//    private static final Color COLOR_FONDO_VACIO = new Color(34, 139, 34); // Verde bosque
//    private static final Color COLOR_PRESA = new Color(255, 215, 0); // Dorado
//    private static final Color COLOR_DEPREDADOR = new Color(220, 20, 60); // Rojo carmesí
//    private static final Color COLOR_CARRONERO = new Color(255, 140, 0); // Naranja oscuro
//    private static final Color COLOR_BORDE = new Color(0, 100, 0); // Verde oscuro
//    private static final Color COLOR_MUTACION = new Color(255, 0, 255); // Magenta
//
//    /**
//     * Constructor
//     */
//    public PintarMapa() {
//        this.celdas = new JLabel[10][10];
//    }
//
//    /**
//     * Inicializa la matriz visual 10x10 dentro de un JPanel
//     *
//     * @param panel El panel donde se dibujará la matriz
//     */
//    public void inicializarMatriz(JPanel panel) {
//        // Limpiar el panel
//        panel.removeAll();
//
//        // Configurar el panel con GridLayout 10x10
//        panel.setLayout(new GridLayout(10, 10, 2, 2)); // 2px de espacio entre celdas
//        panel.setBackground(COLOR_BORDE);
//
//        // Crear la matriz de JLabels
//        for (int i = 0; i < 10; i++) {
//            for (int j = 0; j < 10; j++) {
//                JLabel celda = crearCelda(i, j);
//                celdas[i][j] = celda;
//                panel.add(celda);
//            }
//        }
//
//        panel.revalidate();
//        panel.repaint();
//    }
//
//    /**
//     * Crea una celda individual (JLabel) con configuración por defecto
//     */
//    private JLabel crearCelda(int i, int j) {
//        JLabel celda = new JLabel();
//        celda.setPreferredSize(new Dimension(TAMANO_CELDA, TAMANO_CELDA));
//        celda.setOpaque(true);
//        celda.setBackground(COLOR_FONDO_VACIO); // Fondo verde por defecto
//        celda.setHorizontalAlignment(SwingConstants.CENTER);
//        celda.setVerticalAlignment(SwingConstants.CENTER);
//        celda.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1));
//        celda.setFont(new Font("Arial", Font.BOLD, 14));
//
//        // Opcional: Mostrar coordenadas para debugging
//        // celda.setText(i + "," + j);
//        // celda.setForeground(Color.WHITE);
//        // celda.setFont(new Font("Arial", Font.PLAIN, 8));
//        return celda;
//    }
//
//    /**
//     * Actualiza la matriz visual con el estado actual del ecosistema
//     *
//     * @param ecosistema El ecosistema a mostrar
//     */
//    public void actualizarMatriz(Ecosistema ecosistema) {
//        if (ecosistema == null || ecosistema.getMatriz() == null) {
//            limpiarMatriz();
//            return;
//        }
//
//        Celda[][] matriz = ecosistema.getMatriz();
//
//        for (int i = 0; i < 10; i++) {
//            for (int j = 0; j < 10; j++) {
//                Celda celda = matriz[i][j];
//                JLabel labelCelda = celdas[i][j];
//
//                if (celda.estaVacia()) {
//                    pintarCeldaVacia(labelCelda);
//                } else {
//                    pintarCeldaConAnimal(labelCelda, celda.getContenido());
//                }
//            }
//        }
//    }
//
//    /**
//     * Pinta una celda como vacía (fondo verde)
//     */
//    private void pintarCeldaVacia(JLabel celda) {
//        celda.setBackground(COLOR_FONDO_VACIO);
//        celda.setText("");
//        celda.setIcon(null);
//        celda.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1));
//    }
//
//    /**
//     * Pinta una celda con un animal
//     */
//    private void pintarCeldaConAnimal(JLabel celda, Animal animal) {
//        if (animal instanceof Presa) {
//            celda.setBackground(COLOR_PRESA);
//            celda.setText("P");
//            celda.setForeground(Color.BLACK);
//        } else if (animal instanceof Depredador) {
//            celda.setBackground(COLOR_DEPREDADOR);
//            celda.setText("D");
//            celda.setForeground(Color.WHITE);
//        } else if (animal instanceof TerceraEspecie) {
//            celda.setBackground(COLOR_CARRONERO);
//            celda.setText("C");
//            celda.setForeground(Color.WHITE);
//        }
//
//        // Indicador de mutación (borde morado)
//        if (animal.isEstaMutado()) {
//            celda.setBorder(BorderFactory.createLineBorder(COLOR_MUTACION, 3));
//        } else {
//            celda.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1));
//        }
//    }
//
//    /**
//     * Limpia la matriz dejándola toda verde (sin animales)
//     */
//    public void limpiarMatriz() {
//        for (int i = 0; i < 10; i++) {
//            for (int j = 0; j < 10; j++) {
//                if (celdas[i][j] != null) {
//                    pintarCeldaVacia(celdas[i][j]);
//                }
//            }
//        }
//    }
//
//    /**
//     * Pinta una celda específica en una posición dada
//     *
//     * @param x Posición X
//     * @param y Posición Y
//     * @param animal El animal a pintar (o null para vacío)
//     */
//    public void pintarCelda(int x, int y, Animal animal) {
//        if (x < 0 || x >= 10 || y < 0 || y >= 10) {
//            return; // Posición fuera de rango
//        }
//
//        JLabel celda = celdas[x][y];
//
//        if (animal == null) {
//            pintarCeldaVacia(celda);
//        } else {
//            pintarCeldaConAnimal(celda, animal);
//        }
//    }
//
//    /**
//     * Obtiene el color de fondo para una celda vacía
//     */
//    public static Color getColorFondoVacio() {
//        return COLOR_FONDO_VACIO;
//    }
//
//    /**
//     * Obtiene el color para presas
//     */
//    public static Color getColorPresa() {
//        return COLOR_PRESA;
//    }
//
//    /**
//     * Obtiene el color para depredadores
//     */
//    public static Color getColorDepredador() {
//        return COLOR_DEPREDADOR;
//    }
//
//    /**
//     * Obtiene el color para carroñeros
//     */
//    public static Color getColorCarronero() {
//        return COLOR_CARRONERO;
//    }
//
//    /**
//     * Cambia el color de fondo de toda la matriz Útil para cambiar el tema del
//     * ecosistema
//     *
//     * @param nuevoColor El nuevo color de fondo
//     */
//    public void cambiarColorFondo(Color nuevoColor) {
//        for (int i = 0; i < 10; i++) {
//            for (int j = 0; j < 10; j++) {
//                if (celdas[i][j] != null && celdas[i][j].getText().isEmpty()) {
//                    celdas[i][j].setBackground(nuevoColor);
//                }
//            }
//        }
//    }
//
//    /**
//     * Obtiene la matriz de celdas (útil para animaciones o efectos)
//     */
//    public JLabel[][] getCeldas() {
//        return celdas;
//    }
//
//    /**
//     * Resalta una celda específica (útil para debugging o tutoriales)
//     *
//     * @param x Posición X
//     * @param y Posición Y
//     * @param resaltar true para resaltar, false para quitar el resaltado
//     */
//    public void resaltarCelda(int x, int y, boolean resaltar) {
//        if (x < 0 || x >= 10 || y < 0 || y >= 10) {
//            return;
//        }
//
//        JLabel celda = celdas[x][y];
//
//        if (resaltar) {
//            celda.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 4));
//        } else {
//            celda.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1));
//        }
//    }
//
//    /**
//     * Obtiene información de una celda en formato String Útil para tooltips o
//     * información adicional
//     */
//    public String obtenerInfoCelda(int x, int y, Ecosistema ecosistema) {
//        if (x < 0 || x >= 10 || y < 0 || y >= 10 || ecosistema == null) {
//            return "Posición inválida";
//        }
//
//        Celda celda = ecosistema.getMatriz()[x][y];
//
//        if (celda.estaVacia()) {
//            return "Celda vacía [" + x + "," + y + "]";
//        } else {
//            Animal animal = celda.getContenido();
//            return animal.toString();
//        }
//    }
//} 


package CargarMapa;

import Modelo.*;
import javax.swing.*;
import java.awt.*;
import java.net.URL;

/**
 * Clase encargada de crear y actualizar la representación visual de la matriz del ecosistema
 */
public class PintarMapa {

    // Matriz visual de JLabels (10x10)
    private JLabel[][] celdas;

    // Tamaño de cada celda en píxeles
    private static final int TAMANO_CELDA = 50;

    // Colores del ecosistema
    private static final Color COLOR_FONDO_VACIO = new Color(34, 139, 34); // Verde bosque
    private static final Color COLOR_BORDE = new Color(0, 100, 0); // Verde oscuro
    private static final Color COLOR_MUTACION = new Color(255, 0, 255); // Magenta

    // Iconos de los animales
    private ImageIcon iconoPresa;
    private ImageIcon iconoDepredador;
    private ImageIcon iconoCarronero;

    /**
     * Constructor
     */
    public PintarMapa() {
        this.celdas = new JLabel[10][10];
        cargarImagenes();
    }

    /**
     * Carga las imágenes de los animales
     */
    private void cargarImagenes() {
        try {
            // Intentar cargar desde carpeta imagenes/
            iconoPresa = cargarImagen("imagenes/presa.png");
            iconoDepredador = cargarImagen("imagenes/depredador.png");
            iconoCarronero = cargarImagen("imagenes/carronero.png");

            System.out.println("✅ Imágenes cargadas correctamente");
        } catch (Exception e) {
            System.err.println("⚠️ No se pudieron cargar las imágenes, usando modo texto");
            iconoPresa = null;
            iconoDepredador = null;
            iconoCarronero = null;
        }
    }

    /**
     * Carga y escala una imagen
     */
    private ImageIcon cargarImagen(String ruta) {
        try {
            // Intentar cargar desde file system
            ImageIcon icono = new ImageIcon(ruta);

            // Si la imagen no se cargó, intentar desde resources
            if (icono.getIconWidth() <= 0) {
                URL url = getClass().getClassLoader().getResource(ruta);
                if (url != null) {
                    icono = new ImageIcon(url);
                }
            }

            // Escalar imagen al tamaño de la celda
            if (icono.getIconWidth() > 0) {
                Image img = icono.getImage();
                Image imgEscalada = img.getScaledInstance(TAMANO_CELDA - 4, TAMANO_CELDA - 4, Image.SCALE_SMOOTH);
                return new ImageIcon(imgEscalada);
            }
        } catch (Exception e) {
            System.err.println("Error cargando imagen: " + ruta);
        }
        return null;
    }

    /**
     * Inicializa la matriz visual 10x10 dentro de un JPanel
     *
     * @param panel El panel donde se dibujará la matriz
     */
    public void inicializarMatriz(JPanel panel) {
        // Limpiar el panel
        panel.removeAll();

        // Configurar el panel con GridLayout 10x10
        panel.setLayout(new GridLayout(10, 10, 2, 2)); // 2px de espacio entre celdas
        panel.setBackground(COLOR_BORDE);

        // Crear la matriz de JLabels
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                JLabel celda = crearCelda(i, j);
                celdas[i][j] = celda;
                panel.add(celda);
            }
        }

        panel.revalidate();
        panel.repaint();
    }

    /**
     * Crea una celda individual (JLabel) con configuración por defecto
     */
    private JLabel crearCelda(int i, int j) {
        JLabel celda = new JLabel();
        celda.setPreferredSize(new Dimension(TAMANO_CELDA, TAMANO_CELDA));
        celda.setOpaque(true);
        celda.setBackground(COLOR_FONDO_VACIO); // Fondo verde por defecto
        celda.setHorizontalAlignment(SwingConstants.CENTER);
        celda.setVerticalAlignment(SwingConstants.CENTER);
        celda.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1));
        celda.setFont(new Font("Arial", Font.BOLD, 14));

        return celda;
    }

    /**
     * Actualiza la matriz visual con el estado actual del ecosistema
     *
     * @param ecosistema El ecosistema a mostrar
     */
    public void actualizarMatriz(Ecosistema ecosistema) {
        if (ecosistema == null || ecosistema.getMatriz() == null) {
            limpiarMatriz();
            return;
        }

        Celda[][] matriz = ecosistema.getMatriz();

        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                Celda celda = matriz[i][j];
                JLabel labelCelda = celdas[i][j];

                if (celda.estaVacia()) {
                    pintarCeldaVacia(labelCelda);
                } else {
                    pintarCeldaConAnimal(labelCelda, celda.getContenido());
                }
            }
        }
    }

    /**
     * Pinta una celda como vacía (fondo verde)
     */
    private void pintarCeldaVacia(JLabel celda) {
        celda.setBackground(COLOR_FONDO_VACIO);
        celda.setText("");
        celda.setIcon(null);
        celda.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1));
    }

    /**
     * Pinta una celda con un animal (usando imagen si está disponible)
     */
    private void pintarCeldaConAnimal(JLabel celda, Animal animal) {
        // Limpiar fondo
        celda.setBackground(COLOR_FONDO_VACIO);

        if (animal instanceof Cadaver) {
            celda.setIcon(null);
            celda.setText("✕"); // O usa "💀" si soporta unicode
            celda.setForeground(new Color(139, 69, 19)); // Marrón
            celda.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1));
            return;
        }

        // Intentar usar imagen, si no existe usar texto
        if (animal instanceof Presa) {
            if (iconoPresa != null) {
                celda.setIcon(iconoPresa);
                celda.setText("");
            } else {
                celda.setIcon(null);
                celda.setText("P");
                celda.setForeground(new Color(255, 215, 0)); // Dorado
            }
        } else if (animal instanceof Depredador) {
            if (iconoDepredador != null) {
                celda.setIcon(iconoDepredador);
                celda.setText("");
            } else {
                celda.setIcon(null);
                celda.setText("D");
                celda.setForeground(new Color(220, 20, 60)); // Rojo
            }
        } else if (animal instanceof TerceraEspecie) {
            if (iconoCarronero != null) {
                celda.setIcon(iconoCarronero);
                celda.setText("");
            } else {
                celda.setIcon(null);
                celda.setText("C");
                celda.setForeground(new Color(255, 140, 0)); // Naranja
            }
        }

        // Indicador de mutación (borde morado)
        if (animal.isEstaMutado()) {
            celda.setBorder(BorderFactory.createLineBorder(COLOR_MUTACION, 3));
        } else {
            celda.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1));
        }
    }

    /**
     * Limpia la matriz dejándola toda verde (sin animales)
     */
    public void limpiarMatriz() {
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                if (celdas[i][j] != null) {
                    pintarCeldaVacia(celdas[i][j]);
                }
            }
        }
    }

    /**
     * Pinta una celda específica en una posición dada
     *
     * @param x Posición X
     * @param y Posición Y
     * @param animal El animal a pintar (o null para vacío)
     */
    public void pintarCelda(int x, int y, Animal animal) {
        if (x < 0 || x >= 10 || y < 0 || y >= 10) {
            return; // Posición fuera de rango
        }

        JLabel celda = celdas[x][y];

        if (animal == null) {
            pintarCeldaVacia(celda);
        } else {
            pintarCeldaConAnimal(celda, animal);
        }
    }

    /**
     * Obtiene el color de fondo para una celda vacía
     */
    public static Color getColorFondoVacio() {
        return COLOR_FONDO_VACIO;
    }

    /**
     * Cambia el color de fondo de toda la matriz
     *
     * @param nuevoColor El nuevo color de fondo
     */
    public void cambiarColorFondo(Color nuevoColor) {
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                if (celdas[i][j] != null && celdas[i][j].getIcon() == null && celdas[i][j].getText().isEmpty()) {
                    celdas[i][j].setBackground(nuevoColor);
                }
            }
        }
    }

    /**
     * Obtiene la matriz de celdas
     */
    public JLabel[][] getCeldas() {
        return celdas;
    }

    /**
     * Resalta una celda específica
     */
    public void resaltarCelda(int x, int y, boolean resaltar) {
        if (x < 0 || x >= 10 || y < 0 || y >= 10) {
            return;
        }

        JLabel celda = celdas[x][y];

        if (resaltar) {
            celda.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 4));
        } else {
            celda.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1));
        }
    }

    /**
     * Obtiene información de una celda en formato String
     */
    public String obtenerInfoCelda(int x, int y, Ecosistema ecosistema) {
        if (x < 0 || x >= 10 || y < 0 || y >= 10 || ecosistema == null) {
            return "Posición inválida";
        }

        Celda celda = ecosistema.getMatriz()[x][y];

        if (celda.estaVacia()) {
            return "Celda vacía [" + x + "," + y + "]";
        } else {
            Animal animal = celda.getContenido();
            return animal.toString();
        }
    }
}
