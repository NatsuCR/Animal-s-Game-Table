/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * 
 * @author aleja
 */
public class EstadoTurno {
    
    // Atributos
    private String nombreEscenario;  // NUEVO: Nombre del escenario (Equilibrado, Depredadores Dominantes, etc)
    private int numeroTurno;
    private int cantidadPresas;
    private int cantidadDepredadores;
    private int cantidadTerceraEspecie;
    private int celdasVacias;
    private List<String> eventos;
    
    // Constructor
    public EstadoTurno(int numeroTurno) {
        this.nombreEscenario = "Sin especificar";
        this.numeroTurno = numeroTurno;
        this.cantidadPresas = 0;
        this.cantidadDepredadores = 0;
        this.cantidadTerceraEspecie = 0;
        this.celdasVacias = 0;
        this.eventos = new ArrayList<>();
    }
    
    // Constructor con nombre de escenario
    public EstadoTurno(String nombreEscenario, int numeroTurno) {
        this.nombreEscenario = nombreEscenario;
        this.numeroTurno = numeroTurno;
        this.cantidadPresas = 0;
        this.cantidadDepredadores = 0;
        this.cantidadTerceraEspecie = 0;
        this.celdasVacias = 0;
        this.eventos = new ArrayList<>();
    }
    
    // Constructor completo
    public EstadoTurno(String nombreEscenario, int numeroTurno, int cantidadPresas, int cantidadDepredadores,
                       int cantidadTerceraEspecie, int celdasVacias) {
        this.nombreEscenario = nombreEscenario;
        this.numeroTurno = numeroTurno;
        this.cantidadPresas = cantidadPresas;
        this.cantidadDepredadores = cantidadDepredadores;
        this.cantidadTerceraEspecie = cantidadTerceraEspecie;
        this.celdasVacias = celdasVacias;
        this.eventos = new ArrayList<>();
    }
    
    /**
     * Agrega un evento ocurrido durante este turno
     * @param evento Descripción del evento
     */
    public void agregarEvento(String evento) {
        this.eventos.add(evento);
    }
    
    /**
     * Obtiene todos los eventos en formato de texto
     * @return String con todos los eventos
     */
    public String getEventosTexto() {
        if (eventos.isEmpty()) {
            return "No hubo eventos especiales";
        }
        
        StringBuilder sb = new StringBuilder();
        for (String evento : eventos) {
            sb.append("- ").append(evento).append("\n");
        }
        return sb.toString();
    }
    
    /**
     * Calcula el total de animales en este turno
     * @return Total de animales
     */
    public int getTotalAnimales() {
        return cantidadPresas + cantidadDepredadores + cantidadTerceraEspecie;
    }
    
    /**
     * Calcula el porcentaje de ocupación del ecosistema
     * Asumiendo matriz 10x10 = 100 celdas
     * @return Porcentaje de ocupación (0-100)
     */
    public double getPorcentajeOcupacion() {
        int totalCeldas = 100; // Matriz 10x10
        int celdasOcupadas = getTotalAnimales();
        return (celdasOcupadas * 100.0) / totalCeldas;
    }
    
    /**
     * Verifica si alguna especie se extinguió en este turno
     * @return String con la especie extinta o null si no hay extinción
     */
    public String verificarExtincion() {
        if (cantidadPresas == 0 && cantidadPresas > 0) {
            return "Presas";
        }
        if (cantidadDepredadores == 0 && cantidadDepredadores > 0) {
            return "Depredadores";
        }
        if (cantidadTerceraEspecie == 0 && cantidadTerceraEspecie > 0) {
            return "TerceraEspecie";
        }
        return null;
    }
    
