package co.edu.univalle.poe.mvc.controller;

import co.edu.univalle.poe.mvc.model.NivelDificultad;
import co.edu.univalle.poe.mvc.model.Partida;
import co.edu.univalle.poe.mvc.persistence.GestorPersistencia;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.util.StringConverter;

public class BloqueController {


    private static final String RUTA_ARCHIVO = "partida.dat";

    @FXML private ComboBox<NivelDificultad> cmbNivel;
    @FXML private Button btnNueva;
    @FXML private Button btnGuardar;
    @FXML private Button btnContinuar;
    @FXML private Label lblEstado;
    @FXML private Label lblMensaje;
    @FXML private GridPane gridTablero;

    private final GestorPersistencia gestor = new GestorPersistencia(RUTA_ARCHIVO);

    private Partida partida;
    private Button[][] botones;
    private PauseTransition pausa;

    @FXML
    public void initialize() {
        cmbNivel.getItems().addAll(NivelDificultad.values());
        cmbNivel.setConverter(new StringConverter<>() {
            @Override
            public String toString(NivelDificultad nivel) {
                if (nivel == null) return "";
                return switch (nivel) {
                    case FACIL -> "Fácil";
                    case INTERMEDIO -> "Intermedio";
                    case AVANZADO -> "Avanzado";
                };
            }

            @Override
            public NivelDificultad fromString(String texto) {
                return null; // el combo no es editable
            }
        });
        cmbNivel.getSelectionModel().select(NivelDificultad.FACIL);
    }

    // ---------- PARTE 2: construir el tablero ----------

    /** Crea un botón por cada bloque del nivel de la partida actual. */
    private void construirTablero() {
        gridTablero.getChildren().clear();

        NivelDificultad nivel = partida.getNivel();
        int filas = nivel.getFilas();
        int columnas = nivel.getColumnas();
        botones = new Button[filas][columnas];

        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                Button boton = new Button("?");
                boton.getStyleClass().addAll("bloque", "bloque-oculto");
                boton.setFocusTraversable(false);

                final int fila = f;
                final int columna = c;
                boton.setOnAction(e -> onBloque(fila, columna));

                botones[f][c] = boton;
                gridTablero.add(boton, c, f); // add(nodo, columna, fila)
            }
        }
    }

    /** Se implementa en la parte 5. */
    private void onBloque(int fila, int columna) {
    }
}