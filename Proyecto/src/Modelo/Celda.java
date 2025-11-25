/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import javax.swing.ImageIcon;

/**
 *
 * @author aleja
 */
public class Celda {

    // Atributos
    private int x;
    private int y;
    private Animal contenido; // null si está vacía
    private ImageIcon icono;

    // Constructor
    public Celda(int x, int y) {
        this.x = x;
        this.y = y;
        this.contenido = null;
        this.icono = null;
    }

    /**
     * Verifica si la celda está vacía
     *
     * @return true si no contiene ningún animal
     */
    public boolean estaVacia() {
        return contenido == null;
    }

    /**
     * Coloca un animal en la celda
     *
     * @param animal El animal a colocar
     */
    public void colocarAnimal(Animal animal) {
        this.contenido = animal;
        if (animal != null) {
            animal.setPosicion(this.x, this.y);
        }
        actualizarIcono();
    }

    /**
     * Remueve el animal de la celda y lo retorna
     *
     * @return El animal que estaba en la celda
     */
    public Animal removerAnimal() {
        Animal animalRemovido = this.contenido;
        this.contenido = null;
        actualizarIcono();
        return animalRemovido;
    }

    /**
     * Obtiene el animal que está en la celda
     *
     * @return El animal o null si está vacía
     */
    public Animal getContenido() {
        return contenido;
    }

    /**
     * Actualiza el icono de la celda según su contenido Este método será usado por la interfaz gráfica
     */
    public void actualizarIcono() {
        if (contenido == null) {
            // Celda vacía - icono de pasto o tierra
            icono = null; // Se asignará en la interfaz gráfica
        } else {
            // Celda con animal - icono según tipo
            String tipo = contenido.getTipo();
            boolean mutado = contenido.isEstaMutado();

            // Los íconos se cargarán desde GeneradorIconos en la capa Datos
            // Por ahora solo guardamos la referencia
            icono = null; // Se asignará en la interfaz gráfica
        }
    }

    /**
     * Verifica si la celda contiene una presa
     *
     * @return true si contiene una presa
     */
    public boolean tienePresa() {
        return contenido != null && contenido instanceof Presa;
    }

    /**
     * Verifica si la celda contiene un depredador
     *
     * @return true si contiene un depredador
     */
    public boolean tieneDepredador() {
        return contenido != null && contenido instanceof Depredador;
    }

    public boolean tieneCadaver() {
        return contenido != null && contenido instanceof Cadaver;
    }

    /**
     * Obtiene la descripción del contenido de la celda
     *
     * @return String describiendo el contenido
     */
    public String getDescripcion() {
        if (estaVacia()) {
            return "Celda vacía en (" + x + "," + y + ")";
        } else {
            return contenido.toString();
        }
    }

    // Getters y Setters
    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public void setContenido(Animal contenido) {
        this.contenido = contenido;
        actualizarIcono();
    }

    public ImageIcon getIcono() {
        return icono;
    }

    public void setIcono(ImageIcon icono) {
        this.icono = icono;
    }

    @Override
    public String toString() {
        return "Celda[" + x + "," + y + "] - "
                + (estaVacia() ? "Vacía" : contenido.getTipo());
    }
}
