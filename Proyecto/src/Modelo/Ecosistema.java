/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 *
 * @author aleja
 */
public class Ecosistema {
    
    // Constantes
    public static final int TAMANO_MATRIZ = 10;
    
    // Atributos
    private Celda[][] matriz;
    private List<Presa> presas;
    private List<Depredador> depredadores;
    private List<TerceraEspecie> tercerasEspecies;
    private int turnoActual;
    private int maxTurnos;
    private String tipoEscenario;
    private List<EstadoTurno> historialTurnos;
    private List<String> eventosActuales; // Eventos del turno actual
    private ConfiguracionEscenario configuracion;
    private boolean simulacionActiva;
    private boolean hayExtincion;
    
    // Constructor
    public Ecosistema(ConfiguracionEscenario configuracion) {
        this.configuracion = configuracion;
        this.maxTurnos = configuracion.getMaxTurnos();
        this.tipoEscenario = configuracion.getNombreEscenario();
        this.turnoActual = 0;
        this.simulacionActiva = false;
        this.hayExtincion = false;
        
        this.presas = new ArrayList<>();
        this.depredadores = new ArrayList<>();
        this.tercerasEspecies = new ArrayList<>();
        this.historialTurnos = new ArrayList<>();
        this.eventosActuales = new ArrayList<>();
        
        inicializarMatriz();
        generarPosicionesAleatorias();
        guardarEstadoActual(); // Guardar estado inicial (turno 0)
    }
    
    /**
     * Inicializa la matriz 10x10 con celdas vacías
     */
    private void inicializarMatriz() {
        matriz = new Celda[TAMANO_MATRIZ][TAMANO_MATRIZ];
        
        for (int i = 0; i < TAMANO_MATRIZ; i++) {
            for (int j = 0; j < TAMANO_MATRIZ; j++) {
                matriz[i][j] = new Celda(i, j);
            }
        }
    }
    
    /**
     * Genera las posiciones aleatorias iniciales de todos los animales
     */
    private void generarPosicionesAleatorias() {
        Random rand = new Random();
        
        // Crear presas
        for (int i = 0; i < configuracion.getCantidadPresasIniciales(); i++) {
            Celda celdaVacia = obtenerCeldaVaciaAleatoria();
            if (celdaVacia != null) {
                Presa presa = new Presa(celdaVacia.getX(), celdaVacia.getY());
                presas.add(presa);
                celdaVacia.colocarAnimal(presa);
                
                // Aplicar mutación si está activa (10% probabilidad inicial)
                if (configuracion.getExtensionActiva().contains("mutacion") && 
                    rand.nextInt(100) < 10) {
                    presa.mutar();
                }
            }
        }
        
        // Crear depredadores
        for (int i = 0; i < configuracion.getCantidadDepredadoresIniciales(); i++) {
            Celda celdaVacia = obtenerCeldaVaciaAleatoria();
            if (celdaVacia != null) {
                Depredador depredador = new Depredador(celdaVacia.getX(), celdaVacia.getY());
                depredadores.add(depredador);
                celdaVacia.colocarAnimal(depredador);
                
                // Aplicar mutación si está activa (10% probabilidad inicial)
                if (configuracion.getExtensionActiva().contains("mutacion") && 
                    rand.nextInt(100) < 10) {
                    depredador.mutar();
                }
            }
        }
        
        // Crear tercera especie si está activa
        if (configuracion.getExtensionActiva().contains("tercera")) {
            for (int i = 0; i < configuracion.getCantidadTerceraEspecieIniciales(); i++) {
                Celda celdaVacia = obtenerCeldaVaciaAleatoria();
                if (celdaVacia != null) {
                    TerceraEspecie carronero = new TerceraEspecie(celdaVacia.getX(), 
                                                                   celdaVacia.getY());
                    tercerasEspecies.add(carronero);
                    celdaVacia.colocarAnimal(carronero);
                    
                    // Aplicar mutación si está activa (10% probabilidad inicial)
                    if (configuracion.getExtensionActiva().contains("mutacion") && 
                        rand.nextInt(100) < 10) {
                        carronero.mutar();
                    }
                }
            }
        }
    }
    
