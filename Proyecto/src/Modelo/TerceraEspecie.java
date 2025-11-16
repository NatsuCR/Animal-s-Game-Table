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
 
 * 
 * Clase que representa una Tercera Especie en el ecosistema: CARROÑERO
 * 
 * Características del Carroñero:
 * - Se alimenta de animales muertos (cuando un depredador muere de hambre)
 * - No caza activamente, espera restos
 * - Se mueve lentamente (menos que presas y depredadores)
 * - Puede reproducirse si ha encontrado alimento al menos 1 vez en los últimos 2 turnos
 * - No puede morir de hambre (es más resistente)
 * 
 * Impacto en el ecosistema:
 * - EQUILIBRADO: Limpia cadáveres, mantiene el ecosistema limpio
 * - DEPREDADORES DOMINANTES: Ayuda cuando depredadores mueren, pero no cambia mucho
 * - PRESAS DOMINANTES: Tiene poco impacto ya que hay menos muertes
 */
public class TerceraEspecie extends Animal {
    
    // Atributos específicos del Carroñero
    private int turnosSinAlimento;
    private int vecesAlimentadoUltimos2Turnos;
    private boolean pudoComerEsteTurno;
    
    // Constructor vacío
    public TerceraEspecie() {
        super();
        this.tipo = "Carroñero";
        this.turnosSinAlimento = 0;
        this.vecesAlimentadoUltimos2Turnos = 0;
        this.pudoComerEsteTurno = false;
    }
    
    // Constructor con posición
    public TerceraEspecie(int posicionX, int posicionY) {
        super(posicionX, posicionY, "Carroñero");
        this.turnosSinAlimento = 0;
        this.vecesAlimentadoUltimos2Turnos = 0;
        this.pudoComerEsteTurno = false;
    }
    
    /**
     * El carroñero se mueve lentamente, buscando celdas vacías
     * Solo se mueve cada 2 turnos (más lento que las otras especies)
     */
    @Override
    public void mover(Ecosistema ecosistema) {
        // El carroñero se mueve más lento, solo cada 2 turnos
        if (turnosVivo % 2 != 0) {
            // No se mueve este turno
            return;
        }
        
        // Obtener celdas vacías adyacentes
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
        ecosistema.agregarEvento("Carroñero " + id + " se movió de (" + 
                                posicionX + "," + posicionY + ") a (" + 
                                celdaDestino.getX() + "," + celdaDestino.getY() + ")");
    }
    
    /**
     * El carroñero puede reproducirse si ha comido al menos 1 vez en los últimos 2 turnos
     */
    @Override
    public boolean puedeReproducirse() {
        return vecesAlimentadoUltimos2Turnos >= 1;
    }
    
    /**
     * Crea un nuevo carroñero en una celda vacía adyacente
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
        
        // Crear nuevo carroñero
        TerceraEspecie nuevoCarronero = new TerceraEspecie(celdaDestino.getX(), 
                                                           celdaDestino.getY());
        
        // Si el carroñero padre está mutado, la cría también (50% probabilidad)
        if (this.estaMutado && rand.nextBoolean()) {
            nuevoCarronero.mutar();
        }
        
        // Registrar evento
        ecosistema.agregarEvento("Carroñero " + id + " se reprodujo en (" + 
                                celdaDestino.getX() + "," + celdaDestino.getY() + ")");
        
        return nuevoCarronero;
    }
    
    /**
     * El carroñero se alimenta de un cadáver (animal muerto)
     * Este método se llama desde el ecosistema cuando hay un animal muerto cerca
     */
    public void alimentarse(Animal cadaver, Ecosistema ecosistema) {
        turnosSinAlimento = 0;
        vecesAlimentadoUltimos2Turnos++;
        pudoComerEsteTurno = true;
        
        // Registrar evento
        ecosistema.agregarEvento("Carroñero " + id + " se alimentó de " + 
                                cadaver.getTipo() + " muerto en (" + 
                                cadaver.getPosicionX() + "," + 
                                cadaver.getPosicionY() + ")");
    }
    
