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
public class Depredador extends Animal {
    
    // Atributos específicos de Depredador
    private int turnosSinComer;
    private int turnosDesdeUltimaComida;
    private int vecesComidoUltimos3Turnos;
    
    // Constructor vacío
    public Depredador() {
        super();
        this.tipo = "Depredador";
        this.turnosSinComer = 0;
        this.turnosDesdeUltimaComida = 0;
        this.vecesComidoUltimos3Turnos = 0;
    }
    
    // Constructor con posición
    public Depredador(int posicionX, int posicionY) {
        super(posicionX, posicionY, "Depredador");
        this.turnosSinComer = 0;
        this.turnosDesdeUltimaComida = 0;
        this.vecesComidoUltimos3Turnos = 0;
    }
    
    /**
     * El depredador busca presas adyacentes (prioridad) o se mueve a celda vacía
     */
    @Override
    public void mover(Ecosistema ecosistema) {
        // Primero buscar presas adyacentes
        List<Celda> celdasConPresas = ecosistema.obtenerCeldasConPresasAdyacentes(posicionX, posicionY);
        
        if (!celdasConPresas.isEmpty()) {
            // Hay presas cerca, atacar una aleatoria
            Random rand = new Random();
            Celda celdaPresa = celdasConPresas.get(rand.nextInt(celdasConPresas.size()));
            
            // Comer la presa
            Presa presaComida = (Presa) celdaPresa.getContenido();
            ecosistema.eliminarAnimal(presaComida);
            
            // Mover el depredador a esa celda
            ecosistema.moverAnimal(this, celdaPresa.getX(), celdaPresa.getY());
            
            // Registrar que comió
            comer(presaComida, ecosistema);
            
            return;
        }
        
        // No hay presas cerca, moverse a celda vacía
        List<Celda> celdasVacias = ecosistema.obtenerCeldasVaciasAdyacentes(posicionX, posicionY);
        
        if (celdasVacias.isEmpty()) {
            // No hay donde moverse
            return;
        }
        
        // Moverse a celda vacía aleatoria
        Random rand = new Random();
        Celda celdaDestino = celdasVacias.get(rand.nextInt(celdasVacias.size()));
        
        ecosistema.moverAnimal(this, celdaDestino.getX(), celdaDestino.getY());
        
        // Registrar evento
        ecosistema.agregarEvento("Depredador " + id + " se movió de (" + 
                                posicionX + "," + posicionY + ") a (" + 
                                celdaDestino.getX() + "," + celdaDestino.getY() + ")");
    }
    
    /**
     * El depredador puede reproducirse si ha comido al menos 1 vez en los últimos 3 turnos
     */
    @Override
    public boolean puedeReproducirse() {
        return vecesComidoUltimos3Turnos >= 1;
    }
    
    /**
     * Crea un nuevo depredador en una celda vacía adyacente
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
        
        // Crear nuevo depredador
        Depredador nuevoDepredador = new Depredador(celdaDestino.getX(), celdaDestino.getY());
        
        // Si el depredador padre está mutado, la cría también (50% probabilidad)
        if (this.estaMutado && rand.nextBoolean()) {
            nuevoDepredador.mutar();
        }
        
        // Registrar evento
        ecosistema.agregarEvento("Depredador " + id + " se reprodujo en (" + 
                                celdaDestino.getX() + "," + celdaDestino.getY() + ")");
        
        return nuevoDepredador;
    }
    
    /**
     * Registra que el depredador comió una presa
     */
    public void comer(Presa presa, Ecosistema ecosistema) {
        turnosSinComer = 0;
        turnosDesdeUltimaComida = 0;
        vecesComidoUltimos3Turnos++;
        
        // Registrar evento
        ecosistema.agregarEvento("Depredador " + id + " comió a Presa " + 
                                presa.getId() + " en (" + presa.getPosicionX() + 
                                "," + presa.getPosicionY() + ")");
    }
    
    /**
     * Verifica si el depredador debe morir por hambre (3 turnos sin comer)
     */
    public boolean debeMorirDeHambre() {
        return turnosSinComer >= 3;
    }
    
    /**
     * Actualiza los contadores del depredador al final de cada turno
     */
    public void actualizarContadores() {
        turnosSinComer++;
        turnosDesdeUltimaComida++;
        
        // Cada 3 turnos, resetear el contador de comidas recientes
        if (turnosDesdeUltimaComida >= 3) {
            vecesComidoUltimos3Turnos = 0;
            turnosDesdeUltimaComida = 0;
        }
    }
    
    /**
     * Procesa el turno del depredador
     * Incrementa contadores y verifica hambre
     */
    public void procesarTurno() {
        incrementarTurnosVivo();
        actualizarContadores();
    }
    
    // Getters y Setters
    
    public int getTurnosSinComer() {
        return turnosSinComer;
    }
    
    public void setTurnosSinComer(int turnosSinComer) {
        this.turnosSinComer = turnosSinComer;
    }
    
    public int getTurnosDesdeUltimaComida() {
        return turnosDesdeUltimaComida;
    }
    
    public void setTurnosDesdeUltimaComida(int turnosDesdeUltimaComida) {
        this.turnosDesdeUltimaComida = turnosDesdeUltimaComida;
    }
    
    public int getVecesComidoUltimos3Turnos() {
        return vecesComidoUltimos3Turnos;
    }
    
    public void setVecesComidoUltimos3Turnos(int vecesComidoUltimos3Turnos) {
        this.vecesComidoUltimos3Turnos = vecesComidoUltimos3Turnos;
    }
    
    @Override
    public String toString() {
        return "Depredador " + id + " en (" + posicionX + "," + posicionY + 
               ") - Sin comer: " + turnosSinComer + " turnos" +
               " - Comidas últimos 3 turnos: " + vecesComidoUltimos3Turnos +
               (estaMutado ? " [MUTADO]" : "");
    }
}