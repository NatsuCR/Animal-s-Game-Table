/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

/**
 *
 * @author aleja
 */
public class SesionUsuario {
    
    // Instancia única (patrón Singleton)
    private static SesionUsuario instancia;
    
    // Usuario actualmente logueado
    private Usuario usuarioActual;
    
    /**
     * Constructor privado (Singleton)
     */
    private SesionUsuario() {
        this.usuarioActual = null;
    }
    
    /**
     * Obtiene la instancia única de SesionUsuario
     * @return Instancia de SesionUsuario
     */
    public static SesionUsuario getInstance() {
        if (instancia == null) {
            instancia = new SesionUsuario();
        }
        return instancia;
    }
    
    /**
     * Establece el usuario actual (cuando hace login)
     * @param usuario Usuario que inició sesión
     */
    public void setUsuarioActual(Usuario usuario) {
        this.usuarioActual = usuario;
    }
    
    /**
     * Obtiene el usuario actual
     * @return Usuario logueado o null si no hay sesión
     */
    public Usuario getUsuarioActual() {
        return usuarioActual;
    }
    
    /**
     * Verifica si hay un usuario logueado
     * @return true si hay sesión activa, false en caso contrario
     */
    public boolean haySesionActiva() {
        return usuarioActual != null;
    }
    
    /**
     * Cierra la sesión actual
     */
    public void cerrarSesion() {
        this.usuarioActual = null;
    }
    
    /**
     * Obtiene la cédula del usuario actual
     * @return Cédula o -1 si no hay sesión
     */
    public int getCedulaActual() {
        return usuarioActual != null ? usuarioActual.getCedula() : -1;
    }
    
    /**
     * Obtiene el nombre del usuario actual
     * @return Nombre o "Invitado" si no hay sesión
     */
    public String getNombreActual() {
        return usuarioActual != null ? usuarioActual.getNombre() : "Invitado";
    }
    
    /**
     * Obtiene el correo del usuario actual
     * @return Correo o null si no hay sesión
     */
    public String getCorreoActual() {
        return usuarioActual != null ? usuarioActual.getCorreo() : null;
    }
    
    /**
     * Información de la sesión para debugging
     * @return String con información de sesión
     */
    @Override
    public String toString() {
        if (haySesionActiva()) {
            return "Sesión activa - Usuario: " + usuarioActual.getNombre() + 
                   " (Cédula: " + usuarioActual.getCedula() + ")";
        } else {
            return "No hay sesión activa";
        }
    }
}