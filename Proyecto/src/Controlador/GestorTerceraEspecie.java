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
 * Gestor que maneja toda la lógica de negocio de la Tercera Especie (Carroñeros) Métodos estáticos para mover, alimentarse, reproducir y procesar turnos
 */
public class GestorTerceraEspecie {

    /**
     * Mueve un carroñero (solo cada 2 turnos)
     */
    public static void mover(TerceraEspecie carronero, Ecosistema ecosistema) {
        // Buscar el cadáver más cercano en TODO el ecosistema
        Cadaver cadaverMasCercano = buscarCadaverMasCercano(carronero, ecosistema);

        if (cadaverMasCercano == null) {
            // No hay cadáveres, moverse aleatoriamente
            moverAleatorio(carronero, ecosistema);
            return;
        }

        // Hay un cadáver, moverse HACIA él
        int xCarronero = carronero.getPosicionX();
        int yCarronero = carronero.getPosicionY();
        int xCadaver = cadaverMasCercano.getPosicionX();
        int yCadaver = cadaverMasCercano.getPosicionY();

        // Calcular dirección hacia el cadáver
        int dirX = 0;
        int dirY = 0;

        if (xCadaver < xCarronero) {
            dirX = -1; // Mover arriba
        } else if (xCadaver > xCarronero) {
            dirX = 1; // Mover abajo
        }
        if (yCadaver < yCarronero) {
            dirY = -1; // Mover izquierda
        } else if (yCadaver > yCarronero) {
            dirY = 1; // Mover derecha
        }
        // Intentar moverse en dirección X primero
        if (dirX != 0) {
            int nuevoX = xCarronero + dirX;
            if (puedeMoverse(nuevoX, yCarronero, ecosistema)) {
                moverA(carronero, nuevoX, yCarronero, ecosistema, "hacia cadáver");
                return;
            }
        }

        // Si no pudo moverse en X, intentar en Y
        if (dirY != 0) {
            int nuevoY = yCarronero + dirY;
            if (puedeMoverse(xCarronero, nuevoY, ecosistema)) {
                moverA(carronero, xCarronero, nuevoY, ecosistema, "hacia cadáver");
                return;
            }
        }

        // Si no puede moverse hacia el cadáver, moverse aleatoriamente
        moverAleatorio(carronero, ecosistema);
    }

    /**
     * Busca el cadáver más cercano al carroñero en todo el ecosistema
     */
    private static Cadaver buscarCadaverMasCercano(TerceraEspecie carronero, Ecosistema ecosistema) {
        if (ecosistema.getCadaveres().isEmpty()) {
            return null;
        }

        Cadaver masCercano = null;
        int distanciaMinima = Integer.MAX_VALUE;

        for (Cadaver cadaver : ecosistema.getCadaveres()) {
            int distancia = calcularDistanciaManhattan(
                    carronero.getPosicionX(), carronero.getPosicionY(),
                    cadaver.getPosicionX(), cadaver.getPosicionY()
            );

            if (distancia < distanciaMinima) {
                distanciaMinima = distancia;
                masCercano = cadaver;
            }
        }

        return masCercano;
    }

    /**
     * Calcula la distancia Manhattan entre dos puntos
     */
    private static int calcularDistanciaManhattan(int x1, int y1, int x2, int y2) {
        return Math.abs(x1 - x2) + Math.abs(y1 - y2);
    }

    /**
     * Verifica si el carroñero puede moverse a una posición
     */
    private static boolean puedeMoverse(int x, int y, Ecosistema ecosistema) {
        // Verificar límites
        if (x < 0 || x >= Ecosistema.TAMANO_MATRIZ || y < 0 || y >= Ecosistema.TAMANO_MATRIZ) {
            return false;
        }

        Celda celda = ecosistema.getMatriz()[x][y];

        // Puede moverse si está vacía o tiene un cadáver
        return celda.estaVacia() || celda.tieneCadaver();
    }

