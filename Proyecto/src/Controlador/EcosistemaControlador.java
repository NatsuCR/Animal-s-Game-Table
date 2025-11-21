package Controlador;

import Modelo.*;
import Datos.GestorEcosistema;
import Datos.GestorArchivos;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Controlador que maneja toda la lógica de negocio del Ecosistema
 * Ejecuta turnos, procesa movimientos, reproducciones y muertes
 * Delega la lógica específica de cada animal a sus gestores correspondientes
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
        
        // Generar posiciones aleatorias de animales
        generarPosicionesAleatorias();
        
        // Guardar estado inicial (turno 0)
        GestorEcosistema.guardarEstadoActual(ecosistema);
        
        // Guardar configuración en archivo
        GestorArchivos.guardarEcosistema(configuracion);
        
        return ecosistema;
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
        
        for (Depredador depredador : ecosistema.getDepredadores()) {
            if (GestorDepredador.debeMorirDeHambre(depredador)) {
                depredadoresAEliminar.add(depredador);
                matriz[depredador.getPosicionX()][depredador.getPosicionY()].removerAnimal();
                
                ecosistema.agregarEvento("Depredador " + depredador.getId() + " murió de hambre en (" +
                    depredador.getPosicionX() + "," + depredador.getPosicionY() + ")");
                
                // Los carroñeros pueden alimentarse del cadáver
                alimentarCarronerosDelCadaver(depredador);
            }
        }
        
        ecosistema.getDepredadores().removeAll(depredadoresAEliminar);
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
            
            // Si está adyacente
            if (distX <= 1 && distY <= 1 && !(distX == 0 && distY == 0)) {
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
        if (ecosistema.getPresas().isEmpty() || ecosistema.getDepredadores().isEmpty()) {
            ecosistema.setHayExtincion(true);
            
            if (ecosistema.getPresas().isEmpty()) {
                ecosistema.agregarEvento("¡EXTINCIÓN! Las presas se han extinguido en el turno " + 
                    ecosistema.getTurnoActual());
            }
            if (ecosistema.getDepredadores().isEmpty()) {
                ecosistema.agregarEvento("¡EXTINCIÓN! Los depredadores se han extinguido en el turno " + 
                    ecosistema.getTurnoActual());
            }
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