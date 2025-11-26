package Controlador;

import Modelo.*;
import Datos.GestorEcosistema;
import Datos.GestorArchivos;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Controlador que maneja toda la lógica de negocio del Ecosistema Ejecuta turnos, procesa movimientos, reproducciones y muertes Delega la lógica específica de cada animal a sus gestores correspondientes
 */
public class EcosistemaControlador {

    private Ecosistema ecosistema;

    // Constructor vacío
    public EcosistemaControlador() {
    }

    // Constructor con ecosistema
    public EcosistemaControlador(Ecosistema ecosistema) {
        this.ecosistema = ecosistema;
    }

    /**
     * Crea un nuevo ecosistema con la configuración especificada
     */
    public Ecosistema crearEcosistema(ConfiguracionEscenario configuracion) {
        this.ecosistema = new Ecosistema(configuracion);

        // Inicializar matriz
        GestorEcosistema.inicializarMatriz(ecosistema);

        return ecosistema;
    }

    /**
     * Puebla el ecosistema con animales en posiciones aleatorias
     */
    public void poblarEcosistema() {
        // Generar posiciones aleatorias de animales
        generarPosicionesAleatorias();

        // Guardar estado inicial (turno 0)
        GestorEcosistema.guardarEstadoActual(ecosistema);
    }

    /**
     * Genera las posiciones aleatorias iniciales de todos los animales
     */
    private void generarPosicionesAleatorias() {
        Random rand = new Random();
        ConfiguracionEscenario config = ecosistema.getConfiguracion();

        // Crear presas
        for (int i = 0; i < config.getCantidadPresasIniciales(); i++) {
            Celda celdaVacia = GestorEcosistema.obtenerCeldaVaciaAleatoria(ecosistema);
            if (celdaVacia != null) {
                Presa presa = new Presa(celdaVacia.getX(), celdaVacia.getY());
                ecosistema.getPresas().add(presa);
                celdaVacia.colocarAnimal(presa);

                // Aplicar mutación si está activa (10% probabilidad)
                if (config.getExtensionActiva().contains("mutacion") && rand.nextInt(100) < 10) {
                    presa.mutar();
                }
            }
        }

        // Crear depredadores
        for (int i = 0; i < config.getCantidadDepredadoresIniciales(); i++) {
            Celda celdaVacia = GestorEcosistema.obtenerCeldaVaciaAleatoria(ecosistema);
            if (celdaVacia != null) {
                Depredador depredador = new Depredador(celdaVacia.getX(), celdaVacia.getY());
                ecosistema.getDepredadores().add(depredador);
                celdaVacia.colocarAnimal(depredador);

                // Aplicar mutación si está activa (10% probabilidad)
                if (config.getExtensionActiva().contains("mutacion") && rand.nextInt(100) < 10) {
                    depredador.mutar();
                }
            }
        }

        // Crear tercera especie si está activa
        if (config.getExtensionActiva().contains("tercera")) {
            for (int i = 0; i < config.getCantidadTerceraEspecieIniciales(); i++) {
                Celda celdaVacia = GestorEcosistema.obtenerCeldaVaciaAleatoria(ecosistema);
                if (celdaVacia != null) {
                    TerceraEspecie carronero = new TerceraEspecie(celdaVacia.getX(), celdaVacia.getY());
                    ecosistema.getTercerasEspecies().add(carronero);
                    celdaVacia.colocarAnimal(carronero);

                    // Aplicar mutación si está activa (10% probabilidad)
                    if (config.getExtensionActiva().contains("mutacion") && rand.nextInt(100) < 10) {
                        carronero.mutar();
                    }
                }
            }
        }
    }

