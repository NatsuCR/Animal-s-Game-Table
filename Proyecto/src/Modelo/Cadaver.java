/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

/**
 *
 * @author aleja
 */
public class Cadaver extends Animal {
    
    private int turnosEnDescomposicion;
    private String tipoOriginal; // "Presa" o "Depredador"
    
    public Cadaver(int x, int y, String tipoOriginal) {
        // El constructor de Animal requiere 3 parámetros: x, y, tipo
        super(x, y, "Cadaver");
        this.tipoOriginal = tipoOriginal;
        this.turnosEnDescomposicion = 0;
    }
    
    // Implementar métodos abstractos (aunque los cadáveres no se muevan ni reproduzcan)
    
    @Override
    public void mover(Ecosistema ecosistema) {
        // Los cadáveres no se mueven
    }
    
    @Override
    public boolean puedeReproducirse() {
        // Los cadáveres no se reproducen
        return false;
    }
    
    @Override
    public Animal reproducir(Ecosistema ecosistema) {
        // Los cadáveres no se reproducen
        return null;
    }
    
    // Métodos específicos de Cadaver
    
    @Override
    public String getTipo() {
        return "Cadáver (" + tipoOriginal + ")";
    }
    
    public void incrementarDescomposicion() {
        this.turnosEnDescomposicion++;
    }
    
    public int getTurnosEnDescomposicion() {
        return turnosEnDescomposicion;
    }
    
    public String getTipoOriginal() {
        return tipoOriginal;
    }
    
    public boolean estaDescompuesto() {
        // Los cadáveres duran 3 turnos
        return turnosEnDescomposicion >= 3;
    }
    
    @Override
    public String toString() {
        return "Cadáver de " + tipoOriginal + " [" + getPosicionX() + "," + getPosicionY() + 
               "] (Descomposición: turno " + turnosEnDescomposicion + "/3)";
    }
}