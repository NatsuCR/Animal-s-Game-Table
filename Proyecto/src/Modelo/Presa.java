/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.List;
import java.util.Random;

/**
 *
 * @author aleja
 */
public class Presa extends Animal {
    
    // Atributos específicos de Presa
    private int turnosConsecutivosSobrevivido;
    
    // Constructor vacío
    public Presa() {
        super();
        this.tipo = "Presa";
        this.turnosConsecutivosSobrevivido = 0;
    }
    
    // Constructor con posición
    public Presa(int posicionX, int posicionY) {
        super(posicionX, posicionY, "Presa");
        this.turnosConsecutivosSobrevivido = 0;
    }
    
    /**
     * La presa se mueve a una celda vacía adyacente aleatoria
     * Dirección posible: arriba, abajo, izquierda, derecha
     */
    @Override
    public void mover(Ecosistema ecosistema) {
        // Obtener celdas vacías adyacentes
        List<Celda> celdasVacias = ecosistema.obtenerCeldasVaciasAdyacentes(posicionX, posicionY);
        
        if (celdasVacias.isEmpty()) {
            // No hay donde moverse, se queda en su lugar
            return;
        }
        
        // Seleccionar una celda aleatoria
        Random rand = new Random();
        Celda celdaDestino = celdasVacias.get(rand.nextInt(celdasVacias.size()));
        
        // Mover la presa
        ecosistema.moverAnimal(this, celdaDestino.getX(), celdaDestino.getY());
        
        // Registrar evento
        ecosistema.agregarEvento("Presa " + id + " se movió de (" + 
                                posicionX + "," + posicionY + ") a (" + 
                                celdaDestino.getX() + "," + celdaDestino.getY() + ")");
    }
    
    /**
     * La presa puede reproducirse si ha sobrevivido 2 turnos consecutivos
     */
    @Override
    public boolean puedeReproducirse() {
        return turnosConsecutivosSobrevivido >= 2;
    }
    
    /**
     * Crea una nueva presa en una celda vacía adyacente
     */
    @Override
    public Animal reproducir(Ecosistema ecosistema) {
        // Obtener celdas vacías adyacentes
        List<Celda> celdasVacias = ecosistema.obtenerCeldasVaciasAdyacentes(posicionX, posicionY);
        
        if (celdasVacias.isEmpty()) {
            return null; // No hay espacio para reproducirse
        }
        
        // Seleccionar una celda aleatoria
        Random rand = new Random();
        Celda celdaDestino = celdasVacias.get(rand.nextInt(celdasVacias.size()));
        
        // Crear nueva presa
        Presa nuevaPresa = new Presa(celdaDestino.getX(), celdaDestino.getY());
        
        // Si la presa padre está mutada, la cría también (50% probabilidad)
        if (this.estaMutado && rand.nextBoolean()) {
            nuevaPresa.mutar();
        }
        
        // Registrar evento
        ecosistema.agregarEvento("Presa " + id + " se reprodujo en (" + 
                                celdaDestino.getX() + "," + celdaDestino.getY() + ")");
        
        return nuevaPresa;
    }
    
    /**
     * Incrementa el contador de turnos consecutivos sobrevividos
     */
    public void incrementarTurnosConsecutivos() {
        this.turnosConsecutivosSobrevivido++;
    }
    
    /**
     * Resetea el contador cuando la presa es atacada o en situación de estrés
     */
    public void resetearTurnosConsecutivos() {
        this.turnosConsecutivosSobrevivido = 0;
    }
    
    /**
     * Procesa el turno de la presa
     * Incrementa contadores y verifica reproducción
     */
    public void procesarTurno() {
        incrementarTurnosVivo();
        incrementarTurnosConsecutivos();
    }
    
    // Getters y Setters
    
    public int getTurnosConsecutivosSobrevivido() {
        return turnosConsecutivosSobrevivido;
    }
    
    public void setTurnosConsecutivosSobrevivido(int turnosConsecutivosSobrevivido) {
        this.turnosConsecutivosSobrevivido = turnosConsecutivosSobrevivido;
    }
    
    @Override
    public String toString() {
        return "Presa " + id + " en (" + posicionX + "," + posicionY + 
               ") - Turnos consecutivos: " + turnosConsecutivosSobrevivido +
               (estaMutado ? " [MUTADA]" : "");
    }
}