    /**
     * Ejecuta un turno completo de la simulación
     */
    public void ejecutarTurno() {
        if (ecosistema.haTerminado()) {
            ecosistema.setSimulacionActiva(false);
            return;
        }

        ecosistema.incrementarTurno();
        ecosistema.limpiarEventos();

        ecosistema.agregarEvento("=== INICIO TURNO " + ecosistema.getTurnoActual() + " ===");

        // 1. Movimiento de todos los animales
        moverTodosLosAnimales();

        // 2. Procesar reproducciones
        procesarReproducciones();

        // 3. Procesar muertes (hambre)
        procesarMuertes();

        procesarCadaveres();

        // 4. Actualizar contadores de todos los animales
        actualizarContadores();

        // 5. Verificar extinciones
        verificarExtincion();

        // 6. Guardar estado del turno
        GestorEcosistema.guardarEstadoActual(ecosistema);

        ecosistema.agregarEvento("=== FIN TURNO " + ecosistema.getTurnoActual() + " ===");
    }

    /**
     * Mueve todos los animales del ecosistema usando sus gestores
     */
    private void moverTodosLosAnimales() {
        ecosistema.agregarEvento("--- Fase de Movimiento ---");

        // Mover presas usando GestorPresa
        List<Presa> presasTemp = new ArrayList<>(ecosistema.getPresas());
        for (Presa presa : presasTemp) {
            GestorPresa.mover(presa, ecosistema);
        }

        // Mover depredadores usando GestorDepredador
        List<Depredador> depredadoresTemp = new ArrayList<>(ecosistema.getDepredadores());
        for (Depredador depredador : depredadoresTemp) {
            GestorDepredador.mover(depredador, ecosistema);
        }

        // Mover tercera especie usando GestorTerceraEspecie
        List<TerceraEspecie> tercerasTemp = new ArrayList<>(ecosistema.getTercerasEspecies());
        for (TerceraEspecie tercera : tercerasTemp) {
            GestorTerceraEspecie.mover(tercera, ecosistema);
        }
    }

    /**
     * Procesa las reproducciones de todos los animales usando sus gestores
     */
    private void procesarReproducciones() {
        ecosistema.agregarEvento("--- Fase de Reproducción ---");

        Celda[][] matriz = ecosistema.getMatriz();

        // Reproducción de presas usando GestorPresa
        List<Presa> presasTemp = new ArrayList<>(ecosistema.getPresas());
        for (Presa presa : presasTemp) {
            if (GestorPresa.puedeReproducirse(presa)) {
                Presa nuevaPresa = GestorPresa.reproducir(presa, ecosistema);
                if (nuevaPresa != null) {
                    ecosistema.getPresas().add(nuevaPresa);
                    matriz[nuevaPresa.getPosicionX()][nuevaPresa.getPosicionY()].colocarAnimal(nuevaPresa);
                }
            }
        }

        // Reproducción de depredadores usando GestorDepredador
        List<Depredador> depredadoresTemp = new ArrayList<>(ecosistema.getDepredadores());
        for (Depredador depredador : depredadoresTemp) {
            if (GestorDepredador.puedeReproducirse(depredador)) {
                Depredador nuevoDepredador = GestorDepredador.reproducir(depredador, ecosistema);
                if (nuevoDepredador != null) {
                    ecosistema.getDepredadores().add(nuevoDepredador);
                    matriz[nuevoDepredador.getPosicionX()][nuevoDepredador.getPosicionY()].colocarAnimal(nuevoDepredador);
                }
            }
        }

        // Reproducción de tercera especie usando GestorTerceraEspecie
        List<TerceraEspecie> tercerasTemp = new ArrayList<>(ecosistema.getTercerasEspecies());
        for (TerceraEspecie tercera : tercerasTemp) {
            if (GestorTerceraEspecie.puedeReproducirse(tercera)) {
                TerceraEspecie nuevaTercera = GestorTerceraEspecie.reproducir(tercera, ecosistema);
                if (nuevaTercera != null) {
                    ecosistema.getTercerasEspecies().add(nuevaTercera);
                    matriz[nuevaTercera.getPosicionX()][nuevaTercera.getPosicionY()].colocarAnimal(nuevaTercera);
                }
            }
        }
    }

