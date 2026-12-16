package co.edu.univalle.poe.mvc.model;

import java.io.Serializable;

public class Partida implements Serializable{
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

    private void inicializarYMezclarTablero(){
        int filas = nivel.getFilas();
        int columnas = nivel.getColumnas();
        int totalParejas = nivel.getTotalParejas();

        // Lista base: hasta 12 símbolos (alcanza para Avanzado), porque son 12 parejas, 12*2=24
        String[] base = {
                "A", "B", "C", "D", "E", "F",
                "G", "H", "I", "J", "K", "L"
        };
        /* Dos veces cada símbolo = las parejas. Guarda AA, BB, CC. Mas adelante en shufle lo desordena,
        y el ultimo for lo que hace es que pinta lo ya mezclado*/
        java.util.List<String> simbolos = new java.util.ArrayList<>();
        for (int i = 0; i < totalParejas; i++) {
            simbolos.add(base[i]);
            simbolos.add(base[i]);
        }
        java.util.Collections.shuffle(simbolos); // Mezcla la lista al azar, las parejas no quedan juntas

        tablero = new Bloque[filas][columnas]; // Crea la grilla vacia
        int k = 0;
        /*Este for lo que hace es que en cada casilla que recorre crea un bloque con esa posicion y el siguiente
        * simbolo de la lista/ Al finalizar, cada celda tiene un bloque boca abajo con su simbolo*/
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                tablero[f][c] = new Bloque(f, c, simbolos.get(k++));
            }
        }
    }


} //Fin clase Partida.java
