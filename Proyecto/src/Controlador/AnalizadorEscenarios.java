/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.*;
import Datos.GestorArchivos;
import java.util.*;

/**
 * @author aleja
 */
public class AnalizadorEscenarios {
    
    /**
     * Analiza un escenario completo y calcula todas sus métricas
     * MODIFICADO: Ahora usa leerEstadosTurnosPorEscenario para filtrar
     */
    public static MetricasEscenario analizarEscenario(String nombreEscenario) {
        // CAMBIO CLAVE: Ahora filtra por nombre de escenario
        List<EstadoTurno> estados = GestorArchivos.leerEstadosTurnosPorEscenario(nombreEscenario);
        
        if (estados.isEmpty()) {
            System.out.println("⚠ No se encontraron estados para el escenario: " + nombreEscenario);
            return null;
        }
        
        System.out.println("✓ Analizando escenario '" + nombreEscenario + "' con " + estados.size() + " turnos");
        
        MetricasEscenario metricas = new MetricasEscenario(nombreEscenario);
        
        // Datos iniciales y finales
        EstadoTurno estadoInicial = estados.get(0);
        EstadoTurno estadoFinal = estados.get(estados.size() - 1);
        
        metricas.setTurnosTotales(estadoFinal.getNumeroTurno());
        metricas.setPoblacionInicialPresas(estadoInicial.getCantidadPresas());
        metricas.setPoblacionInicialDepredadores(estadoInicial.getCantidadDepredadores());
        metricas.setPoblacionInicialCarroneros(estadoInicial.getCantidadTerceraEspecie());
        metricas.setPoblacionFinalPresas(estadoFinal.getCantidadPresas());
        metricas.setPoblacionFinalDepredadores(estadoFinal.getCantidadDepredadores());
        metricas.setPoblacionFinalCarroneros(estadoFinal.getCantidadTerceraEspecie());
        
        // Procesar evolución y calcular métricas
        int maxPresas = 0;
        int maxDepredadores = 0;
        int maxCarroneros = 0;
        double sumaPresas = 0;
        double sumaDepredadores = 0;
        double sumaCarroneros = 0;
        double sumaOcupacion = 0;
        
        for (EstadoTurno estado : estados) {
            int presas = estado.getCantidadPresas();
            int depredadores = estado.getCantidadDepredadores();
            int carroneros = estado.getCantidadTerceraEspecie();
            double ocupacion = (presas + depredadores + carroneros) * 100.0 / 100.0;
            
            // Evolución para gráficos
            metricas.getEvolucionPresas().add(presas);
            metricas.getEvolucionDepredadores().add(depredadores);
            metricas.getEvolucionCarroneros().add(carroneros);
            metricas.getEvolucionOcupacion().add(ocupacion);
            
            // Máximos
            maxPresas = Math.max(maxPresas, presas);
            maxDepredadores = Math.max(maxDepredadores, depredadores);
            maxCarroneros = Math.max(maxCarroneros, carroneros);
            
            // Sumas para promedios
            sumaPresas += presas;
            sumaDepredadores += depredadores;
            sumaCarroneros += carroneros;
            sumaOcupacion += ocupacion;
            
            // Detectar extinciones
            if (presas == 0 && metricas.getTurnoExtincionPresas() == -1 && estado.getNumeroTurno() > 0) {
                metricas.setTurnoExtincionPresas(estado.getNumeroTurno());
            }
            if (depredadores == 0 && metricas.getTurnoExtincionDepredadores() == -1 && estado.getNumeroTurno() > 0) {
                metricas.setTurnoExtincionDepredadores(estado.getNumeroTurno());
            }
            if (carroneros == 0 && metricas.getTurnoExtincionCarroneros() == -1 && estado.getNumeroTurno() > 0) {
                metricas.setTurnoExtincionCarroneros(estado.getNumeroTurno());
            }
        }
        
        metricas.setMaxPresas(maxPresas);
        metricas.setMaxDepredadores(maxDepredadores);
        metricas.setMaxCarroneros(maxCarroneros);
        
        // Promedios
        int n = estados.size();
        metricas.setPromedioPresas(sumaPresas / n);
        metricas.setPromedioDepredadores(sumaDepredadores / n);
        metricas.setPromedioCarroneros(sumaCarroneros / n);
        metricas.setPromedioOcupacion(sumaOcupacion / n);
        
        // Desviaciones estándar (variabilidad)
        metricas.setDesviacionPresas(calcularDesviacion(metricas.getEvolucionPresas(), metricas.getPromedioPresas()));
        metricas.setDesviacionDepredadores(calcularDesviacion(metricas.getEvolucionDepredadores(), metricas.getPromedioDepredadores()));
        
        // Índice de estabilidad (menor desviación = mayor estabilidad)
        double desviacionTotal = metricas.getDesviacionPresas() + metricas.getDesviacionDepredadores();
        metricas.setIndiceEstabilidad(1000.0 / (1.0 + desviacionTotal)); // Normalizado
        
        // Velocidad de extinción (turnos hasta primera extinción)
        int primeraExtincion = obtenerPrimeraExtincion(metricas);
        if (primeraExtincion > 0) {
            metricas.setVelocidadExtincion(primeraExtincion);
        } else {
            metricas.setVelocidadExtincion(metricas.getTurnosTotales()); // No hubo extinción
        }
        
        return metricas;
    }
    
