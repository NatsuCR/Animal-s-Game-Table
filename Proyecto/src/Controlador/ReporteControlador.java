package Controlador;

import Modelo.*;
import Datos.GestorArchivos;
import java.util.*;

public class ReporteControlador {
    
    /**
     * Genera un reporte completo analizando el archivo estado_turnos.txt
     */
    
    public static Reporte generarReporte(String nombreEscenario, String extensionActiva) {
        List<EstadoTurno> estados = GestorArchivos.leerUltimaEjecucionDeEscenario(nombreEscenario);
        
        if (estados.isEmpty()) {
            System.err.println("No hay estados de turnos para generar reporte de " + nombreEscenario);
            return null;
        }
        
        System.out.println("Generando reporte de última ejecución: " + estados.size() + " turnos");
        
        Reporte reporte = new Reporte();
    
        // 1. Configurar información básica
        reporte.setNombreEscenario(nombreEscenario);
        reporte.setExtensionActiva(extensionActiva);
    
        // 2. Total de turnos (del último estado)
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
        double porcentaje = (celdasOcupadasFinal * 100.0) / 100.0;
        reporte.setPorcentajeOcupacionFinal(porcentaje);
    
        // 5. Detectar turnos de extinción
        reporte.setTurnoExtincionPresas(detectarTurnoExtincion(estados, "Presas"));
        reporte.setTurnoExtincionDepredadores(detectarTurnoExtincion(estados, "Depredadores"));
        reporte.setTurnoExtincionTerceraEspecie(detectarTurnoExtincion(estados, "Carroñeros"));
    
        // 6. Preparar datos para gráficos
        Map<String, Integer> datosPoblacion = new HashMap<>();
        datosPoblacion.put("Presas", ultimoEstado.getCantidadPresas());
        datosPoblacion.put("Depredadores", ultimoEstado.getCantidadDepredadores());
        datosPoblacion.put("Carroñeros", ultimoEstado.getCantidadTerceraEspecie());
        reporte.setDatosGraficoPoblacion(datosPoblacion);
    
        Map<String, Integer> datosOcupacion = new HashMap<>();
        datosOcupacion.put("Ocupadas", celdasOcupadasFinal);
        datosOcupacion.put("Vacías", 100 - celdasOcupadasFinal);
        reporte.setDatosGraficoOcupacion(datosOcupacion);
        
        return reporte;
    }
   
    private static int detectarTurnoExtincion(List<EstadoTurno> estados, String nombreEspecie) {
        if (estados.isEmpty()) {
            return -1;
        }
        
        // PASO 1: Verificar si la especie está extinta al FINAL
        EstadoTurno estadoFinal = estados.get(estados.size() - 1);
        int cantidadFinal = obtenerCantidad(estadoFinal, nombreEspecie);
        
        // Si NO está extinta al final, retornar -1 (no hay extinción permanente)
        if (cantidadFinal > 0) {
            return -1;
        }
        
        // PASO 2: Si está extinta al final, buscar el ÚLTIMO turno donde llegó a 0
        for (int i = estados.size() - 1; i > 0; i--) {
            EstadoTurno estado = estados.get(i);
            EstadoTurno estadoAnterior = estados.get(i - 1);
            
            int cantidad = obtenerCantidad(estado, nombreEspecie);
            int cantidadAnterior = obtenerCantidad(estadoAnterior, nombreEspecie);
            
            // Encontrar el turno donde pasó de >0 a 0 permanentemente
            if (cantidad == 0 && cantidadAnterior > 0) {
                return estado.getNumeroTurno();
            }
        }
        
        // Si llegó a 0 desde el inicio
        if (obtenerCantidad(estados.get(0), nombreEspecie) == 0) {
            return 0;
        }
        
        return -1;
    }
    
    /**
     * Método auxiliar para obtener la cantidad según el tipo de especie
     */
    private static int obtenerCantidad(EstadoTurno estado, String nombreEspecie) {
        switch (nombreEspecie) {
            case "Presas":
                return estado.getCantidadPresas();
            case "Depredadores":
                return estado.getCantidadDepredadores();
            case "Carroñeros":
                return estado.getCantidadTerceraEspecie();
            default:
                return 0;
        }
    }
    
    /**
     * Obtiene estadísticas generales de la simulación
     */
    public static Map<String, Object> obtenerEstadisticas(List<EstadoTurno> estados) {
        Map<String, Object> stats = new HashMap<>();
        
        if (estados.isEmpty()) {
            return stats;
        }
        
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
     * CORREGIDO: Ahora funciona correctamente con el método corregido
     */
    public static String obtenerTextoExtincion(Reporte reporte) {
        List<String> extinciones = new ArrayList<>();
        
        if (reporte.getTurnoExtincionPresas() != -1) {
            extinciones.add("Presas: T" + reporte.getTurnoExtincionPresas());
        }
        
        if (reporte.getTurnoExtincionDepredadores() != -1) {
            extinciones.add("Depredadores: T" + reporte.getTurnoExtincionDepredadores());
        }
        
        if (reporte.getTurnoExtincionTerceraEspecie() != -1) {
            extinciones.add("Carroñeros: T" + reporte.getTurnoExtincionTerceraEspecie());
        }
        
        if (extinciones.isEmpty()) {
            return "Ninguna especie se extinguió";
        }
        
        return String.join(" | ", extinciones);
    }
}

