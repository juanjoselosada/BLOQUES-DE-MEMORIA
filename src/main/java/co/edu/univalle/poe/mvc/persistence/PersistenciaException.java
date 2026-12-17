package co.edu.univalle.poe.mvc.persistence;

/*Una excepcion avisa que falló, guardar o cargar. Se llama la excepcion cuando
hagamos la deteccion de fallos. En el controlador se decide si se muestra en
pantalla o no, aca lo recogemos y se documentamos el tipo de error con mensaje
 para el usuario*/
public class PersistenciaException extends Exception {
    // Texto listo para usuario final
    private final String mensajeUsuario;

    // Error sencillo solo con mensaje para el usuario
    public PersistenciaException(String mensajeUsuario) {
        super(mensajeUsuario);
        this.mensajeUsuario = mensajeUsuario;
    }

    /* Error con detalle tecnico.(Caso sea un error de Java) muestra mensaje pero
    se puede revizar cual es el error tecnico por dentro (causa) */
    public PersistenciaException(String mensajeUsuario, Throwable causa) {
        super(mensajeUsuario, causa);
        this.mensajeUsuario = mensajeUsuario;
    }
    public String getMensajeUsuario() {
        return mensajeUsuario;
    }

} //Fin exception