    /**
     * Calcula la desviación estándar de una lista de valores
     */
    private static double calcularDesviacion(List<Integer> valores, double promedio) {
        double suma = 0;
        for (int valor : valores) {
            suma += Math.pow(valor - promedio, 2);
        }
        return Math.sqrt(suma / valores.size());
    }
    
    /**
     * Obtiene el turno de la primera extinción
     */
    private static int obtenerPrimeraExtincion(MetricasEscenario metricas) {
        int min = Integer.MAX_VALUE;
        boolean hayExtincion = false;
        
        if (metricas.getTurnoExtincionPresas() > 0) {
            min = Math.min(min, metricas.getTurnoExtincionPresas());
            hayExtincion = true;
        }
        if (metricas.getTurnoExtincionDepredadores() > 0) {
            min = Math.min(min, metricas.getTurnoExtincionDepredadores());
            hayExtincion = true;
        }
        if (metricas.getTurnoExtincionCarroneros() > 0) {
            min = Math.min(min, metricas.getTurnoExtincionCarroneros());
            hayExtincion = true;
        }
        
        return hayExtincion ? min : -1;
    }
    
    /**
     * Genera conclusiones automáticas basadas en las métricas
     */
    public static String generarConclusiones(MetricasEscenario metricas) {
        StringBuilder conclusiones = new StringBuilder();
        
        conclusiones.append("=== ANÁLISIS: ").append(metricas.getNombreEscenario()).append(" ===\n\n");
        
        // Análisis de equilibrio
        if (metricas.getDesviacionPresas() < 5 && metricas.getDesviacionDepredadores() < 5) {
            conclusiones.append("✓ EQUILIBRIO MANTENIDO: Las poblaciones se mantuvieron estables.\n");
        } else {
            conclusiones.append("✗ DESEQUILIBRIO: Alta variabilidad en las poblaciones.\n");
        }
        
        // Especie dominante
        if (metricas.getPromedioPresas() > metricas.getPromedioDepredadores() * 2) {
            conclusiones.append("✓ PRESAS DOMINANTES: Las presas superaron significativamente a los depredadores.\n");
        } else if (metricas.getPromedioDepredadores() > metricas.getPromedioPresas()) {
            conclusiones.append("✓ DEPREDADORES DOMINANTES: Los depredadores superaron a las presas.\n");
        } else {
            conclusiones.append("✓ EQUILIBRIO POBLACIONAL: Las especies mantuvieron un balance.\n");
        }
        
        // Extinciones
        if (metricas.getTurnoExtincionPresas() > 0) {
            conclusiones.append("✗ PRESAS EXTINTAS en turno ").append(metricas.getTurnoExtincionPresas()).append("\n");
        }
        if (metricas.getTurnoExtincionDepredadores() > 0) {
            conclusiones.append("✗ DEPREDADORES EXTINTOS en turno ").append(metricas.getTurnoExtincionDepredadores()).append("\n");
        }
        
        // Velocidad de extinción
        if (metricas.getVelocidadExtincion() < 10) {
            conclusiones.append("⚠ EXTINCIÓN RÁPIDA: El ecosistema colapsó en menos de 10 turnos.\n");
        } else if (metricas.getVelocidadExtincion() < metricas.getTurnosTotales()) {
            conclusiones.append("⚠ EXTINCIÓN GRADUAL: El ecosistema colapsó en ").append((int)metricas.getVelocidadExtincion()).append(" turnos.\n");
        } else {
            conclusiones.append("✓ SIN COLAPSO TOTAL: El ecosistema se mantuvo hasta el final.\n");
        }
        
        // Ocupación
        if (metricas.getPromedioOcupacion() > 80) {
            conclusiones.append("✓ ALTA OCUPACIÓN: El ecosistema se mantuvo muy poblado (").append(String.format("%.1f", metricas.getPromedioOcupacion())).append("%).\n");
        } else if (metricas.getPromedioOcupacion() > 50) {
            conclusiones.append("✓ OCUPACIÓN MODERADA: ").append(String.format("%.1f", metricas.getPromedioOcupacion())).append("% de ocupación promedio.\n");
        } else {
            conclusiones.append("⚠ BAJA OCUPACIÓN: El ecosistema tuvo poca densidad poblacional.\n");
        }
        
        return conclusiones.toString();
    }
    
