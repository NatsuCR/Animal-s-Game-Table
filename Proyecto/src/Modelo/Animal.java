/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

/**
 *
 * @author aleja
 */
public abstract class Animal {
    
    // Atributos comunes a todos los animales
    protected int posicionX;
    protected int posicionY;
    protected int turnosVivo;
    protected String id; // Identificador único
    protected String tipo; // "Presa", "Depredador", "TerceraEspecie"
    protected boolean estaMutado; // Para la extensión de mutaciones genéticas
    
    // Constructor vacío
    public Animal() {
        this.turnosVivo = 0;
        this.estaMutado = false;
    }
    
    // Constructor con parámetros
    public Animal(int posicionX, int posicionY, String tipo) {
        this.posicionX = posicionX;
        this.posicionY = posicionY;
        this.tipo = tipo;
        this.turnosVivo = 0;
        this.estaMutado = false;
        this.id = generarId();
    }
    
    // Métodos abstractos que deben implementar las subclases
    
    /**
     * Define cómo se mueve el animal en el ecosistema
     * @param ecosistema El ecosistema donde se encuentra
     */
    public abstract void mover(Ecosistema ecosistema);
    
    /**
     * Determina si el animal puede reproducirse según sus condiciones
     * @return true si puede reproducirse, false en caso contrario
     */
    public abstract boolean puedeReproducirse();
    
    /**
     * Crea un nuevo animal de la misma especie
     * @param ecosistema El ecosistema donde se reproducirá
     * @return El nuevo animal creado o null si no hay espacio
     */
    public abstract Animal reproducir(Ecosistema ecosistema);
    
    // Métodos concretos comunes
    
    /**
     * Incrementa el contador de turnos que el animal ha estado vivo
     */
    public void incrementarTurnosVivo() {
        this.turnosVivo++;
    }
    
    /**
     * Obtiene la posición del animal como array [x, y]
     * @return Array con posición x e y
     */
    public int[] getPosicion() {
        return new int[]{posicionX, posicionY};
    }
    
    /**
     * Establece la nueva posición del animal
     * @param x Coordenada x
     * @param y Coordenada y
     */
    public void setPosicion(int x, int y) {
        this.posicionX = x;
        this.posicionY = y;
    }
    
    /**
     * Genera un ID único para el animal
     * @return String con ID único
     */
    private String generarId() {
        return tipo + "_" + System.currentTimeMillis() + "_" + 
               (int)(Math.random() * 1000);
    }
    
    /**
     * Aplica una mutación genética al animal
     */
    public void mutar() {
        this.estaMutado = true;
    }
    
    // Getters y Setters
    
    public int getPosicionX() {
        return posicionX;
    }
    
    public void setPosicionX(int posicionX) {
        this.posicionX = posicionX;
    }
    
    public int getPosicionY() {
        return posicionY;
    }
    
    public void setPosicionY(int posicionY) {
        this.posicionY = posicionY;
    }
    
    public int getTurnosVivo() {
        return turnosVivo;
    }
    
    public void setTurnosVivo(int turnosVivo) {
        this.turnosVivo = turnosVivo;
    }
    
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getTipo() {
        return tipo;
    }
    
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
    
    public boolean isEstaMutado() {
        return estaMutado;
    }
    
    public void setEstaMutado(boolean estaMutado) {
        this.estaMutado = estaMutado;
    }
    
    @Override
    public String toString() {
        return tipo + " en (" + posicionX + "," + posicionY + ") - " +
               "Turnos vivo: " + turnosVivo + 
               (estaMutado ? " [MUTADO]" : "");
    }
}