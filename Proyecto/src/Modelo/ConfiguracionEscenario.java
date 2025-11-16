/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

/**
 *
 * @author aleja
 */
public class ConfiguracionEscenario {
    
    // Atributos
    private int cantidadPresasIniciales;
    private int cantidadDepredadoresIniciales;
    private int cantidadTerceraEspecieIniciales;
    private int maxTurnos;
    private String nombreEscenario;
    private String extensionActiva; // "ninguna", "tercera_especie", "mutacion", "ambas"
    
    // Constructor vacío
    public ConfiguracionEscenario() {
        this.extensionActiva = "ninguna";
    }
    
    // Constructor con parámetros básicos
    public ConfiguracionEscenario(int cantidadPresas, int cantidadDepredadores, 
                                  int maxTurnos, String nombreEscenario) {
        this.cantidadPresasIniciales = cantidadPresas;
        this.cantidadDepredadoresIniciales = cantidadDepredadores;
        this.cantidadTerceraEspecieIniciales = 0;
        this.maxTurnos = maxTurnos;
        this.nombreEscenario = nombreEscenario;
        this.extensionActiva = "ninguna";
    }
    
    // Constructor completo
    public ConfiguracionEscenario(int cantidadPresas, int cantidadDepredadores,
                                  int cantidadTerceraEspecie, int maxTurnos,
                                  String nombreEscenario, String extensionActiva) {
        this.cantidadPresasIniciales = cantidadPresas;
        this.cantidadDepredadoresIniciales = cantidadDepredadores;
        this.cantidadTerceraEspecieIniciales = cantidadTerceraEspecie;
        this.maxTurnos = maxTurnos;
        this.nombreEscenario = nombreEscenario;
        this.extensionActiva = extensionActiva;
    }
    
    /**
     * Crea configuración para escenario EQUILIBRADO
     * Presas y depredadores en cantidades similares
     */
    public static ConfiguracionEscenario crearEscenarioEquilibrado(int maxTurnos) {
        return new ConfiguracionEscenario(15, 12, maxTurnos, "Equilibrado");
    }
    
    /**
     * Crea configuración para escenario DEPREDADORES DOMINANTES
     * Más depredadores que presas
     */
    public static ConfiguracionEscenario crearEscenarioDepredadoresDominantes(int maxTurnos) {
        return new ConfiguracionEscenario(8, 20, maxTurnos, "Depredadores Dominantes");
    }
    
    /**
     * Crea configuración para escenario PRESAS DOMINANTES
     * Más presas que depredadores
     */
    public static ConfiguracionEscenario crearEscenarioPresasDominantes(int maxTurnos) {
        return new ConfiguracionEscenario(25, 5, maxTurnos, "Presas Dominantes");
    }
    
    /**
     * Activa la extensión de tercera especie
     * @param cantidad Cantidad inicial de la tercera especie
     */
    public void activarTerceraEspecie(int cantidad) {
        this.cantidadTerceraEspecieIniciales = cantidad;
        
        if (extensionActiva.equals("mutacion")) {
            extensionActiva = "ambas";
        } else {
            extensionActiva = "tercera_especie";
        }
    }
    
    /**
     * Activa la extensión de mutaciones genéticas
     */
    public void activarMutaciones() {
        if (extensionActiva.equals("tercera_especie")) {
            extensionActiva = "ambas";
        } else {
            extensionActiva = "mutacion";
        }
    }
    
