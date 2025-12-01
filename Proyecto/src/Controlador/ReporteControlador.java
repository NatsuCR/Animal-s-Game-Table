/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.*;
import Datos.GestorArchivos;
import java.util.*;

/**
 *
 * @author aleja
 */

public class ReporteControlador {
    
    /**
     * Genera un reporte completo analizando el archivo estado_turnos.txt
     * @param nombreEscenario Nombre del escenario ejecutado
     * @param extensionActiva Extensiones activas
     * @return Objeto Reporte con todos los datos procesados
     */
    public static Reporte generarReporte(String nombreEscenario, String extensionActiva) {
        List<EstadoTurno> estados = GestorArchivos.leerEstadosTurnos();
        
        if (estados.isEmpty()) {
            System.err.println("No hay estados de turnos para generar reporte");
            return null;
        }
        
        Reporte reporte = new Reporte();
        
        // 1. Configurar información básica
        reporte.setNombreEscenario(nombreEscenario);
        reporte.setExtensionActiva(extensionActiva);
        
        // 2. Total de turnos (el último turno registrado)
        EstadoTurno ultimoEstado = estados.get(estados.size() - 1);
        reporte.setTotalTurnos(ultimoEstado.getNumeroTurno());
        
        // 3. Cantidades finales (del último estado)
        reporte.setCantidadFinalPresas(ultimoEstado.getCantidadPresas());
        reporte.setCantidadFinalDepredadores(ultimoEstado.getCantidadDepredadores());
        reporte.setCantidadFinalTerceraEspecie(ultimoEstado.getCantidadTerceraEspecie());
        
        // 4. Porcentaje de ocupación final
        int celdasOcupadasFinal = ultimoEstado.getCantidadPresas() + 
                                  ultimoEstado.getCantidadDepredadores() + 
                                  ultimoEstado.getCantidadTerceraEspecie();
        double porcentaje = (celdasOcupadasFinal * 100.0) / 100.0; // 100 celdas totales (10x10)
        reporte.setPorcentajeOcupacionFinal(porcentaje);
        
        // 5. Detectar turnos de extinción
        reporte.setTurnoExtincionPresas(detectarTurnoExtincion(estados, "Presas"));
        reporte.setTurnoExtincionDepredadores(detectarTurnoExtincion(estados, "Depredadores"));
        reporte.setTurnoExtincionTerceraEspecie(detectarTurnoExtincion(estados, "Carroñeros"));
        
        // 6. Preparar datos para gráfico de población
        Map<String, Integer> datosPoblacion = new HashMap<>();
        datosPoblacion.put("Presas", ultimoEstado.getCantidadPresas());
        datosPoblacion.put("Depredadores", ultimoEstado.getCantidadDepredadores());
        datosPoblacion.put("Carroñeros", ultimoEstado.getCantidadTerceraEspecie());
        reporte.setDatosGraficoPoblacion(datosPoblacion);
        
        // 7. Preparar datos para gráfico de ocupación
        Map<String, Integer> datosOcupacion = new HashMap<>();
        datosOcupacion.put("Ocupadas", celdasOcupadasFinal);
        datosOcupacion.put("Vacías", 100 - celdasOcupadasFinal);
        reporte.setDatosGraficoOcupacion(datosOcupacion);
        
        return reporte;
    }
    
    /**
     * Detecta el turno en que se extinguió una especie
     * @param estados Lista de estados de turnos
     * @param nombreEspecie "Presas", "Depredadores" o "Carroñeros"
     * @return Número de turno de extinción, o -1 si no se extinguió
     */
    private static int detectarTurnoExtincion(List<EstadoTurno> estados, String nombreEspecie) {
        for (int i = 0; i < estados.size(); i++) {
            EstadoTurno estado = estados.get(i);
            int cantidad = 0;
            
            switch (nombreEspecie) {
                case "Presas":
                    cantidad = estado.getCantidadPresas();
                    break;
                case "Depredadores":
                    cantidad = estado.getCantidadDepredadores();
                    break;
                case "Carroñeros":
                    cantidad = estado.getCantidadTerceraEspecie();
                    break;
            }
            
            // Si llegó a 0, se extinguió en este turno
            if (cantidad == 0 && i > 0) {
                // Verificar que en el turno anterior había población
                EstadoTurno estadoAnterior = estados.get(i - 1);
                int cantidadAnterior = 0;
                
                switch (nombreEspecie) {
                    case "Presas":
                        cantidadAnterior = estadoAnterior.getCantidadPresas();
                        break;
                    case "Depredadores":
                        cantidadAnterior = estadoAnterior.getCantidadDepredadores();
                        break;
                    case "Carroñeros":
                        cantidadAnterior = estadoAnterior.getCantidadTerceraEspecie();
                        break;
                }
                
                if (cantidadAnterior > 0) {
                    return estado.getNumeroTurno();
                }
            }
        }
        
        return -1; // No se extinguió
    }
    