    /**
     * Ejecuta un turno completo de la simulación
     * Coordina: movimiento, alimentación, reproducción, muerte
     */
    public void ejecutarTurno() {
        if (turnoActual >= maxTurnos || hayExtincion) {
            simulacionActiva = false;
            return;
        }
        
        turnoActual++;
        eventosActuales.clear();
        
        agregarEvento("=== INICIO TURNO " + turnoActual + " ===");
        
        // 1. Movimiento de todos los animales
        moverTodosLosAnimales();
        
        // 2. Procesar alimentación (ya se hace en el movimiento de depredadores)
        // Los depredadores comen cuando se mueven a una celda con presa
        
        // 3. Procesar reproducciones
        procesarReproducciones();
        
        // 4. Procesar muertes (hambre)
        procesarMuertes();
        
        // 5. Actualizar contadores de todos los animales
        actualizarContadores();
        
        // 6. Verificar extinciones
        verificarExtincion();
        
        // 7. Guardar estado del turno
        guardarEstadoActual();
        
        agregarEvento("=== FIN TURNO " + turnoActual + " ===");
    }
    
    /**
     * Mueve todos los animales del ecosistema
     */
    private void moverTodosLosAnimales() {
        agregarEvento("--- Fase de Movimiento ---");
        
        // Mover presas primero
        List<Presa> presasTemp = new ArrayList<>(presas);
        for (Presa presa : presasTemp) {
            presa.mover(this);
        }
        
        // Luego mover depredadores (pueden cazar en este momento)
        List<Depredador> depredadoresTemp = new ArrayList<>(depredadores);
        for (Depredador depredador : depredadoresTemp) {
            depredador.mover(this);
        }
        
        // Finalmente mover tercera especie
        List<TerceraEspecie> tercerasTemp = new ArrayList<>(tercerasEspecies);
        for (TerceraEspecie tercera : tercerasTemp) {
            tercera.mover(this);
        }
    }
    
    /**
     * Procesa las reproducciones de todos los animales
     */
    private void procesarReproducciones() {
        agregarEvento("--- Fase de Reproducción ---");
        
        // Reproducción de presas
        List<Presa> presasTemp = new ArrayList<>(presas);
        for (Presa presa : presasTemp) {
            if (presa.puedeReproducirse()) {
                Animal cria = presa.reproducir(this);
                if (cria != null) {
                    presas.add((Presa) cria);
                    matriz[cria.getPosicionX()][cria.getPosicionY()].colocarAnimal(cria);
                }
            }
        }
        
        // Reproducción de depredadores
        List<Depredador> depredadoresTemp = new ArrayList<>(depredadores);
        for (Depredador depredador : depredadoresTemp) {
            if (depredador.puedeReproducirse()) {
                Animal cria = depredador.reproducir(this);
                if (cria != null) {
                    depredadores.add((Depredador) cria);
                    matriz[cria.getPosicionX()][cria.getPosicionY()].colocarAnimal(cria);
                }
            }
        }
        
        // Reproducción de tercera especie
        List<TerceraEspecie> tercerasTemp = new ArrayList<>(tercerasEspecies);
        for (TerceraEspecie tercera : tercerasTemp) {
            if (tercera.puedeReproducirse()) {
                Animal cria = tercera.reproducir(this);
                if (cria != null) {
                    tercerasEspecies.add((TerceraEspecie) cria);
                    matriz[cria.getPosicionX()][cria.getPosicionY()].colocarAnimal(cria);
                }
            }
        }
    }
    
    /**
     * Procesa las muertes por hambre
     */
    private void procesarMuertes() {
        agregarEvento("--- Fase de Muerte ---");
        
        // Verificar depredadores que mueren de hambre
        List<Depredador> depredadoresAEliminar = new ArrayList<>();
        for (Depredador depredador : depredadores) {
            if (depredador.debeMorirDeHambre()) {
                depredadoresAEliminar.add(depredador);
                matriz[depredador.getPosicionX()][depredador.getPosicionY()].removerAnimal();
                agregarEvento("Depredador " + depredador.getId() + " murió de hambre en (" +
                            depredador.getPosicionX() + "," + depredador.getPosicionY() + ")");
                
                // Los carroñeros pueden alimentarse del cadáver
                alimentarCarronerosDelCadaver(depredador);
            }
        }
        depredadores.removeAll(depredadoresAEliminar);
    }
    
