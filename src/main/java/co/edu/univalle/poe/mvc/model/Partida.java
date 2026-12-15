package co.edu.univalle.poe.mvc.model;

import java.io.Serializable;

public class Partida {
    private static final long serialVersionUID = 1L;

    private NivelDificultad nivel;     // dificultad elegida
    private Bloque[][] tablero;        // grilla de casillas
    private int intentos;              //se suma al 2.º bloque válido. Cuenta cuantas veces intentaste emparejar
    private int parejasEncontradas;    // cuántas parejas ya halló

    private Bloque primerSeleccionado;  // 1.º clic del turno (o null)
    private Bloque segundoSeleccionado; // 2.º clic del turno (o null)
    private boolean enPausa;            /* true mientras esperamos 1 s tras no-match
                                           esto lo hacemos, para que durante este segundo
                                           el programa no admita clics, y quede de cierta forma
                                           congelado, asi se pueden ver las fichas seleccionadas
                                           antes de que se guarden*/

    public Partida(NivelDificultad nivel) {
        this.nivel = nivel;
        this.intentos = 0;
        this.parejasEncontradas = 0;
        this.primerSeleccionado = null;
        this.segundoSeleccionado = null;
        this.enPausa = false;
        inicializarYMezclarTablero(); // crea y baraja el tablero

    }

} //Fin clase Partida.java
