/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.List;
import java.util.ArrayList;

/**
 *
 * @author aleja
 */
public class MetricasEscenario {

    private String nombreEscenario;
    private int turnosTotales;

    // Poblaciones
    private int poblacionInicialPresas;
    private int poblacionInicialDepredadores;
    private int poblacionInicialCarroneros;
    private int poblacionFinalPresas;
    private int poblacionFinalDepredadores;
    private int poblacionFinalCarroneros;

    // Extinciones
    private int turnoExtincionPresas;
    private int turnoExtincionDepredadores;
    private int turnoExtincionCarroneros;

    // Poblaciones máximas alcanzadas
    private int maxPresas;
    private int maxDepredadores;
    private int maxCarroneros;

    // Evolución de poblaciones (para gráficos)
    private List<Integer> evolucionPresas;
    private List<Integer> evolucionDepredadores;
    private List<Integer> evolucionCarroneros;
    private List<Double> evolucionOcupacion;

    // Métricas calculadas
    private double promedioPresas;
    private double promedioDepredadores;
    private double promedioCarroneros;
    private double promedioOcupacion;
    private double desviacionPresas;
    private double desviacionDepredadores;
    private double indiceEstabilidad;
    private double velocidadExtincion;

    public MetricasEscenario(String nombreEscenario) {
        this.nombreEscenario = nombreEscenario;
        this.evolucionPresas = new ArrayList<>();
        this.evolucionDepredadores = new ArrayList<>();
        this.evolucionCarroneros = new ArrayList<>();
        this.evolucionOcupacion = new ArrayList<>();
        this.turnoExtincionPresas = -1;
        this.turnoExtincionDepredadores = -1;
        this.turnoExtincionCarroneros = -1;
    }

    // Getters y Setters
    public String getNombreEscenario() {
        return nombreEscenario;
    }

    public void setNombreEscenario(String nombreEscenario) {
        this.nombreEscenario = nombreEscenario;
    }

    public int getTurnosTotales() {
        return turnosTotales;
    }

    public void setTurnosTotales(int turnosTotales) {
        this.turnosTotales = turnosTotales;
    }

    public int getPoblacionInicialPresas() {
        return poblacionInicialPresas;
    }

    public void setPoblacionInicialPresas(int poblacionInicialPresas) {
        this.poblacionInicialPresas = poblacionInicialPresas;
    }

    public int getPoblacionInicialDepredadores() {
        return poblacionInicialDepredadores;
    }

    public void setPoblacionInicialDepredadores(int poblacionInicialDepredadores) {
        this.poblacionInicialDepredadores = poblacionInicialDepredadores;
    }

    public int getPoblacionInicialCarroneros() {
        return poblacionInicialCarroneros;
    }

    public void setPoblacionInicialCarroneros(int poblacionInicialCarroneros) {
        this.poblacionInicialCarroneros = poblacionInicialCarroneros;
    }

    public int getPoblacionFinalPresas() {
        return poblacionFinalPresas;
    }

    public void setPoblacionFinalPresas(int poblacionFinalPresas) {
        this.poblacionFinalPresas = poblacionFinalPresas;
    }

    public int getPoblacionFinalDepredadores() {
        return poblacionFinalDepredadores;
    }

    public void setPoblacionFinalDepredadores(int poblacionFinalDepredadores) {
        this.poblacionFinalDepredadores = poblacionFinalDepredadores;
    }

    public int getPoblacionFinalCarroneros() {
        return poblacionFinalCarroneros;
    }

    public void setPoblacionFinalCarroneros(int poblacionFinalCarroneros) {
        this.poblacionFinalCarroneros = poblacionFinalCarroneros;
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

    public int getTurnoExtincionCarroneros() {
        return turnoExtincionCarroneros;
    }

    public void setTurnoExtincionCarroneros(int turnoExtincionCarroneros) {
        this.turnoExtincionCarroneros = turnoExtincionCarroneros;
    }

    public int getMaxPresas() {
        return maxPresas;
    }

    public void setMaxPresas(int maxPresas) {
        this.maxPresas = maxPresas;
    }

    public int getMaxDepredadores() {
        return maxDepredadores;
    }

    public void setMaxDepredadores(int maxDepredadores) {
        this.maxDepredadores = maxDepredadores;
    }

    public int getMaxCarroneros() {
        return maxCarroneros;
    }

    public void setMaxCarroneros(int maxCarroneros) {
        this.maxCarroneros = maxCarroneros;
    }

    public List<Integer> getEvolucionPresas() {
        return evolucionPresas;
    }

    public List<Integer> getEvolucionDepredadores() {
        return evolucionDepredadores;
    }

    public List<Integer> getEvolucionCarroneros() {
        return evolucionCarroneros;
    }

    public List<Double> getEvolucionOcupacion() {
        return evolucionOcupacion;
    }

    public double getPromedioPresas() {
        return promedioPresas;
    }

    public void setPromedioPresas(double promedioPresas) {
        this.promedioPresas = promedioPresas;
    }

    public double getPromedioDepredadores() {
        return promedioDepredadores;
    }

    public void setPromedioDepredadores(double promedioDepredadores) {
        this.promedioDepredadores = promedioDepredadores;
    }

    public double getPromedioCarroneros() {
        return promedioCarroneros;
    }

    public void setPromedioCarroneros(double promedioCarroneros) {
        this.promedioCarroneros = promedioCarroneros;
    }

    public double getPromedioOcupacion() {
        return promedioOcupacion;
    }

    public void setPromedioOcupacion(double promedioOcupacion) {
        this.promedioOcupacion = promedioOcupacion;
    }

    public double getDesviacionPresas() {
        return desviacionPresas;
    }

    public void setDesviacionPresas(double desviacionPresas) {
        this.desviacionPresas = desviacionPresas;
    }

    public double getDesviacionDepredadores() {
        return desviacionDepredadores;
    }

    public void setDesviacionDepredadores(double desviacionDepredadores) {
        this.desviacionDepredadores = desviacionDepredadores;
    }

    public double getIndiceEstabilidad() {
        return indiceEstabilidad;
    }

    public void setIndiceEstabilidad(double indiceEstabilidad) {
        this.indiceEstabilidad = indiceEstabilidad;
    }

    public double getVelocidadExtincion() {
        return velocidadExtincion;
    }

    public void setVelocidadExtincion(double velocidadExtincion) {
        this.velocidadExtincion = velocidadExtincion;
    }
}
