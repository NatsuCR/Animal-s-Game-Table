/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import java.util.Calendar;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 *
 * @author aleja
 */
public class ValidadorDatos {
    
    /**
     * Valida que la cédula sea un número entero válido
     * @param cedulaStr Cédula como String
     * @return true si es válida, false en caso contrario
     */
    public static boolean validarCedula(String cedulaStr) {
        if (cedulaStr == null || cedulaStr.trim().isEmpty()) {
            return false;
        }
        
        try {
            int cedula = Integer.parseInt(cedulaStr.trim());
            return cedula > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * Valida el formato del correo electrónico
     * @param correo Correo a validar
     * @return true si es válido, false en caso contrario
     */
    public static boolean validarCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            return false;
        }
        
        // Patrón regex para validar correo electrónico
        String regex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(correo.trim());
        
        return matcher.matches();
    }
    
    /**
     * Valida que la persona sea mayor de 18 años
     * @param fechaNacimiento Fecha de nacimiento
     * @return true si es mayor de 18, false en caso contrario
     */
    public static boolean validarEdad(Date fechaNacimiento) {
        if (fechaNacimiento == null) {
            return false;
        }
        
        Calendar fechaNac = Calendar.getInstance();
        fechaNac.setTime(fechaNacimiento);
        
        Calendar fechaActual = Calendar.getInstance();
        
        int edad = fechaActual.get(Calendar.YEAR) - fechaNac.get(Calendar.YEAR);
        
        // Ajustar si aún no ha cumplido años este año
        if (fechaActual.get(Calendar.MONTH) < fechaNac.get(Calendar.MONTH) ||
            (fechaActual.get(Calendar.MONTH) == fechaNac.get(Calendar.MONTH) &&
             fechaActual.get(Calendar.DAY_OF_MONTH) < fechaNac.get(Calendar.DAY_OF_MONTH))) {
            edad--;
        }
        
        return edad >= 18;
    }
    
    /**
     * Valida que la contraseña tenga al menos 4 caracteres
     * @param contraseña Contraseña a validar
     * @return true si es válida, false en caso contrario
     */
    public static boolean validarContrasena(String contraseña) {
        if (contraseña == null || contraseña.isEmpty()) {
            return false;
        }
        
        return contraseña.length() >= 4;
    }
    
    /**
     * Valida que el nombre no esté vacío
     * @param nombre Nombre a validar
     * @return true si es válido, false en caso contrario
     */
    public static boolean validarNombre(String nombre) {
        return nombre != null && !nombre.trim().isEmpty();
    }
    
    /**
     * Valida que el género sea válido (Masculino o Femenino)
     * @param genero Género a validar
     * @return true si es válido, false en caso contrario
     */
    public static boolean validarGenero(String genero) {
        if (genero == null || genero.trim().isEmpty()) {
            return false;
        }
        
        String generoLower = genero.trim().toLowerCase();
        return generoLower.equals("masculino") || generoLower.equals("femenino") ||
               generoLower.equals("hombre") || generoLower.equals("mujer");
    }
    
    /**
     * Obtiene el mensaje de error correspondiente a un campo
     * @param campo Nombre del campo
     * @param valor Valor del campo
     * @return Mensaje de error o null si es válido
     */
    public static String obtenerMensajeError(String campo, Object valor) {
        switch (campo.toLowerCase()) {
            case "cedula":
                if (!validarCedula((String) valor)) {
                    return "La cédula debe ser un número válido mayor a 0";
                }
                break;
                
            case "nombre":
                if (!validarNombre((String) valor)) {
                    return "El nombre no puede estar vacío";
                }
                break;
                
            case "fechanacimiento":
                if (!validarEdad((Date) valor)) {
                    return "Debe ser mayor de 18 años para registrarse";
                }
                break;
                
            case "genero":
                if (!validarGenero((String) valor)) {
                    return "Debe seleccionar un género válido";
                }
                break;
                
            case "contraseña":
            case "contrasena":
                if (!validarContrasena((String) valor)) {
                    return "La contraseña debe tener al menos 4 caracteres";
                }
                break;
                
            case "correo":
                if (!validarCorreo((String) valor)) {
                    return "El formato del correo electrónico no es válido";
                }
                break;
        }
        
        return null; // Si llegamos aquí, es válido
    }
}