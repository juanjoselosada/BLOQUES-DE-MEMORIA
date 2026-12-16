package co.edu.univalle.poe.mvc.model;

public enum ResultadoTurno {
    IGNORADO,       // clic inválido o en pausa
    PRIMER_BLOQUE,  // primer volteo válido
    PAREJA_HALLADA, // los dos coinciden
    NO_COINCIDE,    // hay que pausar 1 s
    PARTIDA_GANADA  // última pareja
}
