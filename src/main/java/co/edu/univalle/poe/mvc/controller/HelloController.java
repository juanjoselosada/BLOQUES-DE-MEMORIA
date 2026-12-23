package co.edu.univalle.poe.mvc.controller;

import co.edu.univalle.poe.mvc.model.Bloque;
import co.edu.univalle.poe.mvc.model.NivelDificultad;
import co.edu.univalle.poe.mvc.model.Partida;
import co.edu.univalle.poe.mvc.model.ResultadoTurno;
import co.edu.univalle.poe.mvc.persistence.GestorPersistencia;
import co.edu.univalle.poe.mvc.persistence.PersistenciaException;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.util.Duration;
import javafx.util.StringConverter;

public class HelloController {

    // ---------- PARTE 1: esqueleto ----------

    private static final String RUTA_ARCHIVO = "partida.dat";
    private static final String TEXTO_OCULTO = "?";

    @FXML private ComboBox<NivelDificultad> cmbNivel;
    @FXML private Button btnNueva;
    @FXML private Button btnGuardar;
    @FXML private Button btnContinuar;
    @FXML private Label lblEstado;
    @FXML private Label lblMensaje;
    @FXML private GridPane gridTablero;

    private final GestorPersistencia gestor = new GestorPersistencia(RUTA_ARCHIVO);

    private Partida partida;              // null mientras no haya partida en curso
    private Button[][] botones;           // un botón por bloque, mismo [fila][columna] del modelo
    private PauseTransition pausa;        // pausa de 1 s cuando no coinciden

    @FXML
    public void initialize() {
        cmbNivel.getItems().addAll(NivelDificultad.values());
        cmbNivel.setConverter(new StringConverter<>() {
            @Override
            public String toString(NivelDificultad nivel) {
                return nombreNivel(nivel);
            }

            @Override
            public NivelDificultad fromString(String texto) {
                return null; // el combo no es editable
            }
        });
        cmbNivel.getSelectionModel().select(NivelDificultad.FACIL);
        refrescar();
    }

