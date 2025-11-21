package Modelo;

/**
 * Clase Modelo que representa la Tercera Especie (Carroñero) SOLO contiene
 * datos, sin lógica de negocio
 */
public class TerceraEspecie extends Animal {

    // Atributos específicos del Carroñero
    private int turnosSinAlimento;
    private int vecesAlimentadoUltimos2Turnos;
    private boolean pudoComerEsteTurno;

    // Constructor vacío
    public TerceraEspecie() {
        super();
        this.tipo = "Carroñero";
        this.turnosSinAlimento = 0;
        this.vecesAlimentadoUltimos2Turnos = 0;
        this.pudoComerEsteTurno = false;
    }

    // Constructor con posición
    public TerceraEspecie(int posicionX, int posicionY) {
        super(posicionX, posicionY, "Carroñero");
        this.turnosSinAlimento = 0;
        this.vecesAlimentadoUltimos2Turnos = 0;
        this.pudoComerEsteTurno = false;
    }

    // Getters y Setters
    public int getTurnosSinAlimento() {
        return turnosSinAlimento;
    }

    public void setTurnosSinAlimento(int turnosSinAlimento) {
        this.turnosSinAlimento = turnosSinAlimento;
    }

    public int getVecesAlimentadoUltimos2Turnos() {
        return vecesAlimentadoUltimos2Turnos;
    }

    public void setVecesAlimentadoUltimos2Turnos(int vecesAlimentadoUltimos2Turnos) {
        this.vecesAlimentadoUltimos2Turnos = vecesAlimentadoUltimos2Turnos;
    }

    public boolean isPudoComerEsteTurno() {
        return pudoComerEsteTurno;
    }

    public void setPudoComerEsteTurno(boolean pudoComerEsteTurno) {
        this.pudoComerEsteTurno = pudoComerEsteTurno;
    }

    @Override
    public String toString() {
        return "Carroñero " + id + " en (" + posicionX + "," + posicionY
                + ") - Sin alimento: " + turnosSinAlimento + " turnos"
                + " - Alimentado últimos 2 turnos: " + vecesAlimentadoUltimos2Turnos
                + (estaMutado ? " [MUTADO]" : "");
    }

    // Métodos abstractos heredados (delegados a GestorTerceraEspecie)
    @Override
    public void mover(Ecosistema ecosistema) {
        // Este método ya no se usa, toda la lógica está en GestorTerceraEspecie
    }

    @Override
    public boolean puedeReproducirse() {
        return vecesAlimentadoUltimos2Turnos >= 1;
    }

    @Override
    public Animal reproducir(Ecosistema ecosistema) {
        // Este método ya no se usa, toda la lógica está en GestorTerceraEspecie
        return null;
    }
}