    /**
     * Procesa las muertes por hambre usando gestores
     */
    private void procesarMuertes() {
    ecosistema.agregarEvento("--- Fase de Muerte ---");
    
    Celda[][] matriz = ecosistema.getMatriz();
    List<Depredador> depredadoresAEliminar = new ArrayList<>();
    List<TerceraEspecie> carronerosAEliminar = new ArrayList<>();
    
    // Procesar muerte de depredadores por hambre
    for (Depredador depredador : ecosistema.getDepredadores()) {
        if (GestorDepredador.debeMorirDeHambre(depredador)) {
            depredadoresAEliminar.add(depredador);
            
            ecosistema.agregarEvento("Depredador " + depredador.getId() + " murió de hambre en (" +
                depredador.getPosicionX() + "," + depredador.getPosicionY() + ")");
            
            // Crear cadáver en esa posición
            Cadaver cadaver = new Cadaver(depredador.getPosicionX(), depredador.getPosicionY(), "Depredador");
            ecosistema.getCadaveres().add(cadaver);
            matriz[cadaver.getPosicionX()][cadaver.getPosicionY()].colocarAnimal(cadaver);
        }
    }
    
    // Procesar muerte de carroñeros por hambre
    for (TerceraEspecie carronero : ecosistema.getTercerasEspecies()) {
        if (GestorTerceraEspecie.debeMorirDeHambre(carronero)) {
            carronerosAEliminar.add(carronero);
            
            ecosistema.agregarEvento("Carroñero " + carronero.getId() + " murió de hambre en (" +
                carronero.getPosicionX() + "," + carronero.getPosicionY() + ")");
            
            // Crear cadáver (otros carroñeros pueden comerlo - canibalismo en situación extrema)
            Cadaver cadaver = new Cadaver(carronero.getPosicionX(), carronero.getPosicionY(), "Carroñero");
            ecosistema.getCadaveres().add(cadaver);
            matriz[cadaver.getPosicionX()][cadaver.getPosicionY()].colocarAnimal(cadaver);
        }
    }
    
    // Eliminar animales muertos de las listas
    ecosistema.getDepredadores().removeAll(depredadoresAEliminar);
    ecosistema.getTercerasEspecies().removeAll(carronerosAEliminar);
}

    private void procesarCadaveres() {
        Celda[][] matriz = ecosistema.getMatriz();
        List<Cadaver> cadaveresAEliminar = new ArrayList<>();

        for (Cadaver cadaver : ecosistema.getCadaveres()) {
            int x = cadaver.getPosicionX();
            int y = cadaver.getPosicionY();

            // Verificar si hay un carroñero EN LA MISMA celda
            Celda celdaCadaver = matriz[x][y];
            boolean hayCarroneroEncima = false;

            if (!celdaCadaver.estaVacia()) {
                Animal contenido = celdaCadaver.getContenido();

                // Si el contenido es TerceraEspecie, el carroñero se lo está comiendo
                if (contenido instanceof TerceraEspecie) {
                    GestorTerceraEspecie.alimentarse((TerceraEspecie) contenido, cadaver, ecosistema);
                    hayCarroneroEncima = true;
                    cadaveresAEliminar.add(cadaver);
                    ecosistema.agregarEvento("Cadáver en (" + x + "," + y + ") fue consumido por carroñero");
                    continue;
                }

                // Si el contenido es el mismo cadáver, está intacto
                if (contenido instanceof Cadaver && contenido == cadaver) {
                    // El cadáver sigue ahí sin ser comido
                    cadaver.incrementarDescomposicion();

                    if (cadaver.estaDescompuesto()) {
                        cadaveresAEliminar.add(cadaver);
                        celdaCadaver.removerAnimal();
                        ecosistema.agregarEvento("Cadáver en (" + x + "," + y + ") se descompuso completamente");
                    }
                }
            }
        }

        ecosistema.getCadaveres().removeAll(cadaveresAEliminar);
    }

    /**
     * Los carroñeros cercanos se alimentan de un cadáver usando GestorTerceraEspecie
     */
    private void alimentarCarronerosDelCadaver(Animal cadaver) {
        if (ecosistema.getTercerasEspecies().isEmpty()) {
            return;
        }

        int x = cadaver.getPosicionX();
        int y = cadaver.getPosicionY();

        for (TerceraEspecie carronero : ecosistema.getTercerasEspecies()) {
            int distX = Math.abs(carronero.getPosicionX() - x);
            int distY = Math.abs(carronero.getPosicionY() - y);

            // Solo adyacente directo (arriba, abajo, izquierda, derecha) - NO diagonales
            if ((distX == 1 && distY == 0) || (distX == 0 && distY == 1)) {
                GestorTerceraEspecie.alimentarse(carronero, cadaver, ecosistema);
            }
        }
    }

