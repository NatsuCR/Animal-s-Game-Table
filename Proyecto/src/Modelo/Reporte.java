/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author aleja
 */
public class Reporte {
    
    // Atributos
    private int totalTurnos;
    private int cantidadFinalPresas;
    private int cantidadFinalDepredadores;
    private int cantidadFinalTerceraEspecie;
    private int turnoExtincionPresas;
    private int turnoExtincionDepredadores;
    private int turnoExtincionTerceraEspecie;
    private double porcentajeOcupacionFinal;
    private Map<String, Integer> datosGraficoPoblacion; // Para gráfico de pastel
    private Map<String, Integer> datosGraficoOcupacion; // Para gráfico de ocupación
    private String nombreEscenario;
    private String extensionActiva;
    
    // Constructor
    public Reporte() {
        this.turnoExtincionPresas = -1; // -1 significa que no se extinguieron
        this.turnoExtincionDepredadores = -1;
        this.turnoExtincionTerceraEspecie = -1;
        this.datosGraficoPoblacion = new HashMap<>();
        this.datosGraficoOcupacion = new HashMap<>();
    }
    
    /**
     * Inicializa los datos para los gráficos de pastel
     */
    public void inicializarDatosGraficos() {
        // Gráfico de población final
        datosGraficoPoblacion.put("Presas", cantidadFinalPresas);
        datosGraficoPoblacion.put("Depredadores", cantidadFinalDepredadores);
        datosGraficoPoblacion.put("Carroñeros", cantidadFinalTerceraEspecie);
        
        // Gráfico de ocupación
        int totalCeldas = 100; // Matriz 10x10
        int celdasOcupadas = cantidadFinalPresas + cantidadFinalDepredadores + 
                            cantidadFinalTerceraEspecie;
        int celdasVacias = totalCeldas - celdasOcupadas;
        
        datosGraficoOcupacion.put("Ocupadas", celdasOcupadas);
        datosGraficoOcupacion.put("Vacías", celdasVacias);
    }
    
    /**
     * Genera un resumen textual del reporte
     * @return String con resumen completo
     */
    public String getResumenCompleto() {
        StringBuilder sb = new StringBuilder();
        
        sb.append("==========================================\n");
        sb.append("      REPORTE FINAL DE SIMULACIÓN\n");
        sb.append("==========================================\n\n");
        
        sb.append("Escenario: ").append(nombreEscenario).append("\n");
        sb.append("Extensión: ").append(extensionActiva).append("\n\n");
        
        sb.append("--- RESULTADOS GENERALES ---\n");
        sb.append("Total de turnos ejecutados: ").append(totalTurnos).append("\n\n");
        
        sb.append("--- POBLACIÓN FINAL ---\n");
        sb.append("Presas: ").append(cantidadFinalPresas).append("\n");
        sb.append("Depredadores: ").append(cantidadFinalDepredadores).append("\n");
        sb.append("Carroñeros: ").append(cantidadFinalTerceraEspecie).append("\n\n");
        
        sb.append("--- EXTINCIONES ---\n");
        if (turnoExtincionPresas > 0) {
            sb.append("Presas se extinguieron en el turno: ").append(turnoExtincionPresas).append("\n");
        } else {
            sb.append("Presas: No se extinguieron\n");
        }
        
        if (turnoExtincionDepredadores > 0) {
            sb.append("Depredadores se extinguieron en el turno: ").append(turnoExtincionDepredadores).append("\n");
        } else {
            sb.append("Depredadores: No se extinguieron\n");
        }
        
        if (cantidadFinalTerceraEspecie > 0 || turnoExtincionTerceraEspecie > 0) {
            if (turnoExtincionTerceraEspecie > 0) {
                sb.append("Carroñeros se extinguieron en el turno: ").append(turnoExtincionTerceraEspecie).append("\n");
            } else {
                sb.append("Carroñeros: No se extinguieron\n");
            }
        }
        
        sb.append("\n--- OCUPACIÓN DEL ECOSISTEMA ---\n");
        sb.append("Porcentaje de ocupación final: ").append(String.format("%.2f", porcentajeOcupacionFinal)).append("%\n");
        
        sb.append("\n==========================================\n");
        
        return sb.toString();
    }
    