    /**
     * Los carroñeros cercanos se alimentan de un cadáver
     */
    private void alimentarCarronerosDelCadaver(Animal cadaver) {
        if (tercerasEspecies.isEmpty()) {
            return;
        }
        
        int x = cadaver.getPosicionX();
        int y = cadaver.getPosicionY();
        
        // Buscar carroñeros adyacentes
        for (TerceraEspecie carronero : tercerasEspecies) {
            int distX = Math.abs(carronero.getPosicionX() - x);
            int distY = Math.abs(carronero.getPosicionY() - y);
            
            // Si está adyacente (distancia 1 en cualquier dirección)
            if (distX <= 1 && distY <= 1 && !(distX == 0 && distY == 0)) {
                carronero.alimentarse(cadaver, this);
            }
        }
    }
    
    /**
     * Actualiza los contadores de todos los animales al final del turno
     */
    private void actualizarContadores() {
        for (Presa presa : presas) {
            presa.procesarTurno();
        }
        
        for (Depredador depredador : depredadores) {
            depredador.procesarTurno();
        }
        
        for (TerceraEspecie tercera : tercerasEspecies) {
            tercera.procesarTurno();
        }
    }
    
    /**
     * Verifica si alguna especie se extinguió
     */
    private void verificarExtincion() {
        if (presas.isEmpty() || depredadores.isEmpty()) {
            hayExtincion = true;
            
            if (presas.isEmpty()) {
                agregarEvento("¡EXTINCIÓN! Las presas se han extinguido en el turno " + turnoActual);
            }
            if (depredadores.isEmpty()) {
                agregarEvento("¡EXTINCIÓN! Los depredadores se han extinguido en el turno " + turnoActual);
            }
        }
    }
    
    /**
     * Mueve un animal a una nueva posición
     */
    public void moverAnimal(Animal animal, int nuevoX, int nuevoY) {
        // Remover de posición actual
        matriz[animal.getPosicionX()][animal.getPosicionY()].removerAnimal();
        
        // Colocar en nueva posición
        animal.setPosicion(nuevoX, nuevoY);
        matriz[nuevoX][nuevoY].colocarAnimal(animal);
    }
    
    /**
     * Elimina un animal del ecosistema (cuando es comido)
     */
    public void eliminarAnimal(Animal animal) {
        matriz[animal.getPosicionX()][animal.getPosicionY()].removerAnimal();
        
        if (animal instanceof Presa) {
            presas.remove(animal);
        } else if (animal instanceof Depredador) {
            depredadores.remove(animal);
        } else if (animal instanceof TerceraEspecie) {
            tercerasEspecies.remove(animal);
        }
    }
    
    /**
     * Obtiene las celdas vacías adyacentes a una posición
     */
    public List<Celda> obtenerCeldasVaciasAdyacentes(int x, int y) {
        List<Celda> celdasVacias = new ArrayList<>();
        
        // Arriba
        if (x > 0 && matriz[x-1][y].estaVacia()) {
            celdasVacias.add(matriz[x-1][y]);
        }
        
        // Abajo
        if (x < TAMANO_MATRIZ - 1 && matriz[x+1][y].estaVacia()) {
            celdasVacias.add(matriz[x+1][y]);
        }
        
        // Izquierda
        if (y > 0 && matriz[x][y-1].estaVacia()) {
            celdasVacias.add(matriz[x][y-1]);
        }
        
        // Derecha
        if (y < TAMANO_MATRIZ - 1 && matriz[x][y+1].estaVacia()) {
            celdasVacias.add(matriz[x][y+1]);
        }
        
        return celdasVacias;
    }
    
    /**
     * Obtiene las celdas con presas adyacentes a una posición
     */
    public List<Celda> obtenerCeldasConPresasAdyacentes(int x, int y) {
        List<Celda> celdasConPresas = new ArrayList<>();
        
        // Arriba
        if (x > 0 && matriz[x-1][y].tienePresa()) {
            celdasConPresas.add(matriz[x-1][y]);
        }
        
        // Abajo
        if (x < TAMANO_MATRIZ - 1 && matriz[x+1][y].tienePresa()) {
            celdasConPresas.add(matriz[x+1][y]);
        }
        
        // Izquierda
        if (y > 0 && matriz[x][y-1].tienePresa()) {
            celdasConPresas.add(matriz[x][y-1]);
        }
        
        // Derecha
        if (y < TAMANO_MATRIZ - 1 && matriz[x][y+1].tienePresa()) {
            celdasConPresas.add(matriz[x][y+1]);
        }
        
        return celdasConPresas;
    }
    