    /**
     * Actualiza los contadores de todos los animales usando sus gestores
     */
    private void actualizarContadores() {
        for (Presa presa : ecosistema.getPresas()) {
            GestorPresa.procesarTurno(presa);
        }

        for (Depredador depredador : ecosistema.getDepredadores()) {
            GestorDepredador.procesarTurno(depredador);
        }

        for (TerceraEspecie tercera : ecosistema.getTercerasEspecies()) {
            GestorTerceraEspecie.procesarTurno(tercera);
        }
    }

    /**
     * Verifica si alguna especie se extinguió
     */
    private void verificarExtincion() {
        // Contar especies extintas
        boolean presasExtintas = ecosistema.getPresas().isEmpty();
        boolean depredadoresExtintos = ecosistema.getDepredadores().isEmpty();
        boolean carronerosExtintos = ecosistema.getTercerasEspecies().isEmpty();

        // Registrar extinciones individuales (solo la primera vez)
        if (presasExtintas && ecosistema.getTurnoActual() > 0) {
            // Verificar si ya se registró antes
            boolean yaRegistrado = false;
            for (String evento : ecosistema.getEventosActuales()) {
                if (evento.contains("Las presas se han extinguido")) {
                    yaRegistrado = true;
                    break;
                }
            }
            if (!yaRegistrado) {
                ecosistema.agregarEvento("¡EXTINCIÓN! Las presas se han extinguido en el turno "
                        + ecosistema.getTurnoActual());
            }
        }

        if (depredadoresExtintos && ecosistema.getTurnoActual() > 0) {
            boolean yaRegistrado = false;
            for (String evento : ecosistema.getEventosActuales()) {
                if (evento.contains("Los depredadores se han extinguido")) {
                    yaRegistrado = true;
                    break;
                }
            }
            if (!yaRegistrado) {
                ecosistema.agregarEvento("¡EXTINCIÓN! Los depredadores se han extinguido en el turno "
                        + ecosistema.getTurnoActual());
            }
        }

        if (carronerosExtintos && ecosistema.getTurnoActual() > 0) {
            boolean yaRegistrado = false;
            for (String evento : ecosistema.getEventosActuales()) {
                if (evento.contains("Los carroñeros se han extinguido")) {
                    yaRegistrado = true;
                    break;
                }
            }
            if (!yaRegistrado) {
                ecosistema.agregarEvento("¡EXTINCIÓN! Los carroñeros se han extinguido en el turno "
                        + ecosistema.getTurnoActual());
            }
        }

        // La simulación SOLO termina cuando TODAS las especies están extintas
        if (presasExtintas && depredadoresExtintos && carronerosExtintos) {
            ecosistema.setHayExtincion(true);
            ecosistema.agregarEvento("¡COLAPSO TOTAL! Todas las especies se han extinguido en el turno "
                    + ecosistema.getTurnoActual());
        }
    }

    /**
     * Inicia la simulación
     */
    public void iniciarSimulacion() {
        ecosistema.setSimulacionActiva(true);
    }

    /**
     * Pausa la simulación
     */
    public void pausarSimulacion() {
        ecosistema.setSimulacionActiva(false);
    }

    /**
     * Reinicia la simulación con la misma configuración
     */
    public void reiniciarSimulacion() {
        ConfiguracionEscenario config = ecosistema.getConfiguracion();
        GestorArchivos.limpiarArchivoEstados();
        this.ecosistema = crearEcosistema(config);
    }

    // Getters y Setters
    public Ecosistema getEcosistema() {
        return ecosistema;
    }

    public void setEcosistema(Ecosistema ecosistema) {
        this.ecosistema = ecosistema;
    }
}
