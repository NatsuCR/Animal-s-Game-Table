package Controlador;

import Modelo.*;
import java.util.List;
import java.util.Random;
import Datos.GestorEcosistema;
/**
 * Gestor que maneja toda la lógica de negocio de las Presas Métodos estáticos
 * para mover, reproducir y procesar turnos
 */
public class GestorPresa {

    /**
     * Mueve una presa a una celda vacía adyacente aleatoria
     */
    public static void mover(Presa presa, Ecosistema ecosistema) {
        // Obtener celdas vacías adyacentes
        List<Celda> celdasVacias = GestorEcosistema.obtenerCeldasVaciasAdyacentes(
                ecosistema, presa.getPosicionX(), presa.getPosicionY()
        );

        if (celdasVacias.isEmpty()) {
            // No hay donde moverse, se queda en su lugar
            return;
        }

        // Seleccionar una celda aleatoria
        Random rand = new Random();
        Celda celdaDestino = celdasVacias.get(rand.nextInt(celdasVacias.size()));

        // Guardar posición anterior para el evento
        int posXAnterior = presa.getPosicionX();
        int posYAnterior = presa.getPosicionY();

        // Mover la presa
        GestorEcosistema.moverAnimal(ecosistema, presa, celdaDestino.getX(), celdaDestino.getY());

        // Registrar evento
        ecosistema.agregarEvento("Presa " + presa.getId() + " se movió de ("
                + posXAnterior + "," + posYAnterior + ") a ("
                + celdaDestino.getX() + "," + celdaDestino.getY() + ")");
    }

    /**
     * Verifica si la presa puede reproducirse
     */
    public static boolean puedeReproducirse(Presa presa) {
        return presa.getTurnosConsecutivosSobrevivido() >= 2;
    }

    /**
     * Crea una nueva presa en una celda vacía adyacente
     */
    public static Presa reproducir(Presa presa, Ecosistema ecosistema) {
        // Obtener celdas vacías adyacentes
        List<Celda> celdasVacias = GestorEcosistema.obtenerCeldasVaciasAdyacentes(
                ecosistema, presa.getPosicionX(), presa.getPosicionY()
        );

        if (celdasVacias.isEmpty()) {
            return null; // No hay espacio para reproducirse
        }

        // Seleccionar una celda aleatoria
        Random rand = new Random();
        Celda celdaDestino = celdasVacias.get(rand.nextInt(celdasVacias.size()));

        // Crear nueva presa
        Presa nuevaPresa = new Presa(celdaDestino.getX(), celdaDestino.getY());

        // Si la presa padre está mutada, la cría también (50% probabilidad)
        if (presa.isEstaMutado() && rand.nextBoolean()) {
            nuevaPresa.mutar();
        }

        // Registrar evento
        ecosistema.agregarEvento("Presa " + presa.getId() + " se reprodujo en ("
                + celdaDestino.getX() + "," + celdaDestino.getY() + ")");

        return nuevaPresa;
    }

    /**
     * Incrementa el contador de turnos consecutivos sobrevividos
     */
    public static void incrementarTurnosConsecutivos(Presa presa) {
        presa.setTurnosConsecutivosSobrevivido(presa.getTurnosConsecutivosSobrevivido() + 1);
    }

    /**
     * Resetea el contador cuando la presa es atacada
     */
    public static void resetearTurnosConsecutivos(Presa presa) {
        presa.setTurnosConsecutivosSobrevivido(0);
    }

    /**
     * Procesa el turno de la presa
     */
    public static void procesarTurno(Presa presa) {
        presa.incrementarTurnosVivo();
        incrementarTurnosConsecutivos(presa);
    }
}
