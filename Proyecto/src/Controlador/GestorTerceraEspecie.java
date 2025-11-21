/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

/**
 *
 * @author jarav
 */

import Modelo.*;
import java.util.List;
import java.util.Random;
import Datos.GestorEcosistema;
/**
 * Gestor que maneja toda la lógica de negocio de la Tercera Especie (Carroñeros)
 * Métodos estáticos para mover, alimentarse, reproducir y procesar turnos
 */
public class GestorTerceraEspecie {
    
    /**
     * Mueve un carroñero (solo cada 2 turnos)
     */
    public static void mover(TerceraEspecie carronero, Ecosistema ecosistema) {
        // El carroñero se mueve más lento, solo cada 2 turnos
        if (carronero.getTurnosVivo() % 2 != 0) {
            return; // No se mueve este turno
        }
        
        // Obtener celdas vacías adyacentes
        List<Celda> celdasVacias = GestorEcosistema.obtenerCeldasVaciasAdyacentes(
            ecosistema, carronero.getPosicionX(), carronero.getPosicionY()
        );
        
        if (celdasVacias.isEmpty()) {
            return; // No hay donde moverse
        }
        
        // Moverse a celda vacía aleatoria
        Random rand = new Random();
        Celda celdaDestino = celdasVacias.get(rand.nextInt(celdasVacias.size()));
        
        // Guardar posición anterior
        int posXAnterior = carronero.getPosicionX();
        int posYAnterior = carronero.getPosicionY();
        
        GestorEcosistema.moverAnimal(ecosistema, carronero, celdaDestino.getX(), celdaDestino.getY());
        
        // Registrar evento
        ecosistema.agregarEvento("Carroñero " + carronero.getId() + " se movió de (" + 
                                posXAnterior + "," + posYAnterior + ") a (" + 
                                celdaDestino.getX() + "," + celdaDestino.getY() + ")");
    }
    
    /**
     * Verifica si el carroñero puede reproducirse
     */
    public static boolean puedeReproducirse(TerceraEspecie carronero) {
        return carronero.getVecesAlimentadoUltimos2Turnos() >= 1;
    }
    
    /**
     * Crea un nuevo carroñero en una celda vacía adyacente
     */
    public static TerceraEspecie reproducir(TerceraEspecie carronero, Ecosistema ecosistema) {
        // Obtener celdas vacías adyacentes
        List<Celda> celdasVacias = GestorEcosistema.obtenerCeldasVaciasAdyacentes(
            ecosistema, carronero.getPosicionX(), carronero.getPosicionY()
        );
        
        if (celdasVacias.isEmpty()) {
            return null; // No hay espacio
        }
        
        // Seleccionar una celda aleatoria
        Random rand = new Random();
        Celda celdaDestino = celdasVacias.get(rand.nextInt(celdasVacias.size()));
        
        // Crear nuevo carroñero
        TerceraEspecie nuevoCarronero = new TerceraEspecie(celdaDestino.getX(), celdaDestino.getY());
        
        // Si el padre está mutado, la cría también (50% probabilidad)
        if (carronero.isEstaMutado() && rand.nextBoolean()) {
            nuevoCarronero.mutar();
        }
        
        // Registrar evento
        ecosistema.agregarEvento("Carroñero " + carronero.getId() + " se reprodujo en (" + 
                                celdaDestino.getX() + "," + celdaDestino.getY() + ")");
        
        return nuevoCarronero;
    }
    
    /**
     * El carroñero se alimenta de un cadáver
     */
    public static void alimentarse(TerceraEspecie carronero, Animal cadaver, Ecosistema ecosistema) {
        carronero.setTurnosSinAlimento(0);
        carronero.setVecesAlimentadoUltimos2Turnos(carronero.getVecesAlimentadoUltimos2Turnos() + 1);
        carronero.setPudoComerEsteTurno(true);
        
        // Registrar evento
        ecosistema.agregarEvento("Carroñero " + carronero.getId() + " se alimentó de " + 
                                cadaver.getTipo() + " muerto en (" + 
                                cadaver.getPosicionX() + "," + 
                                cadaver.getPosicionY() + ")");
    }
    
    /**
     * Verifica si el carroñero debe morir de hambre
     * Los carroñeros son más resistentes, no mueren
     */
    public static boolean debeMorirDeHambre(TerceraEspecie carronero) {
        return false; // Los carroñeros no mueren de hambre
    }
    
    /**
     * Actualiza los contadores del carroñero
     */
    public static void actualizarContadores(TerceraEspecie carronero) {
        if (!carronero.isPudoComerEsteTurno()) {
            carronero.setTurnosSinAlimento(carronero.getTurnosSinAlimento() + 1);
        }
        
        // Cada 2 turnos, resetear el contador de alimentación reciente
        if (carronero.getTurnosVivo() % 2 == 0 && carronero.getTurnosVivo() > 0) {
            carronero.setVecesAlimentadoUltimos2Turnos(0);
        }
        
        carronero.setPudoComerEsteTurno(false);
    }
    
    /**
     * Procesa el turno del carroñero
     */
    public static void procesarTurno(TerceraEspecie carronero) {
        carronero.incrementarTurnosVivo();
        actualizarContadores(carronero);
    }
    
    /**
     * Descripción de la tercera especie para reportes
     */
    public static String getDescripcionEspecie() {
        return "CARROÑERO - Se alimenta de animales muertos. " +
               "No caza activamente. Se mueve lentamente (cada 2 turnos). " +
               "Se reproduce si ha comido al menos 1 vez en los últimos 2 turnos. " +
               "No muere de hambre (es más resistente).";
    }
    
    /**
     * Impacto de la tercera especie en cada escenario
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
}