    /**
     * Obtiene estadísticas generales de la simulación
     * @param estados Lista de estados
     * @return Map con estadísticas
     */
    public static Map<String, Object> obtenerEstadisticas(List<EstadoTurno> estados) {
        Map<String, Object> stats = new HashMap<>();
        
        if (estados.isEmpty()) {
            return stats;
        }
        
        // Población máxima alcanzada por cada especie
        int maxPresas = 0;
        int maxDepredadores = 0;
        int maxCarroneros = 0;
        
        for (EstadoTurno estado : estados) {
            maxPresas = Math.max(maxPresas, estado.getCantidadPresas());
            maxDepredadores = Math.max(maxDepredadores, estado.getCantidadDepredadores());
            maxCarroneros = Math.max(maxCarroneros, estado.getCantidadTerceraEspecie());
        }
        
        stats.put("maxPresas", maxPresas);
        stats.put("maxDepredadores", maxDepredadores);
        stats.put("maxCarroneros", maxCarroneros);
        stats.put("totalTurnos", estados.get(estados.size() - 1).getNumeroTurno());
        
        return stats;
    }
    
    /**
     * Formatea el texto de extinción para mostrar en TextField
     * CORRECCIÓN: Solo muestra extinción si cantidadFinal == 0
     * @param reporte Objeto Reporte
     * @return String formateado
     */
    public static String obtenerTextoExtincion(Reporte reporte) {
        List<String> extinciones = new ArrayList<>();
        
        // Solo mostrar extinción si la cantidad FINAL es 0
        // Esto evita mostrar extinciones de especies que se recuperaron
        
        if (reporte.getCantidadFinalPresas() == 0) {
            int turno = reporte.getTurnoExtincionPresas();
            if (turno != -1 && turno <= reporte.getTotalTurnos()) {
                extinciones.add("Presas: T" + turno);
            } else {
                System.err.println("⚠️ BUG: Presas extintas pero turno inválido: " + turno);
            }
        } else if (reporte.getTurnoExtincionPresas() != -1) {
            System.err.println("⚠️ BUG: turnoExtincionPresas = " + reporte.getTurnoExtincionPresas() + 
                               " pero hay " + reporte.getCantidadFinalPresas() + " presas VIVAS");
        }
        
        if (reporte.getCantidadFinalDepredadores() == 0) {
            int turno = reporte.getTurnoExtincionDepredadores();
            if (turno != -1 && turno <= reporte.getTotalTurnos()) {
                extinciones.add("Depredadores: T" + turno);
            } else {
                System.err.println("⚠️ BUG: Depredadores extintos pero turno inválido: " + turno);
            }
        } else if (reporte.getTurnoExtincionDepredadores() != -1) {
            System.err.println("⚠️ BUG: turnoExtincionDepredadores = " + reporte.getTurnoExtincionDepredadores() + 
                               " pero hay " + reporte.getCantidadFinalDepredadores() + " depredadores VIVOS");
        }
        
        if (reporte.getCantidadFinalTerceraEspecie() == 0) {
            int turno = reporte.getTurnoExtincionTerceraEspecie();
            if (turno != -1 && turno <= reporte.getTotalTurnos()) {
                extinciones.add("Carroñeros: T" + turno);
            } else {
                System.err.println("⚠️ BUG: Carroñeros extintos pero turno inválido: " + turno);
            }
        } else if (reporte.getTurnoExtincionTerceraEspecie() != -1) {
            System.err.println("⚠️ BUG: turnoExtincionTerceraEspecie = " + reporte.getTurnoExtincionTerceraEspecie() + 
                               " pero hay " + reporte.getCantidadFinalTerceraEspecie() + " carroñeros VIVOS");
        }
        
        if (extinciones.isEmpty()) {
            return "Ninguna especie se extinguió";
        }
        
        return String.join(" | ", extinciones);
    }
}
