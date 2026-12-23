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
                "★", "◆", "●", "▲", "■", "♥",
                "♣", "♠", "♪", "☀", "☂", "✿"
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

    public ResultadoTurno seleccionarBloque(int f, int c) {
        // Durante la pausa no se aceptan clics
        if (enPausa) {
            return ResultadoTurno.IGNORADO;
        }
        // Fuera del tablero
        if (f < 0 || c < 0 || f >= tablero.length || c >= tablero[0].length) {
            return ResultadoTurno.IGNORADO;
        }

        Bloque bloque = tablero[f][c]; //guarda los bloques para usarlos despues(revelar, comparar...)

        //Si ya esta en pareja o no esta oculto, se ignora el click
        if (bloque.isEmparejado() || !bloque.estaOculto()) {
            return ResultadoTurno.IGNORADO;
        }
        //Si seleccionas un bloque, y luego seleccionas el mismo, no lo cuenta, lo ignora
        if (primerSeleccionado != null && bloque == primerSeleccionado) {
            return ResultadoTurno.IGNORADO;
        }

        bloque.revelar();

        /* Primer clic del turno. Si hay no hay primer bloque(=null), entonces guarda en primer bloque el
        siguiente seleccionado */
        if (primerSeleccionado == null) {
            primerSeleccionado = bloque;
            return ResultadoTurno.PRIMER_BLOQUE;
        }
        // else, Segundo clic: cuenta un intento
        segundoSeleccionado = bloque;
        intentos++;

        if (primerSeleccionado.getSimbolo().equals(segundoSeleccionado.getSimbolo())) {
            primerSeleccionado.marcarEmparejado();
            segundoSeleccionado.marcarEmparejado();
            parejasEncontradas++;
            primerSeleccionado = null;
            segundoSeleccionado = null;

            if (estaTerminada()) {
                return ResultadoTurno.PARTIDA_GANADA;
            }
            return ResultadoTurno.PAREJA_HALLADA;
        }
        //else, No coinciden: marcar pausa (la UI espera 1 s y llama finalizarPausaNoCoincide)
        enPausa = true;
        return ResultadoTurno.NO_COINCIDE;
    }

    public boolean estaTerminada() {
        return parejasEncontradas == nivel.getTotalParejas();
    }

    /* Lo llama la UI tras ~1 s cuando no hubo pareja. */
    public void finalizarPausaNoCoincide() {
        if (primerSeleccionado != null) {
            primerSeleccionado.ocultar();
        }
        if (segundoSeleccionado != null) {
            segundoSeleccionado.ocultar();
        }
        primerSeleccionado = null;
        segundoSeleccionado = null;
        enPausa = false;
    }

    /*Solo se puede guardar entre intentos (sin selección a medias ni pausa). */
    public boolean puedeGuardar() {
        return !enPausa
                && primerSeleccionado == null
                && segundoSeleccionado == null
                && !estaTerminada();
    }

    /* Valida que lo que hace la app tenga sentido, Evalua posibilidades de errores y retorna falso */
    public boolean validarIntegridad() {
        if (nivel == null || tablero == null) {
            return false;
        }
        int filas = nivel.getFilas();
        int columnas = nivel.getColumnas();
        if (tablero.length != filas) {
            return false;
        }
        for (int f = 0; f < filas; f++) {
            if (tablero[f] == null || tablero[f].length != columnas) {
                return false;
            }
            for (int c = 0; c < columnas; c++) {
                if (tablero[f][c] == null) {
                    return false;
                }
            }
        }
        if (parejasEncontradas < 0 || parejasEncontradas > nivel.getTotalParejas()) {
            return false;
        }
        if (intentos < 0) {
            return false;
        }
        return true;
    }

    public NivelDificultad getNivel() { return nivel; }
    public Bloque[][] getTablero() { return tablero; }
    public int getIntentos() { return intentos; }
    public int getParejasEncontradas() { return parejasEncontradas; }
    public boolean isEnPausa() { return enPausa; }
    public Bloque getBloque(int f, int c) { return tablero[f][c]; }
} //Fin clase Partida.java
