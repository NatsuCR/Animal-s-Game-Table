/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Usuario;
import Datos.GestorArchivos;
import Datos.Encriptacion;
import Datos.ValidadorDatos;
import java.util.Date;

/**
 *
 * @author aleja
 */
public class UsuarioControlador {
    
    /**
     * Registra un nuevo usuario en el sistema
     * @param cedula Cédula del usuario
     * @param nombre Nombre completo
     * @param fechaNacimiento Fecha de nacimiento
     * @param genero Género (Masculino/Femenino)
     * @param contraseña Contraseña sin encriptar
     * @param correo Correo electrónico
     * @return String con resultado: "OK" si exitoso, mensaje de error en caso contrario
     */
    public static String registrarUsuario(int cedula, String nombre, Date fechaNacimiento,
                                         String genero, String contraseña, String correo) {
        
        // 1. Validar que la cédula no exista ya
        if (GestorArchivos.usuarioExiste(cedula)) {
            return "ERROR: Ya existe un usuario con esa cédula";
        }
        
        // 2. Validar nombre
        if (!ValidadorDatos.validarNombre(nombre)) {
            return "ERROR: El nombre no puede estar vacío";
        }
        
        // 3. Validar edad (mayor de 18)
        if (!ValidadorDatos.validarEdad(fechaNacimiento)) {
            return "ERROR: Debe ser mayor de 18 años para registrarse";
        }
        
        // 4. Validar género
        if (!ValidadorDatos.validarGenero(genero)) {
            return "ERROR: Debe seleccionar un género válido";
        }
        
        // 5. Validar contraseña
        if (!ValidadorDatos.validarContrasena(contraseña)) {
            return "ERROR: La contraseña debe tener al menos 4 caracteres";
        }
        
        // 6. Validar correo
        if (!ValidadorDatos.validarCorreo(correo)) {
            return "ERROR: El formato del correo electrónico no es válido";
        }
        
        // 7. Encriptar contraseña
        String contraseñaEncriptada = Encriptacion.encriptar(contraseña);
        if (contraseñaEncriptada == null) {
            return "ERROR: No se pudo encriptar la contraseña";
        }
        
        // 8. Crear objeto Usuario
        Usuario nuevoUsuario = new Usuario(cedula, nombre, fechaNacimiento, 
                                           genero, contraseñaEncriptada, correo);
        
        // 9. Guardar en archivo
        boolean guardado = GestorArchivos.guardarUsuario(nuevoUsuario);
        
        if (guardado) {
            return "OK";
        } else {
            return "ERROR: No se pudo guardar el usuario en el archivo";
        }
    }
    
    /**
     * Sobrecarga del método registrarUsuario usando objeto Usuario
     * @param usuario Usuario a registrar (con contraseña sin encriptar)
     * @return String con resultado
     */
    public static String registrarUsuario(Usuario usuario, String contraseñaSinEncriptar) {
        return registrarUsuario(
            usuario.getCedula(),
            usuario.getNombre(),
            usuario.getFechaNacimiento(),
            usuario.getGenero(),
            contraseñaSinEncriptar,
            usuario.getCorreo()
        );
    }
    
    /**
     * Autentica un usuario con cédula y contraseña
     * @param cedula Cédula del usuario
     * @param contraseña Contraseña sin encriptar
     * @return Usuario si la autenticación es exitosa, null en caso contrario
     */
    public static Usuario autenticar(int cedula, String contraseña) {
        // 1. Buscar usuario por cédula
        Usuario usuario = GestorArchivos.buscarUsuarioPorCedula(cedula);
        
        if (usuario == null) {
            return null; // Usuario no existe
        }
        
        // 2. Verificar contraseña
        boolean contraseñaCorrecta = Encriptacion.verificar(contraseña, usuario.getContrasena());
        
        if (contraseñaCorrecta) {
            return usuario; // Autenticación exitosa
        } else {
            return null; // Contraseña incorrecta
        }
    }
    
    /**
     * Autentica usando String para la cédula (desde TextField)
     * @param cedulaStr Cédula como String
     * @param contraseña Contraseña sin encriptar
     * @return Usuario si exitoso, null en caso contrario
     */
    public static Usuario autenticar(String cedulaStr, String contraseña) {
        // Validar que la cédula sea un número válido
        if (!ValidadorDatos.validarCedula(cedulaStr)) {
            return null;
        }
        
        try {
            int cedula = Integer.parseInt(cedulaStr.trim());
            return autenticar(cedula, contraseña);
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    /**
     * Verifica si existe un usuario con la cédula especificada
     * @param cedula Cédula a verificar
     * @return true si existe, false en caso contrario
     */
    public static boolean usuarioExiste(int cedula) {
        return GestorArchivos.usuarioExiste(cedula);
    }
    
    /**
     * Verifica si existe un usuario usando String (desde TextField)
     * @param cedulaStr Cédula como String
     * @return true si existe, false en caso contrario
     */
    public static boolean usuarioExiste(String cedulaStr) {
        if (!ValidadorDatos.validarCedula(cedulaStr)) {
            return false;
        }
        
        try {
            int cedula = Integer.parseInt(cedulaStr.trim());
            return usuarioExiste(cedula);
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * Valida todos los campos antes de registrar
     * Útil para validar en tiempo real en la interfaz
     * @return String con mensaje de error o null si todo es válido
     */
    public static String validarCamposRegistro(String cedulaStr, String nombre, 
                                              Date fechaNacimiento, String genero,
                                              String contraseña, String correo) {
        
        // Validar cédula
        if (!ValidadorDatos.validarCedula(cedulaStr)) {
            return "La cédula debe ser un número válido";
        }
        
        // Validar nombre
        String errorNombre = ValidadorDatos.obtenerMensajeError("nombre", nombre);
        if (errorNombre != null) return errorNombre;
        
        // Validar edad
        String errorEdad = ValidadorDatos.obtenerMensajeError("fechaNacimiento", fechaNacimiento);
        if (errorEdad != null) return errorEdad;
        
        // Validar género
        String errorGenero = ValidadorDatos.obtenerMensajeError("genero", genero);
        if (errorGenero != null) return errorGenero;
        
        // Validar contraseña
        String errorContraseña = ValidadorDatos.obtenerMensajeError("contraseña", contraseña);
        if (errorContraseña != null) return errorContraseña;
        
        // Validar correo
        String errorCorreo = ValidadorDatos.obtenerMensajeError("correo", correo);
        if (errorCorreo != null) return errorCorreo;
        
        return null; // Todo válido
    }
} 