    /**
     * Obtiene una celda vacía aleatoria de toda la matriz
     */
    private Celda obtenerCeldaVaciaAleatoria() {
        List<Celda> celdasVacias = new ArrayList<>();
        
        for (int i = 0; i < TAMANO_MATRIZ; i++) {
            for (int j = 0; j < TAMANO_MATRIZ; j++) {
                if (matriz[i][j].estaVacia()) {
                    celdasVacias.add(matriz[i][j]);
                }
            }
        }
        
        if (celdasVacias.isEmpty()) {
            return null;
        }
        
        Random rand = new Random();
        return celdasVacias.get(rand.nextInt(celdasVacias.size()));
    }
    
    /**
     * Guarda el estado actual del ecosistema en el historial
     */
    public void guardarEstadoActual() {
        int celdasVacias = 0;
        for (int i = 0; i < TAMANO_MATRIZ; i++) {
            for (int j = 0; j < TAMANO_MATRIZ; j++) {
                if (matriz[i][j].estaVacia()) {
                    celdasVacias++;
                }
            }
        }
        
        EstadoTurno estado = new EstadoTurno(turnoActual, presas.size(), 
                                            depredadores.size(), 
                                            tercerasEspecies.size(), 
                                            celdasVacias);
        
        // Agregar eventos del turno
        for (String evento : eventosActuales) {
            estado.agregarEvento(evento);
        }
        
        historialTurnos.add(estado);
    }
    
    /**
     * Agrega un evento al registro del turno actual
     */
    public void agregarEvento(String evento) {
        eventosActuales.add(evento);
    }
    
    /**
     * Obtiene el estado actual del ecosistema
     */
    public EstadoTurno obtenerEstadoActual() {
        if (historialTurnos.isEmpty()) {
            return null;
        }
        return historialTurnos.get(historialTurnos.size() - 1);
    }
    
    /**
     * Verifica si la simulación ha terminado
     */
    public boolean haTerminado() {
        return turnoActual >= maxTurnos || hayExtincion;
    }
    
    /**
     * Obtiene una representación visual de la matriz
     */
    public String getMatrizTexto() {
        StringBuilder sb = new StringBuilder();
        
        for (int i = 0; i < TAMANO_MATRIZ; i++) {
            for (int j = 0; j < TAMANO_MATRIZ; j++) {
                if (matriz[i][j].estaVacia()) {
                    sb.append("[ ]");
                } else {
                    Animal animal = matriz[i][j].getContenido();
                    if (animal instanceof Presa) {
                        sb.append("[P]");
                    } else if (animal instanceof Depredador) {
                        sb.append("[D]");
                    } else if (animal instanceof TerceraEspecie) {
                        sb.append("[C]");
                    }
                }
                sb.append(" ");
            }
            sb.append("\n");
        }
        
        return sb.toString();
    }
    
    // Getters y Setters
    
    public Celda[][] getMatriz() {
        return matriz;
    }
    
    public List<Presa> getPresas() {
        return presas;
    }
    
    public List<Depredador> getDepredadores() {
        return depredadores;
    }
    
    public List<TerceraEspecie> getTercerasEspecies() {
        return tercerasEspecies;
    }
    
    public int getTurnoActual() {
        return turnoActual;
    }
    
    public int getMaxTurnos() {
        return maxTurnos;
    }
    
    public String getTipoEscenario() {
        return tipoEscenario;
    }
    
    public List<EstadoTurno> getHistorialTurnos() {
        return historialTurnos;
    }
    
    public ConfiguracionEscenario getConfiguracion() {
        return configuracion;
    }
    
    public boolean isSimulacionActiva() {
        return simulacionActiva;
    }
    
    public void setSimulacionActiva(boolean simulacionActiva) {
        this.simulacionActiva = simulacionActiva;
    }
    
    public boolean isHayExtincion() {
        return hayExtincion;
    }
    
    public List<String> getEventosActuales() {
        return eventosActuales;
    }
}