    private String nombreNivel(NivelDificultad nivel) {
        if (nivel == null) return "";
        return switch (nivel) {
            case FACIL -> "Fácil";
            case INTERMEDIO -> "Intermedio";
            case AVANZADO -> "Avanzado";
        };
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
                Button boton = new Button(TEXTO_OCULTO);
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

    // ---------- PARTE 3: pintar el estado ----------

    /** Refleja en pantalla el estado actual del modelo. */
    private void refrescar() {
        if (partida == null) {
            NivelDificultad elegido = cmbNivel.getValue();
            lblEstado.setText(String.format(
                    "Nivel actual · %s     Intentos · 0     Parejas · 0 de %d",
                    nombreNivel(elegido),
                    elegido == null ? 0 : elegido.getTotalParejas()));
            btnGuardar.setDisable(true);
            return;
        }

        NivelDificultad nivel = partida.getNivel();
        for (int f = 0; f < nivel.getFilas(); f++) {
            for (int c = 0; c < nivel.getColumnas(); c++) {
                Bloque bloque = partida.getBloque(f, c);
                Button boton = botones[f][c];

                boton.getStyleClass().removeAll(
                        "bloque-oculto", "bloque-volteado", "bloque-emparejado");

                if (bloque.isEmparejado()) {
                    boton.setText(bloque.getSimbolo());
                    boton.getStyleClass().add("bloque-emparejado");
                } else if (bloque.isVisibleTemporal()) {
                    boton.setText(bloque.getSimbolo());
                    boton.getStyleClass().add("bloque-volteado");
                } else {
                    boton.setText(TEXTO_OCULTO);
                    boton.getStyleClass().add("bloque-oculto");
                }
            }
        }

        lblEstado.setText(String.format(
                "Nivel actual · %s     Intentos · %d     Parejas · %d de %d",
                nombreNivel(nivel),
                partida.getIntentos(),
                partida.getParejasEncontradas(),
                nivel.getTotalParejas()));

        // Solo se puede guardar entre intentos (sin selección pendiente ni pausa)
        btnGuardar.setDisable(!partida.puedeGuardar());
    }

    // ---------- PARTE 4: nueva partida ----------

    @FXML
    private void onNuevaPartida() {
        NivelDificultad nivel = cmbNivel.getValue();
        if (nivel == null) {
            nivel = NivelDificultad.FACIL;
            cmbNivel.getSelectionModel().select(nivel);
        }
        iniciarPartida(new Partida(nivel));
        lblMensaje.setText("Selecciona el primer bloque.");
    }

    /** Reemplaza la partida actual y reconstruye el tablero. */
    private void iniciarPartida(Partida nueva) {
        if (pausa != null) {
            pausa.stop(); // evita que una pausa vieja toque la partida nueva
            pausa = null;
        }
        partida = nueva;
        construirTablero();
        refrescar();
    }

    // ---------- PARTE 5: clic en un bloque ----------

    private void onBloque(int fila, int columna) {
        if (partida == null) {
            return;
        }

        ResultadoTurno resultado = partida.seleccionarBloque(fila, columna);

        switch (resultado) {
            case IGNORADO -> {
                // clic repetido, bloque emparejado o pausa activa: no cuenta
            }
            case PRIMER_BLOQUE -> {
                refrescar();
                lblMensaje.setText("Selecciona el segundo bloque.");
            }
            case PAREJA_HALLADA -> {
                refrescar();
                lblMensaje.setText("¡Pareja encontrada! Selecciona el siguiente bloque.");
            }
            case NO_COINCIDE -> {
                refrescar();
                lblMensaje.setText("No coinciden. Se ocultarán en un segundo...");
                ocultarTrasPausa();
            }
            case PARTIDA_GANADA -> {
                refrescar();
                lblMensaje.setText("¡Partida terminada!");
                mostrarVictoria();
            }
        }
    }

    // ---------- PARTE 6: pausa de 1 segundo ----------

    /** Deja visibles los dos bloques 1 s y luego los oculta. */
    private void ocultarTrasPausa() {
        final Partida actual = partida;
        pausa = new PauseTransition(Duration.seconds(1));
        pausa.setOnFinished(e -> {
            if (actual != partida) {
                return; // se cambió de partida durante la pausa
            }
            partida.finalizarPausaNoCoincide();
            refrescar();
            lblMensaje.setText("Selecciona el primer bloque.");
        });
        pausa.play();
    }

    // ---------- PARTE 7: fin de partida ----------

    private void mostrarVictoria() {
        mostrarAlerta(Alert.AlertType.INFORMATION, "¡Felicitaciones!",
                "Encontraste todas las parejas en " + partida.getIntentos() + " intentos.");
    }

    // ---------- PARTE 8: guardar partida ----------

    @FXML
    private void onGuardarPartida() {
        if (partida == null || !partida.puedeGuardar()) {
            return;
        }
        try {
            gestor.guardarPartida(partida);
            // Se confirma solo cuando el guardado terminó con éxito
            lblMensaje.setText("Partida guardada.");
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar",
                    e.getMensajeUsuario()
                            + "\nPuedes seguir jugando o iniciar una nueva partida.");
        }
    }

    // ---------- PARTE 9: continuar partida ----------

    @FXML
    private void onContinuarPartida() {
        // Caso normal: todavía no se ha guardado nada
        if (!gestor.existeArchivoGuardado()) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Continuar partida",
                    "No hay una partida guardada");
            return;
        }
        try {
            Partida recuperada = gestor.cargarPartida();
            cmbNivel.getSelectionModel().select(recuperada.getNivel());
            iniciarPartida(recuperada);
            lblMensaje.setText("Partida recuperada. Selecciona el primer bloque.");
        } catch (PersistenciaException e) {
            // Archivo inválido o dañado: se informa y el jugador puede iniciar una partida nueva
            mostrarAlerta(Alert.AlertType.ERROR, "Error al continuar",
                    e.getMensajeUsuario()
                            + "\nPuedes iniciar una nueva partida con «Nueva partida».");
            lblMensaje.setText("No se pudo recuperar la partida. Inicia una nueva.");
        }
    }

    // ---------- PARTE 10: alertas ----------

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}