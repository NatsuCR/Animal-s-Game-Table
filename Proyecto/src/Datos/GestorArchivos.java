/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Datos;

import Modelo.Usuario;
import Modelo.EstadoTurno;
import Modelo.ConfiguracionEscenario;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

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
     * Guarda la configuración del ecosistema
     * @param config Configuración a guardar
     * @return true si se guardó exitosamente
     */
    public static boolean guardarEcosistema(ConfiguracionEscenario config) {
        crearCarpetaSiNoExiste();
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARCHIVO_ECOSISTEMA))) {
            writer.write(config.toString());
            writer.newLine();
            return true;
        } catch (IOException e) {
            System.err.println("Error al guardar ecosistema: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Lee la configuración del ecosistema desde el archivo
     * @return ConfiguracionEscenario o null si no existe
     */
    public static ConfiguracionEscenario leerEcosistema() {
        crearCarpetaSiNoExiste();
        File archivo = new File(ARCHIVO_ECOSISTEMA);
        
        if (!archivo.exists()) {
            return null;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(ARCHIVO_ECOSISTEMA))) {
            String linea = reader.readLine();
            if (linea != null && !linea.trim().isEmpty()) {
                return ConfiguracionEscenario.fromString(linea);
            }
        } catch (IOException e) {
            System.err.println("Error al leer ecosistema: " + e.getMessage());
        }
        
        return null;
    }
    
    // ==================== MÉTODOS PARA ESTADOS DE TURNOS ====================
    
    /**
     * Guarda el estado de un turno en el archivo
     * @param estado Estado del turno a guardar
     * @return true si se guardó exitosamente
     */
    public static boolean guardarEstadoTurno(EstadoTurno estado) {
        crearCarpetaSiNoExiste();
        crearArchivoSiNoExiste(ARCHIVO_ESTADOS);
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARCHIVO_ESTADOS, true))) {
            writer.write(estado.toString());
            writer.newLine();
            return true;
        } catch (IOException e) {
            System.err.println("Error al guardar estado turno: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Lee todos los estados de turnos del archivo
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
     * Limpia el archivo de ecosistema
     * @return true si se limpió exitosamente
     */
    public static boolean limpiarArchivoEcosistema() {
        crearCarpetaSiNoExiste();
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARCHIVO_ECOSISTEMA))) {
            // Escribir archivo vacío
            return true;
        } catch (IOException e) {
            System.err.println("Error al limpiar archivo ecosistema: " + e.getMessage());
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
}