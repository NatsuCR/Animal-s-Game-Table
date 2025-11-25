package Modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Clase Modelo que representa el Ecosistema
 * SOLO contiene datos, sin lógica de negocio
 */
public class Ecosistema {
    
    // Constantes
    public static final int TAMANO_MATRIZ = 10;
    
    // Atributos
    private Celda[][] matriz;
    private List<Presa> presas;
    private List<Depredador> depredadores;
    private List<TerceraEspecie> tercerasEspecies;
    private List<Cadaver> cadaveres;
    private int turnoActual;
    private int maxTurnos;
    private String tipoEscenario;
    private List<EstadoTurno> historialTurnos;
    private List<String> eventosActuales;
    private ConfiguracionEscenario configuracion;
    private boolean simulacionActiva;
    private boolean hayExtincion;
    
    // Constructor vacío
    public Ecosistema() {
        this.presas = new ArrayList<>();
        this.depredadores = new ArrayList<>();
        this.tercerasEspecies = new ArrayList<>();
        this.cadaveres = new ArrayList<>();
        this.historialTurnos = new ArrayList<>();
        this.eventosActuales = new ArrayList<>();
        this.turnoActual = 0;
        this.simulacionActiva = false;
        this.hayExtincion = false;
    }
    
    // Constructor con configuración
    public Ecosistema(ConfiguracionEscenario configuracion) {
        this();
        this.configuracion = configuracion;
        this.maxTurnos = configuracion.getMaxTurnos();
        this.tipoEscenario = configuracion.getNombreEscenario();
        this.matriz = new Celda[TAMANO_MATRIZ][TAMANO_MATRIZ];
    }
    
    // Getters y Setters
    
    public Celda[][] getMatriz() {
        return matriz;
    }
    
    public void setMatriz(Celda[][] matriz) {
        this.matriz = matriz;
    }
    
    public List<Presa> getPresas() {
        return presas;
    }
    
    public void setPresas(List<Presa> presas) {
        this.presas = presas;
    }
    
    public List<Depredador> getDepredadores() {
        return depredadores;
    }
    
    public void setDepredadores(List<Depredador> depredadores) {
        this.depredadores = depredadores;
    }
    
    public List<TerceraEspecie> getTercerasEspecies() {
        return tercerasEspecies;
    }
    
    public void setTercerasEspecies(List<TerceraEspecie> tercerasEspecies) {
        this.tercerasEspecies = tercerasEspecies;
    }

    public List<Cadaver> getCadaveres() {
        return cadaveres;
    }

    public void setCadaveres(List<Cadaver> cadaveres) {
        this.cadaveres = cadaveres;
    }
    
    public int getTurnoActual() {
        return turnoActual;
    }
    
    public void setTurnoActual(int turnoActual) {
        this.turnoActual = turnoActual;
    }
    
    public int getMaxTurnos() {
        return maxTurnos;
    }
    
    public void setMaxTurnos(int maxTurnos) {
        this.maxTurnos = maxTurnos;
    }
    
    public String getTipoEscenario() {
        return tipoEscenario;
    }
    
    public void setTipoEscenario(String tipoEscenario) {
        this.tipoEscenario = tipoEscenario;
    }
    
    public List<EstadoTurno> getHistorialTurnos() {
        return historialTurnos;
    }
    
    public void setHistorialTurnos(List<EstadoTurno> historialTurnos) {
        this.historialTurnos = historialTurnos;
    }
    
    public List<String> getEventosActuales() {
        return eventosActuales;
    }
    
    public void setEventosActuales(List<String> eventosActuales) {
        this.eventosActuales = eventosActuales;
    }
    
    public ConfiguracionEscenario getConfiguracion() {
        return configuracion;
    }
    
    public void setConfiguracion(ConfiguracionEscenario configuracion) {
        this.configuracion = configuracion;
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
    
    public void setHayExtincion(boolean hayExtincion) {
        this.hayExtincion = hayExtincion;
    }
    
    /**
     * Agrega un evento al registro del turno actual
     */
    public void agregarEvento(String evento) {
        this.eventosActuales.add(evento);
    }
    
    /**
     * Incrementa el turno actual
     */
    public void incrementarTurno() {
        this.turnoActual++;
    }
    
    /**
     * Limpia los eventos actuales
     */
    public void limpiarEventos() {
        this.eventosActuales.clear();
    }
    
    /**
     * Verifica si la simulación ha terminado
     */
    public boolean haTerminado() {
        return turnoActual >= maxTurnos || hayExtincion;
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
}