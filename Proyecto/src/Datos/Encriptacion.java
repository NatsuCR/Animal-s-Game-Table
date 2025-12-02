/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Datos;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 *
 * @author aleja
 */
public class Encriptacion {
    
    /**
     * Encripta un texto usando SHA-256
     * @param texto Texto a encriptar (contraseña)
     * @return String con el hash en hexadecimal
     */
    public static String encriptar(String texto) {
        try {
            // Crear instancia de MessageDigest con SHA-256
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            
            // Aplicar el hash
            byte[] hash = md.digest(texto.getBytes());
            
            // Convertir bytes a hexadecimal
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            
            return hexString.toString();
            
        } catch (NoSuchAlgorithmException e) {
            System.err.println("Error al encriptar: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Verifica si un texto coincide con un hash
     * @param textoPlano Texto sin encriptar (contraseña ingresada)
     * @param hashGuardado Hash guardado en el archivo
     * @return true si coinciden, false en caso contrario
     */
    public static boolean verificar(String textoPlano, String hashGuardado) {
        if (textoPlano == null || hashGuardado == null) {
            return false;
        }
        
        String hashNuevo = encriptar(textoPlano);
        return hashNuevo != null && hashNuevo.equals(hashGuardado);
    }
    
    /**
     * Método de prueba para verificar funcionamiento
     
    public static void main(String[] args) {
        // Prueba
        String contraseña = "miContraseña123";
        String hash = encriptar(contraseña);
        
        System.out.println("Contraseña: " + contraseña);
        System.out.println("Hash: " + hash);
        System.out.println("Verificación correcta: " + verificar(contraseña, hash));
        System.out.println("Verificación incorrecta: " + verificar("otraContraseña", hash));
    }
    */
}