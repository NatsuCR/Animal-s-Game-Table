/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Datos;

import Modelo.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 
 * @author jarav
 */

public class GestorEcosistema {
    
    /**
     * Inicializa la matriz 10x10 con celdas vacías
     */
    public static void inicializarMatriz(Ecosistema ecosistema) {
        Celda[][] matriz = new Celda[Ecosistema.TAMANO_MATRIZ][Ecosistema.TAMANO_MATRIZ];
        
        for (int i = 0; i < Ecosistema.TAMANO_MATRIZ; i++) {
            for (int j = 0; j < Ecosistema.TAMANO_MATRIZ; j++) {
                matriz[i][j] = new Celda(i, j);
            }
        }
        
        ecosistema.setMatriz(matriz);
    }
    
    /**
     * Obtiene las celdas vacías adyacentes a una posición
     * Direcciones: arriba, abajo, izquierda, derecha
     */
    public static List<Celda> obtenerCeldasVaciasAdyacentes(Ecosistema ecosistema, int x, int y) {
        List<Celda> celdasVacias = new ArrayList<>();
        Celda[][] matriz = ecosistema.getMatriz();
        
        // Arriba
        if (x > 0 && matriz[x-1][y].estaVacia()) {
            celdasVacias.add(matriz[x-1][y]);
        }
        
        // Abajo
        if (x < Ecosistema.TAMANO_MATRIZ - 1 && matriz[x+1][y].estaVacia()) {
            celdasVacias.add(matriz[x+1][y]);
        }
        
        // Izquierda
        if (y > 0 && matriz[x][y-1].estaVacia()) {
            celdasVacias.add(matriz[x][y-1]);
        }
        
        // Derecha
        if (y < Ecosistema.TAMANO_MATRIZ - 1 && matriz[x][y+1].estaVacia()) {
            celdasVacias.add(matriz[x][y+1]);
        }
        
        return celdasVacias;
    }
    
    /**
     * Obtiene las celdas con presas adyacentes a una posición
     */
    public static List<Celda> obtenerCeldasConPresasAdyacentes(Ecosistema ecosistema, int x, int y) {
        List<Celda> celdasConPresas = new ArrayList<>();
        Celda[][] matriz = ecosistema.getMatriz();
        
        // Arriba
        if (x > 0 && matriz[x-1][y].tienePresa()) {
            celdasConPresas.add(matriz[x-1][y]);
        }
        
        // Abajo
        if (x < Ecosistema.TAMANO_MATRIZ - 1 && matriz[x+1][y].tienePresa()) {
            celdasConPresas.add(matriz[x+1][y]);
        }
        
        // Izquierda
        if (y > 0 && matriz[x][y-1].tienePresa()) {
            celdasConPresas.add(matriz[x][y-1]);
        }
        
        // Derecha
        if (y < Ecosistema.TAMANO_MATRIZ - 1 && matriz[x][y+1].tienePresa()) {
            celdasConPresas.add(matriz[x][y+1]);
        }
        
        return celdasConPresas;
    }
    
    /**
     * Obtiene una celda vacía aleatoria de toda la matriz
     */
    public static Celda obtenerCeldaVaciaAleatoria(Ecosistema ecosistema) {
        List<Celda> celdasVacias = new ArrayList<>();
        Celda[][] matriz = ecosistema.getMatriz();
        
        for (int i = 0; i < Ecosistema.TAMANO_MATRIZ; i++) {
            for (int j = 0; j < Ecosistema.TAMANO_MATRIZ; j++) {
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
     * Cuenta las celdas vacías totales
     */
    public static int contarCeldasVacias(Ecosistema ecosistema) {
        int contador = 0;
        Celda[][] matriz = ecosistema.getMatriz();
        
        for (int i = 0; i < Ecosistema.TAMANO_MATRIZ; i++) {
            for (int j = 0; j < Ecosistema.TAMANO_MATRIZ; j++) {
                if (matriz[i][j].estaVacia()) {
                    contador++;
                }
            }
        }
        
        return contador;
    }
    
    /**
     * Mueve un animal a una nueva posición
     */
    public static void moverAnimal(Ecosistema ecosistema, Animal animal, int nuevoX, int nuevoY) {
        Celda[][] matriz = ecosistema.getMatriz();
        
        // Remover de posición actual
        matriz[animal.getPosicionX()][animal.getPosicionY()].removerAnimal();
        
        // Colocar en nueva posición
        animal.setPosicion(nuevoX, nuevoY);
        matriz[nuevoX][nuevoY].colocarAnimal(animal);
    }
    
    /**
     * Elimina un animal del ecosistema (cuando es comido)
     */
    public static void eliminarAnimal(Ecosistema ecosistema, Animal animal) {
        Celda[][] matriz = ecosistema.getMatriz();
        matriz[animal.getPosicionX()][animal.getPosicionY()].removerAnimal();
        
        if (animal instanceof Presa) {
            ecosistema.getPresas().remove(animal);
        } else if (animal instanceof Depredador) {
            ecosistema.getDepredadores().remove(animal);
        } else if (animal instanceof TerceraEspecie) {
            ecosistema.getTercerasEspecies().remove(animal);
        }
    }
    
    /**
     * Obtiene una representación visual de la matriz en texto
     */
    public static String obtenerMatrizTexto(Ecosistema ecosistema) {
        StringBuilder sb = new StringBuilder();
        Celda[][] matriz = ecosistema.getMatriz();
        
        for (int i = 0; i < Ecosistema.TAMANO_MATRIZ; i++) {
            for (int j = 0; j < Ecosistema.TAMANO_MATRIZ; j++) {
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
    
    /**
     * Guarda el estado actual del ecosistema en el historial
     * MODIFICADO: Ahora incluye el nombre del escenario
     */
    public static void guardarEstadoActual(Ecosistema ecosistema) {
        int celdasVacias = contarCeldasVacias(ecosistema);
        
        // CAMBIO CLAVE: Usar constructor con nombreEscenario
        EstadoTurno estado = new EstadoTurno(
            ecosistema.getTipoEscenario(),  // Nombre del escenario
            ecosistema.getTurnoActual(),
            ecosistema.getPresas().size(),
            ecosistema.getDepredadores().size(),
            ecosistema.getTercerasEspecies().size(),
            celdasVacias
        );
        
        // Agregar eventos del turno
        for (String evento : ecosistema.getEventosActuales()) {
            estado.agregarEvento(evento);
        }
        
        ecosistema.getHistorialTurnos().add(estado);
        
        // También guardar en archivo (ahora con nombre de escenario)
        GestorArchivos.guardarEstadoTurno(estado);
    }
}