    /**
     * Mueve el carroñero a una posición específica
     */
    private static void moverA(TerceraEspecie carronero, int x, int y, Ecosistema ecosistema, String motivo) {
        int posXAnterior = carronero.getPosicionX();
        int posYAnterior = carronero.getPosicionY();

        GestorEcosistema.moverAnimal(ecosistema, carronero, x, y);

        ecosistema.agregarEvento("Carroñero " + carronero.getId() + " se movió " + motivo + " de ("
                + posXAnterior + "," + posYAnterior + ") a (" + x + "," + y + ")");
    }

    /**
     * Mueve el carroñero aleatoriamente a una celda vacía adyacente
     */
    private static void moverAleatorio(TerceraEspecie carronero, Ecosistema ecosistema) {
        List<Celda> celdasVacias = GestorEcosistema.obtenerCeldasVaciasAdyacentes(
                ecosistema, carronero.getPosicionX(), carronero.getPosicionY()
        );

        if (celdasVacias.isEmpty()) {
            return; // No hay donde moverse
        }

        Random rand = new Random();
        Celda celdaDestino = celdasVacias.get(rand.nextInt(celdasVacias.size()));

        moverA(carronero, celdaDestino.getX(), celdaDestino.getY(), ecosistema, "aleatoriamente");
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
        ecosistema.agregarEvento("Carroñero " + carronero.getId() + " se reprodujo en ("
                + celdaDestino.getX() + "," + celdaDestino.getY() + ")");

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
        ecosistema.agregarEvento("Carroñero " + carronero.getId() + " se alimentó de "
                + cadaver.getTipo() + " muerto en ("
                + cadaver.getPosicionX() + ","
                + cadaver.getPosicionY() + ")");
    }

    /**
     * Verifica si el carroñero debe morir de hambre Los carroñeros mutados son súper resistentes (8 turnos en lugar de 5)
     */
    public static boolean debeMorirDeHambre(TerceraEspecie carronero) {
        // Carroñeros normales: mueren tras 5 turnos sin comer
        // Carroñeros mutados: metabolismo ultra-eficiente, mueren tras 8 turnos
        int turnosMaximos = carronero.isEstaMutado() ? 8 : 5;
        return carronero.getTurnosSinAlimento() >= turnosMaximos;
    }

    /**
     * Actualiza los contadores del carroñero
     */
    public static void actualizarContadores(TerceraEspecie carronero) {
        if (!carronero.isPudoComerEsteTurno()) {
            carronero.setTurnosSinAlimento(carronero.getTurnosSinAlimento() + 1);
        }

        // Resetear el contador de alimentación cada 2 turnos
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
        return "CARROÑERO - Se alimenta de animales muertos. "
                + "Se reproduce si ha comido al menos 1 vez en los últimos 2 turnos. "
                + "Muere a los 5 turnos sin haber comido, mucho más resistente que los demás.";
    }

    /**
     * Impacto de la tercera especie en cada escenario
     */
    public static String getImpactoEnEscenario(String escenario) {
        switch (escenario.toLowerCase()) {
            case "equilibrado":
                return "IMPACTO EN EQUILIBRADO: Los carroñeros limpian cadáveres y "
                        + "se reproducen moderadamente. Mantienen el ecosistema limpio "
                        + "sin alterar el balance entre presas y depredadores.";

            case "depredadores dominantes":
            case "depredadoresdominantes":
                return "IMPACTO EN DEPREDADORES DOMINANTES: Cuando los depredadores "
                        + "mueren por hambre (tras extinguir presas), los carroñeros "
                        + "se alimentan de sus cadáveres y pueden aumentar su población. "
                        + "Sin embargo, eventualmente también decrecen por falta de alimento.";

            case "presas dominantes":
            case "presasdominantes":
                return "IMPACTO EN PRESAS DOMINANTES: Hay menos muertes en este escenario, "
                        + "por lo que los carroñeros tienen menos alimento disponible. "
                        + "Se reproducen poco y su población permanece baja.";

            default:
                return "Escenario no reconocido.";
        }
    }
}