    /**
     * Verifica si hay cadáveres cerca (celdas con animales muertos)
     * Por ahora, los carroñeros no mueren, son más resistentes
     * @return false siempre (no mueren de hambre)
     */
    public boolean debeMorirDeHambre() {
        // Los carroñeros son más resistentes, no mueren de hambre
        return false;
    }
    
    /**
     * Actualiza los contadores del carroñero al final de cada turno
     */
    public void actualizarContadores() {
        if (!pudoComerEsteTurno) {
            turnosSinAlimento++;
        }
        
        // Cada 2 turnos, resetear el contador de alimentación reciente
        if (turnosVivo % 2 == 0 && turnosVivo > 0) {
            vecesAlimentadoUltimos2Turnos = 0;
        }
        
        pudoComerEsteTurno = false;
    }
    
    /**
     * Procesa el turno del carroñero
     * Incrementa contadores
     */
    public void procesarTurno() {
        incrementarTurnosVivo();
        actualizarContadores();
    }
    
    /**
     * Descripción de la tercera especie para reportes y análisis
     * @return String con descripción
     */
    public static String getDescripcionEspecie() {
        return "CARROÑERO - Se alimenta de animales muertos. " +
               "No caza activamente. Se mueve lentamente (cada 2 turnos). " +
               "Se reproduce si ha comido al menos 1 vez en los últimos 2 turnos. " +
               "No muere de hambre (es más resistente).";
    }
    
    /**
     * Impacto de la tercera especie en cada escenario
     * @param escenario Nombre del escenario
     * @return String con análisis del impacto
     */
    public static String getImpactoEnEscenario(String escenario) {
        switch (escenario.toLowerCase()) {
            case "equilibrado":
                return "IMPACTO EN EQUILIBRADO: Los carroñeros limpian cadáveres y " +
                       "se reproducen moderadamente. Mantienen el ecosistema limpio " +
                       "sin alterar el balance entre presas y depredadores.";
                       
            case "depredadores dominantes":
            case "depredadoresdominantes":
                return "IMPACTO EN DEPREDADORES DOMINANTES: Cuando los depredadores " +
                       "mueren por hambre (tras extinguir presas), los carroñeros " +
                       "se alimentan de sus cadáveres y pueden aumentar su población. " +
                       "Sin embargo, eventualmente también decrecen por falta de alimento.";
                       
            case "presas dominantes":
            case "presasdominantes":
                return "IMPACTO EN PRESAS DOMINANTES: Hay menos muertes en este escenario, " +
                       "por lo que los carroñeros tienen menos alimento disponible. " +
                       "Se reproducen poco y su población permanece baja.";
                       
            default:
                return "Escenario no reconocido.";
        }
    }
    
    // Getters y Setters
    
    public int getTurnosSinAlimento() {
        return turnosSinAlimento;
    }
    
    public void setTurnosSinAlimento(int turnosSinAlimento) {
        this.turnosSinAlimento = turnosSinAlimento;
    }
    
    public int getVecesAlimentadoUltimos2Turnos() {
        return vecesAlimentadoUltimos2Turnos;
    }
    
    public void setVecesAlimentadoUltimos2Turnos(int vecesAlimentadoUltimos2Turnos) {
        this.vecesAlimentadoUltimos2Turnos = vecesAlimentadoUltimos2Turnos;
    }
    
    public boolean isPudoComerEsteTurno() {
        return pudoComerEsteTurno;
    }
    
    public void setPudoComerEsteTurno(boolean pudoComerEsteTurno) {
        this.pudoComerEsteTurno = pudoComerEsteTurno;
    }
    
    @Override
    public String toString() {
        return "Carroñero " + id + " en (" + posicionX + "," + posicionY + 
               ") - Sin alimento: " + turnosSinAlimento + " turnos" +
               " - Alimentado últimos 2 turnos: " + vecesAlimentadoUltimos2Turnos +
               (estaMutado ? " [MUTADO]" : "");
    }
}