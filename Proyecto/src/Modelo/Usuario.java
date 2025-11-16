/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.Date;
import java.util.Calendar;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

/**
 *
 * @author aleja
 */
public class Usuario {
    
       private int cedula;
    private String nombre;
    private Date fechaNacimiento;
    private String genero;
    private String contrasena; // Se guardará encriptada
    private String correo;
    
    // Constructor vacío
    public Usuario() {
    }
    
    // Constructor con parámetros
    public Usuario(int cedula, String nombre, Date fechaNacimiento, 
                   String genero, String contrasena, String correo) {
        this.cedula = cedula;
        this.nombre = nombre;
        this.fechaNacimiento = fechaNacimiento;
        this.genero = genero;
        this.contrasena = contrasena;
        this.correo = correo;
    }
    
    // Getters y Setters
    public int getCedula() {
        return cedula;
    }
    
    public void setCedula(int cedula) {
        this.cedula = cedula;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public Date getFechaNacimiento() {
        return fechaNacimiento;
    }
    
    public void setFechaNacimiento(Date fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }
    
    public String getGenero() {
        return genero;
    }
    
    public void setGenero(String genero) {
        this.genero = genero;
    }
    
    public String getContrasena() {
        return contrasena;
    }
    
    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }
    
    public String getCorreo() {
        return correo;
    }
    
    public void setCorreo(String correo) {
        this.correo = correo;
    }
    
    // Métodos de validación
    
    /**
     * Valida que el usuario sea mayor de 18 años
     * @return true si es mayor de 18, false en caso contrario
     */
    public boolean validarEdad() {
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
     * Valida el formato del correo electrónico
     * @return true si el correo es válido, false en caso contrario
     */
    public boolean validarCorreo() {
        if (correo == null || correo.trim().isEmpty()) {
            return false;
        }
        
        // Patrón regex para validar correo electrónico
        String regex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(correo);
        
        return matcher.matches();
    }
    
    /**
     * Valida que todos los campos obligatorios estén completos
     * @return true si todos los datos son válidos, false en caso contrario
     */
    public boolean validarDatos() {
        // Validar cédula (mayor a 0)
        if (cedula <= 0) {
            return false;
        }
        
        // Validar nombre (no vacío)
        if (nombre == null || nombre.trim().isEmpty()) {
            return false;
        }
        
        // Validar fecha de nacimiento y edad
        if (!validarEdad()) {
            return false;
        }
        
        // Validar género (no vacío)
        if (genero == null || genero.trim().isEmpty()) {
            return false;
        }
        
        // Validar contraseña (al menos 4 caracteres)
        if (contrasena == null || contrasena.length() < 4) {
            return false;
        }
        
        // Validar correo
        if (!validarCorreo()) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Convierte el objeto a String para guardar en archivo
     * Formato: cedula|nombre|fechaNacimiento|genero|contrasena|correo
     * @return String con los datos separados por |
     */
    @Override
    public String toString() {
        return cedula + "|" + nombre + "|" + fechaNacimiento.getTime() + "|" + 
               genero + "|" + contrasena + "|" + correo;
    }
    
    /**
     * Crea un usuario desde una línea de texto del archivo
     * @param linea Línea con formato: cedula|nombre|fechaNacimiento|genero|contrasena|correo
     * @return Usuario creado o null si hay error
     */
    public static Usuario fromString(String linea) {
        try {
            String[] datos = linea.split("\\|");
            if (datos.length != 6) {
                return null;
            }
            
            Usuario usuario = new Usuario();
            usuario.setCedula(Integer.parseInt(datos[0]));
            usuario.setNombre(datos[1]);
            usuario.setFechaNacimiento(new Date(Long.parseLong(datos[2])));
            usuario.setGenero(datos[3]);
            usuario.setContrasena(datos[4]); // Ya viene encriptada del archivo
            usuario.setCorreo(datos[5]);
            
            return usuario;
        } catch (Exception e) {
            System.err.println("Error al parsear usuario: " + e.getMessage());
            return null;
        }
    }

}
