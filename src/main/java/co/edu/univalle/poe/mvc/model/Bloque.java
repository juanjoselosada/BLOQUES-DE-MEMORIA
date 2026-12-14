package co.edu.univalle.poe.mvc.model;

import java.io.Serializable;

/*Esta clase Bloque es una casilla en el tablero, si se ve, o no,
o ya esta emparejado*/
public class Bloque implements Serializable {

    // Numero de version de clase para la serializacion. Es para revisar que las versiones coincidan
    private static final long serialVersionUID = 1L;

    /*Esta parte se hace porque al ser un juego que funciona sobre una grilla
    no se podria unicamente hacer por scenne builder, ya que el programa
    necesita saber en todo momento que objeto esta o no esta en la grilla y
    en que fila o columan para determinar si es o no la misma tarjeta*/
    private final int fila;       // fila fija en el tablero
    private final int columna;    // columna fija
    private final String simbolo; // define la pareja (dos Bloques con el mismo)

    private boolean visibleTemporal; // volteado en este turno, aún no emparejado
    private boolean emparejado;      // ya encontró pareja (queda visible)

    public Bloque(int fila, int columna, String simbolo) {
        this.fila = fila;
        this.columna = columna;
        this.simbolo = simbolo;
        this.visibleTemporal = false; // empieza boca abajo
        this.emparejado = false;
    }

    /* Muestra el símbolo (clic válido). */
    public void revelar() {
        this.visibleTemporal = true;
    }

    /* Lo oculta de nuevo (cuando no hubo pareja). */
    public void ocultar() {
        this.visibleTemporal = false;
    }

    /* Pareja encontrada: queda visible para siempre. */
    public void marcarEmparejado() {
        this.emparejado = true;
        this.visibleTemporal = false; // ya no hace falta el “temporal”
    }

    /** true si aún no se ve (ni emparejado ni revelado ahora). */
    public boolean estaOculto() {
        return !emparejado && !visibleTemporal;
    }

    public String getSimbolo() {
        return simbolo;
    }

    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }

    public boolean isVisibleTemporal() {
        return visibleTemporal;
    }

    public boolean isEmparejado() {
        return emparejado;
    }

} //(fin Bloque.java)
