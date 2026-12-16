package co.edu.univalle.poe.mvc.model;

/*Dependiendo del nivel de dificultad cambian la cantidad de filas y columnas*/
public enum NivelDificultad {
    FACIL(2, 4),
    INTERMEDIO(4, 4),
    AVANZADO(4, 6);

    private final int filas;
    private final int columnas;

    NivelDificultad(int filas, int columnas) {
        this.filas = filas;
        this.columnas = columnas;
    }


    public int getFilas() { return filas; }
    public int getColumnas() { return columnas; }
    public int getTotalParejas() { return (filas * columnas) / 2; }

}