    /**
     * Convierte el estado a formato String para guardar en archivo
     * Formato: escenario|turno|presas|depredadores|terceraEspecie|vacias|eventos
     * @return String con datos separados por |
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(nombreEscenario).append("|");  // NUEVO: Incluir nombre del escenario
        sb.append(numeroTurno).append("|");
        sb.append(cantidadPresas).append("|");
        sb.append(cantidadDepredadores).append("|");
        sb.append(cantidadTerceraEspecie).append("|");
        sb.append(celdasVacias).append("|");
        
        // Eventos separados por punto y coma
        if (eventos.isEmpty()) {
            sb.append("SIN_EVENTOS");
        } else {
            for (int i = 0; i < eventos.size(); i++) {
                sb.append(eventos.get(i));
                if (i < eventos.size() - 1) {
                    sb.append(";");
                }
            }
        }
        
        return sb.toString();
    }
    
    /**
     * Crea un EstadoTurno desde una línea de texto del archivo
     * MODIFICADO: Ahora soporta tanto formato antiguo (6 campos) como nuevo (7 campos con escenario)
     * @param linea Línea con formato del toString()
     * @return EstadoTurno creado o null si hay error
     */
    public static EstadoTurno fromString(String linea) {
        try {
            String[] datos = linea.split("\\|");
            
            // Soportar formato nuevo con nombre de escenario (7 campos)
            if (datos.length == 7) {
                String escenario = datos[0];
                int turno = Integer.parseInt(datos[1]);
                int presas = Integer.parseInt(datos[2]);
                int depredadores = Integer.parseInt(datos[3]);
                int terceraEspecie = Integer.parseInt(datos[4]);
                int vacias = Integer.parseInt(datos[5]);
                
                EstadoTurno estado = new EstadoTurno(escenario, turno, presas, depredadores, 
                                                     terceraEspecie, vacias);
                
                // Parsear eventos
                if (!datos[6].equals("SIN_EVENTOS")) {
                    String[] eventos = datos[6].split(";");
                    for (String evento : eventos) {
                        estado.agregarEvento(evento);
                    }
                }
                
                return estado;
            }
            // Soportar formato antiguo sin nombre de escenario (6 campos) - para compatibilidad
            else if (datos.length == 6) {
                int turno = Integer.parseInt(datos[0]);
                int presas = Integer.parseInt(datos[1]);
                int depredadores = Integer.parseInt(datos[2]);
                int terceraEspecie = Integer.parseInt(datos[3]);
                int vacias = Integer.parseInt(datos[4]);
                
                EstadoTurno estado = new EstadoTurno("Sin especificar", turno, presas, depredadores, 
                                                     terceraEspecie, vacias);
                
                // Parsear eventos
                if (!datos[5].equals("SIN_EVENTOS")) {
                    String[] eventos = datos[5].split(";");
                    for (String evento : eventos) {
                        estado.agregarEvento(evento);
                    }
                }
                
                return estado;
            }
            else {
                System.err.println("Formato inválido. Se esperaban 6 o 7 campos, se encontraron: " + datos.length);
                return null;
            }
        } catch (Exception e) {
            System.err.println("Error al parsear estado turno: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Genera un resumen del turno para mostrar en interfaz
     * @return String con resumen
     */
    public String getResumen() {
        return String.format(
            "=== TURNO %d - %s ===\n" +
            "Presas: %d\n" +
            "Depredadores: %d\n" +
            "Tercera Especie: %d\n" +
            "Celdas vacías: %d\n" +
            "Ocupación: %.1f%%\n" +
            "Eventos: %d",
            numeroTurno, nombreEscenario, cantidadPresas, cantidadDepredadores,
            cantidadTerceraEspecie, celdasVacias, getPorcentajeOcupacion(),
            eventos.size()
        );
    }
    
    // Getters y Setters
    
    public String getNombreEscenario() {
        return nombreEscenario;
    }
    
    public void setNombreEscenario(String nombreEscenario) {
        this.nombreEscenario = nombreEscenario;
    }
    
    public int getNumeroTurno() {
        return numeroTurno;
    }
    
    public void setNumeroTurno(int numeroTurno) {
        this.numeroTurno = numeroTurno;
    }
    
    public int getCantidadPresas() {
        return cantidadPresas;
    }
    
    public void setCantidadPresas(int cantidadPresas) {
        this.cantidadPresas = cantidadPresas;
    }
    
    public int getCantidadDepredadores() {
        return cantidadDepredadores;
    }
    
    public void setCantidadDepredadores(int cantidadDepredadores) {
        this.cantidadDepredadores = cantidadDepredadores;
    }
    
    public int getCantidadTerceraEspecie() {
        return cantidadTerceraEspecie;
    }
    
    public void setCantidadTerceraEspecie(int cantidadTerceraEspecie) {
        this.cantidadTerceraEspecie = cantidadTerceraEspecie;
    }
    
    public int getCeldasVacias() {
        return celdasVacias;
    }
    
    public void setCeldasVacias(int celdasVacias) {
        this.celdasVacias = celdasVacias;
    }
    
    public List<String> getEventos() {
        return eventos;
    }
    
    public void setEventos(List<String> eventos) {
        this.eventos = eventos;
    }
}