    /**
     * Valida que la configuración sea correcta
     * @return true si es válida, false en caso contrario
     */
    public boolean validar() {
        // Validar que haya al menos un animal
        int totalAnimales = cantidadPresasIniciales + cantidadDepredadoresIniciales + 
                           cantidadTerceraEspecieIniciales;
        
        if (totalAnimales == 0) {
            return false;
        }
        
        // Validar que no exceda el tamaño de la matriz (10x10 = 100 celdas)
        if (totalAnimales > 100) {
            return false;
        }
        
        // Validar turnos
        if (maxTurnos <= 0) {
            return false;
        }
        
        // Validar nombre
        if (nombreEscenario == null || nombreEscenario.trim().isEmpty()) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Obtiene la cantidad total de animales iniciales
     * @return Total de animales
     */
    public int getTotalAnimalesIniciales() {
        return cantidadPresasIniciales + cantidadDepredadoresIniciales + 
               cantidadTerceraEspecieIniciales;
    }
    
    /**
     * Verifica si tiene extensiones activas
     * @return true si tiene al menos una extensión activa
     */
    public boolean tieneExtensiones() {
        return !extensionActiva.equals("ninguna");
    }
    
    /**
     * Convierte la configuración a String para guardar en archivo
     * Formato: presas|depredadores|terceraEspecie|maxTurnos|nombre|extension
     * @return String con datos separados por |
     */
    @Override
    public String toString() {
        return cantidadPresasIniciales + "|" + 
               cantidadDepredadoresIniciales + "|" + 
               cantidadTerceraEspecieIniciales + "|" + 
               maxTurnos + "|" + 
               nombreEscenario + "|" + 
               extensionActiva;
    }
    
    /**
     * Crea una ConfiguracionEscenario desde una línea de texto del archivo
     * @param linea Línea con formato del toString()
     * @return ConfiguracionEscenario creada o null si hay error
     */
    public static ConfiguracionEscenario fromString(String linea) {
        try {
            String[] datos = linea.split("\\|");
            if (datos.length != 6) {
                return null;
            }
            
            int presas = Integer.parseInt(datos[0]);
            int depredadores = Integer.parseInt(datos[1]);
            int terceraEspecie = Integer.parseInt(datos[2]);
            int turnos = Integer.parseInt(datos[3]);
            String nombre = datos[4];
            String extension = datos[5];
            
            return new ConfiguracionEscenario(presas, depredadores, terceraEspecie,
                                             turnos, nombre, extension);
        } catch (Exception e) {
            System.err.println("Error al parsear configuración: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Obtiene una descripción detallada de la configuración
     * @return String con descripción
     */
    public String getDescripcion() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(nombreEscenario).append(" ===\n");
        sb.append("Presas iniciales: ").append(cantidadPresasIniciales).append("\n");
        sb.append("Depredadores iniciales: ").append(cantidadDepredadoresIniciales).append("\n");
        
        if (cantidadTerceraEspecieIniciales > 0) {
            sb.append("Tercera especie iniciales: ").append(cantidadTerceraEspecieIniciales).append("\n");
        }
        
        sb.append("Turnos máximos: ").append(maxTurnos).append("\n");
        sb.append("Extensión: ").append(extensionActiva);
        
        return sb.toString();
    }
    
    // Getters y Setters
    
    public int getCantidadPresasIniciales() {
        return cantidadPresasIniciales;
    }
    
    public void setCantidadPresasIniciales(int cantidadPresasIniciales) {
        this.cantidadPresasIniciales = cantidadPresasIniciales;
    }
    
    public int getCantidadDepredadoresIniciales() {
        return cantidadDepredadoresIniciales;
    }
    
    public void setCantidadDepredadoresIniciales(int cantidadDepredadoresIniciales) {
        this.cantidadDepredadoresIniciales = cantidadDepredadoresIniciales;
    }
    
    public int getCantidadTerceraEspecieIniciales() {
        return cantidadTerceraEspecieIniciales;
    }
    
    public void setCantidadTerceraEspecieIniciales(int cantidadTerceraEspecieIniciales) {
        this.cantidadTerceraEspecieIniciales = cantidadTerceraEspecieIniciales;
    }
    
    public int getMaxTurnos() {
        return maxTurnos;
    }
    
    public void setMaxTurnos(int maxTurnos) {
        this.maxTurnos = maxTurnos;
    }
    
    public String getNombreEscenario() {
        return nombreEscenario;
    }
    
    public void setNombreEscenario(String nombreEscenario) {
        this.nombreEscenario = nombreEscenario;
    }
    
    public String getExtensionActiva() {
        return extensionActiva;
    }
    
    public void setExtensionActiva(String extensionActiva) {
        this.extensionActiva = extensionActiva;
    }
}