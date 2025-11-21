package Modelo;

/**
 * Clase Modelo que representa una Presa
 * SOLO contiene datos, sin lógica de negocio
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
    
    // Métodos abstractos heredados (delegados a GestorPresa)
    
    @Override
    public void mover(Ecosistema ecosistema) {
        // Este método ya no se usa, toda la lógica está en GestorPresa
    }
    
    @Override
    public boolean puedeReproducirse() {
        return turnosConsecutivosSobrevivido >= 2;
    }
    
    @Override
    public Animal reproducir(Ecosistema ecosistema) {
        // Este método ya no se usa, toda la lógica está en GestorPresa
        return null;
    }
}