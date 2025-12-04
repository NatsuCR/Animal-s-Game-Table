/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Datos;

import Modelo.Usuario;
import Modelo.EstadoTurno;
import Modelo.ConfiguracionEscenario;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 
 * @author aleja
 */
public class GestorArchivos {
    
    // Rutas de archivos
    private static final String CARPETA_ARCHIVOS = "Archivos";
    private static final String ARCHIVO_USUARIOS = CARPETA_ARCHIVOS + "/usuarios.txt";
    private static final String ARCHIVO_ECOSISTEMA = CARPETA_ARCHIVOS + "/ecosistema.txt";
    private static final String ARCHIVO_ESTADOS = CARPETA_ARCHIVOS + "/estado_turnos.txt";
    
    private static final String SEPARADOR = "###";
    
    /**
     * Crea la carpeta de archivos si no existe
     */
    private static void crearCarpetaSiNoExiste() {
        File carpeta = new File(CARPETA_ARCHIVOS);
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }
    }
    
    /**
     * Crea un archivo si no existe
     */
    private static void crearArchivoSiNoExiste(String rutaArchivo) {
        try {
            File archivo = new File(rutaArchivo);
            if (!archivo.exists()) {
                archivo.createNewFile();
            }
        } catch (IOException e) {
            System.err.println("Error al crear archivo: " + e.getMessage());
        }
    }
    
    // ==================== MÉTODOS PARA USUARIOS ====================
    
    /**
     * Guarda un nuevo usuario en el archivo usuarios.txt
     * @param usuario Usuario a guardar
     * @return true si se guardó exitosamente, false en caso contrario
     */
    public static boolean guardarUsuario(Usuario usuario) {
        crearCarpetaSiNoExiste();
        crearArchivoSiNoExiste(ARCHIVO_USUARIOS);
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARCHIVO_USUARIOS, true))) {
            writer.write(usuario.toString());
            writer.newLine();
            return true;
        } catch (IOException e) {
            System.err.println("Error al guardar usuario: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Lee todos los usuarios del archivo
     * @return Lista de usuarios
     */
    public static List<Usuario> leerUsuarios() {
        List<Usuario> usuarios = new ArrayList<>();
        crearCarpetaSiNoExiste();
        crearArchivoSiNoExiste(ARCHIVO_USUARIOS);
        
        try (BufferedReader reader = new BufferedReader(new FileReader(ARCHIVO_USUARIOS))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                if (!linea.trim().isEmpty()) {
                    Usuario usuario = Usuario.fromString(linea);
                    if (usuario != null) {
                        usuarios.add(usuario);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error al leer usuarios: " + e.getMessage());
        }
        
        return usuarios;
    }
    
    /**
     * Verifica si existe un usuario con la cédula especificada
     * @param cedula Cédula a buscar
     * @return true si existe, false en caso contrario
     */
    public static boolean usuarioExiste(int cedula) {
        List<Usuario> usuarios = leerUsuarios();
        for (Usuario usuario : usuarios) {
            if (usuario.getCedula() == cedula) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Busca un usuario por cédula
     * @param cedula Cédula a buscar
     * @return Usuario encontrado o null si no existe
     */
    public static Usuario buscarUsuarioPorCedula(int cedula) {
        List<Usuario> usuarios = leerUsuarios();
        for (Usuario usuario : usuarios) {
            if (usuario.getCedula() == cedula) {
                return usuario;
            }
        }
        return null;
    }
    
    // ==================== MÉTODOS PARA ECOSISTEMA ====================
    
    /**
     * Guarda una configuración de ecosistema en el archivo ecosistema.txt
     * Formato: identificador###Descripción completa###datos
     * Usa ### como separador para no confundir con el | de los datos
     * @param config Configuración a guardar
     * @return Nombre del identificador guardado (timestamp)
     */
    public static String guardarEcosistema(ConfiguracionEscenario config) {
        try {
            crearCarpetaSiNoExiste();
            crearArchivoSiNoExiste(ARCHIVO_ECOSISTEMA);
            
            // Generar identificador único basado en fecha y hora
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String identificador = config.getNombreEscenario().replace(" ", "_") + "_" + timestamp;
            
            // Generar descripción completa
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            String fecha = sdf.format(new Date());
            
            String descripcionCompleta = String.format("%s - %s (P:%d, D:%d, TE:%d, Turnos:%d)",
                config.getNombreEscenario(),
                fecha,
                config.getCantidadPresasIniciales(),
                config.getCantidadDepredadoresIniciales(),
                config.getCantidadTerceraEspecieIniciales(),
                config.getMaxTurnos());
            
            // Formato: identificador###descripcion###datos
            // Usa ### para separar las 3 partes principales
            String linea = identificador + SEPARADOR + descripcionCompleta + SEPARADOR + config.toString();
            
            // Guardar en archivo (append)
            try (PrintWriter writer = new PrintWriter(new FileWriter(ARCHIVO_ECOSISTEMA, true))) {
                writer.println(linea);
            }
            
            System.out.println("Ecosistema guardado: " + identificador);
            
            return identificador;
            
        } catch (IOException e) {
            System.err.println("Error al guardar ecosistema: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Carga una configuración de ecosistema desde el archivo
     * @param identificador Identificador único del ecosistema
     * @return ConfiguracionEscenario o null si no existe
     */
    public static ConfiguracionEscenario cargarEcosistema(String identificador) {
        try {
            crearCarpetaSiNoExiste();
            
            if (!Files.exists(Paths.get(ARCHIVO_ECOSISTEMA))) {
                System.err.println("Archivo ecosistema.txt no encontrado");
                return null;
            }
            
            try (BufferedReader reader = new BufferedReader(new FileReader(ARCHIVO_ECOSISTEMA))) {
                String linea;
                while ((linea = reader.readLine()) != null) {
                    if (linea.trim().isEmpty()) continue;
                    
                    // Split usando el separador especial ###
                    String[] partes = linea.split(SEPARADOR);
                    if (partes.length >= 3 && partes[0].equals(identificador)) {
                        // partes[0] = identificador
                        // partes[1] = descripción
                        // partes[2] = datos de configuración (con | internos)
                        return ConfiguracionEscenario.fromString(partes[2]);
                    }
                }
            }
            
            System.err.println("Ecosistema no encontrado: " + identificador);
            
        } catch (Exception e) {
            System.err.println("Error al cargar ecosistema: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Obtiene la lista de todos los ecosistemas guardados
     * Lee el archivo ecosistema.txt
     * @return Map con identificador y descripción completa
     */
    public static Map<String, String> listarEcosistemas() {
        Map<String, String> ecosistemas = new LinkedHashMap<>();
        
        try {
            crearCarpetaSiNoExiste();
            
            if (!Files.exists(Paths.get(ARCHIVO_ECOSISTEMA))) {
                return ecosistemas;
            }
            
            try (BufferedReader reader = new BufferedReader(new FileReader(ARCHIVO_ECOSISTEMA))) {
                String linea;
                while ((linea = reader.readLine()) != null) {
                    if (linea.trim().isEmpty()) continue;
                    
                    // Split usando el separador especial ###
                    String[] partes = linea.split(SEPARADOR);
                    if (partes.length >= 2) {
                        // partes[0] = identificador
                        // partes[1] = descripción completa
                        ecosistemas.put(partes[0], partes[1]);
                    }
                }
            }
            
        } catch (IOException e) {
            System.err.println("Error al listar ecosistemas: " + e.getMessage());
        }
        
        return ecosistemas;
    }
    
    /**
     * Elimina un ecosistema del archivo
     * @param identificador Identificador del ecosistema a eliminar
     * @return true si se eliminó correctamente
     */
    public static boolean eliminarEcosistema(String identificador) {
        try {
            File inputFile = new File(ARCHIVO_ECOSISTEMA);
            File tempFile = new File(ARCHIVO_ECOSISTEMA + ".tmp");
            
            if (!inputFile.exists()) {
                return false;
            }
            
            boolean encontrado = false;
            
            try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
                 PrintWriter writer = new PrintWriter(new FileWriter(tempFile))) {
                
                String linea;
                while ((linea = reader.readLine()) != null) {
                    String[] partes = linea.split(SEPARADOR);
                    if (partes.length >= 1 && !partes[0].equals(identificador)) {
                        writer.println(linea);
                    } else {
                        encontrado = true;
                    }
                }
            }
            
            if (encontrado) {
                // Reemplazar archivo original
                Files.delete(inputFile.toPath());
                Files.move(tempFile.toPath(), inputFile.toPath());
                return true;
            } else {
                // No se encontró, eliminar archivo temporal
                Files.deleteIfExists(tempFile.toPath());
                return false;
            }
            
        } catch (IOException e) {
            System.err.println("Error al eliminar ecosistema: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Obtiene una descripción legible de un ecosistema
     * @param identificador Identificador del ecosistema
     * @return Descripción o null si no existe
     */
    public static String obtenerDescripcion(String identificador) {
        Map<String, String> ecosistemas = listarEcosistemas();
        return ecosistemas.get(identificador);
    }
    
    /**
     * Verifica si existe un ecosistema con ese identificador
     */
    public static boolean existeEcosistema(String identificador) {
        return listarEcosistemas().containsKey(identificador);
    }
    
    /**
     * Obtiene el número total de ecosistemas guardados
     */
    public static int contarEcosistemas() {
        return listarEcosistemas().size();
    }
    
    // ==================== MÉTODOS PARA ESTADOS DE TURNOS ====================
    
    /**
     * Guarda el estado de un turno en el archivo
     * NOTA: El EstadoTurno.toString() ahora incluye el nombre del escenario
     * @param estado Estado del turno a guardar
     * @return true si se guardó exitosamente
     */
    public static boolean guardarEstadoTurno(EstadoTurno estado) {
        crearCarpetaSiNoExiste();
        crearArchivoSiNoExiste(ARCHIVO_ESTADOS);
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARCHIVO_ESTADOS, true))) {
            writer.write(estado.toString());  // Ahora incluye el nombre del escenario
            writer.newLine();
            return true;
        } catch (IOException e) {
            System.err.println("Error al guardar estado turno: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Lee todos los estados de turnos del archivo (sin filtrar por escenario)
     * @return Lista de estados de turnos
     */
    public static List<EstadoTurno> leerEstadosTurnos() {
        List<EstadoTurno> estados = new ArrayList<>();
        crearCarpetaSiNoExiste();
        File archivo = new File(ARCHIVO_ESTADOS);
        
        if (!archivo.exists()) {
            return estados;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(ARCHIVO_ESTADOS))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                if (!linea.trim().isEmpty()) {
                    EstadoTurno estado = EstadoTurno.fromString(linea);
                    if (estado != null) {
                        estados.add(estado);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error al leer estados: " + e.getMessage());
        }
        
        return estados;
    }
    
    /**
     * NUEVO MÉTODO: Lee los estados de turnos filtrados por nombre de escenario
     * Este es el método clave para que el análisis comparativo funcione correctamente
     * @param nombreEscenario Nombre del escenario a filtrar (ej: "Equilibrado", "Depredadores Dominantes")
     * @return Lista de estados del escenario especificado
     */
    public static List<EstadoTurno> leerEstadosTurnosPorEscenario(String nombreEscenario) {
        List<EstadoTurno> estados = new ArrayList<>();
        crearCarpetaSiNoExiste();
        File archivo = new File(ARCHIVO_ESTADOS);
        
        if (!archivo.exists()) {
            System.out.println("Archivo de estados no existe: " + ARCHIVO_ESTADOS);
            return estados;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(ARCHIVO_ESTADOS))) {
            String linea;
            int lineasLeidas = 0;
            int lineasFiltradas = 0;
            
            while ((linea = reader.readLine()) != null) {
                lineasLeidas++;
                if (!linea.trim().isEmpty()) {
                    EstadoTurno estado = EstadoTurno.fromString(linea);
                    if (estado != null) {
                        // Filtrar solo los estados del escenario solicitado
                        if (estado.getNombreEscenario().equals(nombreEscenario)) {
                            estados.add(estado);
                            lineasFiltradas++;
                        }
                    }
                }
            }
            
            System.out.println("Estadísticas de lectura:");
            System.out.println("   - Líneas totales leídas: " + lineasLeidas);
            System.out.println("   - Estados del escenario '" + nombreEscenario + "': " + lineasFiltradas);
            
        } catch (IOException e) {
            System.err.println("Error al leer estados por escenario: " + e.getMessage());
        }
        
        return estados;
    }
    
    /**
     * Limpia el archivo de estados de turnos
     * Útil al iniciar una nueva simulación
     * @return true si se limpió exitosamente
     */
    public static boolean limpiarArchivoEstados() {
        crearCarpetaSiNoExiste();
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARCHIVO_ESTADOS))) {
            // Escribir archivo vacío
            return true;
        } catch (IOException e) {
            System.err.println("Error al limpiar archivo estados: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Obtiene las rutas de los archivos (útil para debugging)
     */
    public static void imprimirRutas() {
        System.out.println("=== RUTAS DE ARCHIVOS ===");
        System.out.println("Usuarios: " + new File(ARCHIVO_USUARIOS).getAbsolutePath());
        System.out.println("Ecosistema: " + new File(ARCHIVO_ECOSISTEMA).getAbsolutePath());
        System.out.println("Estados: " + new File(ARCHIVO_ESTADOS).getAbsolutePath());
    }
    
    /**
    * Limpia el archivo de estados al cerrar sesión
    * Esto evita acumulación de datos entre sesiones
    */
    public static boolean limpiarEstadosAlCerrarSesion() {
        try {
            crearCarpetaSiNoExiste();
            
            // Crear un respaldo antes de limpiar (opcional)
            File archivo = new File(ARCHIVO_ESTADOS);
            if (archivo.exists() && archivo.length() > 0) {
                String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
                File respaldo = new File(CARPETA_ARCHIVOS + "/estado_turnos_backup_" + timestamp + ".txt");
                
                try {
                    Files.copy(archivo.toPath(), respaldo.toPath());
                    System.out.println("Respaldo creado: " + respaldo.getName());
                } catch (IOException e) {
                    System.err.println(" No se pudo crear respaldo: " + e.getMessage());
                }
            }
            
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARCHIVO_ESTADOS))) {
                System.out.println("Archivo estado_turnos.txt limpiado");
                return true;
            }
            
        } catch (IOException e) {
            System.err.println("Error al limpiar estados: " + e.getMessage());
            return false;
        }
    }
    
    public static List<EstadoTurno> leerUltimaEjecucionDeEscenario(String nombreEscenario) {
        List<EstadoTurno> todosLosEstados = leerEstadosTurnosPorEscenario(nombreEscenario);
        
        if (todosLosEstados.isEmpty()) {
            return todosLosEstados;
        }
    
        // Buscar el último turno 0 (indica inicio de nueva ejecución)
        int ultimoTurno0 = -1;
        
        for (int i = todosLosEstados.size() - 1; i >= 0; i--) {
            if (todosLosEstados.get(i).getNumeroTurno() == 0) {
                ultimoTurno0 = i;
                break;
            }
        }
        
        if (ultimoTurno0 == -1) {
            System.err.println("️ No se encontró turno 0 para " + nombreEscenario);
            return todosLosEstados;
        }
        
        List<EstadoTurno> ultimaEjecucion = new ArrayList<>(todosLosEstados.subList(ultimoTurno0, todosLosEstados.size())
        );
    
        System.out.println("Última ejecución de '" + nombreEscenario + "': " 
                       + ultimaEjecucion.size() + " turnos");
        return ultimaEjecucion;
    }


    public static void imprimirEstadisticasArchivo() {
        List<EstadoTurno> todos = leerEstadosTurnos();
        
        System.out.println("\n=== ESTADÍSTICAS DEL ARCHIVO ===");
        System.out.println("Total de líneas: " + todos.size());
    
        Map<String, Integer> conteoEscenarios = new HashMap<>();
        Map<String, Integer> turno0PorEscenario = new HashMap<>();
        
        for (EstadoTurno estado : todos) {
            String escenario = estado.getNombreEscenario();
            conteoEscenarios.put(escenario, conteoEscenarios.getOrDefault(escenario, 0) + 1);
            
            if (estado.getNumeroTurno() == 0) {
                turno0PorEscenario.put(escenario, turno0PorEscenario.getOrDefault(escenario, 0) + 1);
            }
        }
        
        System.out.println("\n--- Turnos por escenario ---");
        for (Map.Entry<String, Integer> entry : conteoEscenarios.entrySet()) {
            System.out.println("  " + entry.getKey() + ": " + entry.getValue() + " turnos");
        }
        
        System.out.println("\n--- Ejecuciones (turno 0) por escenario ---");
        for (Map.Entry<String, Integer> entry : turno0PorEscenario.entrySet()) {
            System.out.println("  " + entry.getKey() + ": " + entry.getValue() + " ejecuciones");
        }
        
        System.out.println("================================\n");
    }
    
    
}