    /**
     * Genera análisis específico según el escenario
     * @return String con análisis del escenario
     */
    public String getAnalisisEscenario() {
        StringBuilder sb = new StringBuilder();
        
        sb.append("--- ANÁLISIS DEL ESCENARIO ---\n\n");
        
        switch (nombreEscenario.toLowerCase()) {
            case "equilibrado":
                sb.append("ESCENARIO EQUILIBRADO:\n");
                if (cantidadFinalPresas > 0 && cantidadFinalDepredadores > 0) {
                    sb.append("✓ Se mantuvo el equilibrio. Ambas especies sobrevivieron.\n");
                } else if (cantidadFinalPresas > 0) {
                    sb.append("✗ Las presas dominaron. Los depredadores se extinguieron.\n");
                } else if (cantidadFinalDepredadores > 0) {
                    sb.append("✗ Los depredadores dominaron. Las presas se extinguieron.\n");
                } else {
                    sb.append("✗ Colapso total. Ambas especies se extinguieron.\n");
                }
                break;
                
            case "depredadores dominantes":
            case "depredadoresdominantes":
                sb.append("ESCENARIO DEPREDADORES DOMINANTES:\n");
                if (turnoExtincionPresas > 0) {
                    sb.append("✓ Como esperado, las presas se extinguieron rápidamente (turno ")
                      .append(turnoExtincionPresas).append(").\n");
                    
                    if (turnoExtincionDepredadores > 0) {
                        sb.append("✓ Los depredadores también se extinguieron por falta de alimento (turno ")
                          .append(turnoExtincionDepredadores).append(").\n");
                    }
                }
                break;
                
            case "presas dominantes":
            case "presasdominantes":
                sb.append("ESCENARIO PRESAS DOMINANTES:\n");
                int ocupacionFinal = cantidadFinalPresas + cantidadFinalDepredadores + cantidadFinalTerceraEspecie;
                
                if (porcentajeOcupacionFinal > 80) {
                    sb.append("✓ Alta ocupación de la matriz (").append(String.format("%.1f", porcentajeOcupacionFinal))
                      .append("%). Las presas se reprodujeron masivamente.\n");
                } else {
                    sb.append("✓ Ocupación moderada (").append(String.format("%.1f", porcentajeOcupacionFinal))
                      .append("%). Se alcanzó cierto equilibrio.\n");
                }
                break;
        }
        
        return sb.toString();
    }
    
    /**
     * Verifica si hubo alguna extinción
     * @return true si al menos una especie se extinguió
     */
    public boolean huboExtincion() {
        return turnoExtincionPresas > 0 || turnoExtincionDepredadores > 0 || 
               turnoExtincionTerceraEspecie > 0;
    }
    
    /**
     * Obtiene el total de animales finales
     * @return Total de animales
     */
    public int getTotalAnimalesFinal() {
        return cantidadFinalPresas + cantidadFinalDepredadores + cantidadFinalTerceraEspecie;
    }
    
    // Getters y Setters
    
    public int getTotalTurnos() {
        return totalTurnos;
    }
    
    public void setTotalTurnos(int totalTurnos) {
        this.totalTurnos = totalTurnos;
    }
    
    public int getCantidadFinalPresas() {
        return cantidadFinalPresas;
    }
    
    public void setCantidadFinalPresas(int cantidadFinalPresas) {
        this.cantidadFinalPresas = cantidadFinalPresas;
    }
    
    public int getCantidadFinalDepredadores() {
        return cantidadFinalDepredadores;
    }
    
    public void setCantidadFinalDepredadores(int cantidadFinalDepredadores) {
        this.cantidadFinalDepredadores = cantidadFinalDepredadores;
    }
    
    public int getCantidadFinalTerceraEspecie() {
        return cantidadFinalTerceraEspecie;
    }
    
    public void setCantidadFinalTerceraEspecie(int cantidadFinalTerceraEspecie) {
        this.cantidadFinalTerceraEspecie = cantidadFinalTerceraEspecie;
    }
    
    public int getTurnoExtincionPresas() {
        return turnoExtincionPresas;
    }
    
    public void setTurnoExtincionPresas(int turnoExtincionPresas) {
        this.turnoExtincionPresas = turnoExtincionPresas;
    }
    
    public int getTurnoExtincionDepredadores() {
        return turnoExtincionDepredadores;
    }
    
    public void setTurnoExtincionDepredadores(int turnoExtincionDepredadores) {
        this.turnoExtincionDepredadores = turnoExtincionDepredadores;
    }
    
    public int getTurnoExtincionTerceraEspecie() {
        return turnoExtincionTerceraEspecie;
    }
    
    public void setTurnoExtincionTerceraEspecie(int turnoExtincionTerceraEspecie) {
        this.turnoExtincionTerceraEspecie = turnoExtincionTerceraEspecie;
    }
    
    public double getPorcentajeOcupacionFinal() {
        return porcentajeOcupacionFinal;
    }
    
    public void setPorcentajeOcupacionFinal(double porcentajeOcupacionFinal) {
        this.porcentajeOcupacionFinal = porcentajeOcupacionFinal;
    }
    
    public Map<String, Integer> getDatosGraficoPoblacion() {
        return datosGraficoPoblacion;
    }
    
    public void setDatosGraficoPoblacion(Map<String, Integer> datosGraficoPoblacion) {
        this.datosGraficoPoblacion = datosGraficoPoblacion;
    }
    
    public Map<String, Integer> getDatosGraficoOcupacion() {
        return datosGraficoOcupacion;
    }
    
    public void setDatosGraficoOcupacion(Map<String, Integer> datosGraficoOcupacion) {
        this.datosGraficoOcupacion = datosGraficoOcupacion;
    }
    
    public String getNombreEscenario() {
        return nombreEscenario;
    }
    
    public void setNombreEscenario(String nombreEscenario) {
        this.nombreEscenario = nombreEscenario;
    }
    
    public String getExtensionActiva() {
        return extensionActiva;
    }
    
    public void setExtensionActiva(String extensionActiva) {
        this.extensionActiva = extensionActiva;
    }
}