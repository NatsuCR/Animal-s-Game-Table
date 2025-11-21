package Modelo;

/**
 * Clase Modelo que representa un Depredador
 * SOLO contiene datos, sin lógica de negocio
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
    
    // Métodos abstractos heredados (delegados a GestorDepredador)
    
    @Override
    public void mover(Ecosistema ecosistema) {
        // Este método ya no se usa, toda la lógica está en GestorDepredador
    }
    
    @Override
    public boolean puedeReproducirse() {
        return vecesComidoUltimos3Turnos >= 1;
    }
    
    @Override
    public Animal reproducir(Ecosistema ecosistema) {
        // Este método ya no se usa, toda la lógica está en GestorDepredador
        return null;
    }
}