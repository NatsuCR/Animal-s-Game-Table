/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.*;
import java.util.List;
import java.util.Random;
import Datos.GestorEcosistema;

/**
 * Gestor que maneja toda la lógica de negocio de los Depredadores Métodos estáticos para mover, cazar, reproducir y procesar turnos
 */
public class GestorDepredador {

    /**
     * Mueve un depredador (busca presas o se mueve a celda vacía)
     */
    public static void mover(Depredador depredador, Ecosistema ecosistema) {
        // Primero buscar presas adyacentes
        List<Celda> celdasConPresas = GestorEcosistema.obtenerCeldasConPresasAdyacentes(
                ecosistema, depredador.getPosicionX(), depredador.getPosicionY()
        );

        if (!celdasConPresas.isEmpty()) {
            // Hay presas cerca, atacar una aleatoria
            Random rand = new Random();
            Celda celdaPresa = celdasConPresas.get(rand.nextInt(celdasConPresas.size()));

            // Guardar posición anterior
            int posXAnterior = depredador.getPosicionX();
            int posYAnterior = depredador.getPosicionY();

            // Comer la presa
            Presa presaComida = (Presa) celdaPresa.getContenido();

            // Eliminar la presa
            GestorEcosistema.eliminarAnimal(ecosistema, presaComida);

            // Mover el depredador a esa celda
            GestorEcosistema.moverAnimal(ecosistema, depredador, celdaPresa.getX(), celdaPresa.getY());

            // Registrar que comió
            comer(depredador, presaComida, ecosistema);
            return;
        }

        // No hay presas cerca, moverse a celda vacía
        List<Celda> celdasVacias = GestorEcosistema.obtenerCeldasVaciasAdyacentes(
                ecosistema, depredador.getPosicionX(), depredador.getPosicionY()
        );

        if (celdasVacias.isEmpty()) {
            return; // No hay donde moverse
        }

        // Moverse a celda vacía aleatoria
        Random rand = new Random();
        Celda celdaDestino = celdasVacias.get(rand.nextInt(celdasVacias.size()));

        // Guardar posición anterior
        int posXAnterior = depredador.getPosicionX();
        int posYAnterior = depredador.getPosicionY();

        GestorEcosistema.moverAnimal(ecosistema, depredador, celdaDestino.getX(), celdaDestino.getY());

        // Registrar evento
        ecosistema.agregarEvento("Depredador " + depredador.getId() + " se movió de ("
                + posXAnterior + "," + posYAnterior + ") a ("
                + celdaDestino.getX() + "," + celdaDestino.getY() + ")");
    }

    /**
     * Verifica si el depredador puede reproducirse Los depredadores mutados necesitan más comida (2 en lugar de 1) - trade-off
     */
    public static boolean puedeReproducirse(Depredador depredador) {
        // Depredadores mutados necesitan más comida para reproducirse - desventaja
        int comidasNecesarias = depredador.isEstaMutado() ? 2 : 1;
        return depredador.getVecesComidoUltimos3Turnos() >= comidasNecesarias;
    }

    /**
     * Crea un nuevo depredador en una celda vacía adyacente
     */
    public static Depredador reproducir(Depredador depredador, Ecosistema ecosistema) {
        // Obtener celdas vacías adyacentes
        List<Celda> celdasVacias = GestorEcosistema.obtenerCeldasVaciasAdyacentes(
                ecosistema, depredador.getPosicionX(), depredador.getPosicionY()
        );

        if (celdasVacias.isEmpty()) {
            return null; // No hay espacio
        }

        // Seleccionar una celda aleatoria
        Random rand = new Random();
        Celda celdaDestino = celdasVacias.get(rand.nextInt(celdasVacias.size()));

        // Crear nuevo depredador
        Depredador nuevoDepredador = new Depredador(celdaDestino.getX(), celdaDestino.getY());

        // Si el padre está mutado, la cría también (50% probabilidad)
        if (depredador.isEstaMutado() && rand.nextBoolean()) {
            nuevoDepredador.mutar();
        }

        // Registrar evento
        ecosistema.agregarEvento("Depredador " + depredador.getId() + " se reprodujo en ("
                + celdaDestino.getX() + "," + celdaDestino.getY() + ")");

        return nuevoDepredador;
    }

    /**
     * Registra que el depredador comió una presa
     */
    public static void comer(Depredador depredador, Presa presa, Ecosistema ecosistema) {
        depredador.setTurnosSinComer(0);
        depredador.setTurnosDesdeUltimaComida(0);
        depredador.setVecesComidoUltimos3Turnos(depredador.getVecesComidoUltimos3Turnos() + 1);

        // Registrar evento
        ecosistema.agregarEvento("Depredador " + depredador.getId() + " comió a Presa "
                + presa.getId() + " en (" + presa.getPosicionX()
                + "," + presa.getPosicionY() + ")");
    }

    /**
     * Verifica si el depredador debe morir por hambre Los depredadores mutados son más resistentes (4 turnos en lugar de 3)
     */
    public static boolean debeMorirDeHambre(Depredador depredador) {
        // Depredadores mutados aguantan más sin comer - ventaja evolutiva
        int turnosMaximos = depredador.isEstaMutado() ? 4 : 3;
        return depredador.getTurnosSinComer() >= turnosMaximos;
    }

    /**
     * Actualiza los contadores del depredador
     */
    public static void actualizarContadores(Depredador depredador) {
        depredador.setTurnosSinComer(depredador.getTurnosSinComer() + 1);
        depredador.setTurnosDesdeUltimaComida(depredador.getTurnosDesdeUltimaComida() + 1);

        // Cada 3 turnos, resetear el contador de comidas recientes
        if (depredador.getTurnosDesdeUltimaComida() >= 3) {
            depredador.setVecesComidoUltimos3Turnos(0);
            depredador.setTurnosDesdeUltimaComida(0);
        }
    }

    /**
     * Procesa el turno del depredador
     */
    public static void procesarTurno(Depredador depredador) {
        depredador.incrementarTurnosVivo();
        actualizarContadores(depredador);
    }
}