    /**
     * Comparación de los tres escenarios y determina el más estable
     */
    public static String compararEstabilidad(MetricasEscenario eq, MetricasEscenario depDom, MetricasEscenario presDom) {
        StringBuilder analisis = new StringBuilder();
        
        analisis.append("=== ANÁLISIS TRANSVERSAL ===\n\n");
        
        // Encontrar el más estable
        MetricasEscenario masEstable = eq;
        if (depDom.getIndiceEstabilidad() > masEstable.getIndiceEstabilidad()) {
            masEstable = depDom;
        }
        if (presDom.getIndiceEstabilidad() > masEstable.getIndiceEstabilidad()) {
            masEstable = presDom;
        }
        
        analisis.append("✓ MAYOR ESTABILIDAD: ").append(masEstable.getNombreEscenario())
                .append(" (Índice: ").append(String.format("%.2f", masEstable.getIndiceEstabilidad())).append(")\n\n");
        
        // Factor más influyente
        analisis.append("✓ FACTORES DETERMINANTES:\n");
        
        double rangoInicialPresas = Math.max(eq.getPoblacionInicialPresas(), Math.max(depDom.getPoblacionInicialPresas(), presDom.getPoblacionInicialPresas())) -
                                    Math.min(eq.getPoblacionInicialPresas(), Math.min(depDom.getPoblacionInicialPresas(), presDom.getPoblacionInicialPresas()));
        
        if (rangoInicialPresas > 20) {
            analisis.append("  - CANTIDAD INICIAL fue determinante (diferencia de ").append((int)rangoInicialPresas).append(" presas)\n");
        }
        
        if (masEstable.getTurnosTotales() > 30) {
            analisis.append("  - REGLAS DE REPRODUCCIÓN permitieron supervivencia prolongada\n");
        }
        
        if (masEstable.getPromedioOcupacion() > 60) {
            analisis.append("  - DENSIDAD POBLACIONAL alta favoreció la estabilidad\n");
        }
        
        return analisis.toString();
    }
}