package co.edu.univalle.poe.mvc.persistence;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.IOException;
import java.io.ObjectOutputStream; //escribe objetos Java en binario
import java.nio.file.Files;
import java.io.ObjectInputStream; //lee objetos Java guardados en binario

import co.edu.univalle.poe.mvc.model.Partida;

/*GestorPersistencia es el encargado de guardar y cargar la partida
 en un archivo (como partida.dat).*/
public class GestorPersistencia {

    // Ruta del archivo donde vive la partida guardada
    private final Path RUTA_ARCHIVO;

    public GestorPersistencia(String ruta) {
        this.RUTA_ARCHIVO = Paths.get(ruta);
    }

    // true si ya hay un archivo para Continuar
    public boolean existeArchivoGuardado() {
        return java.nio.file.Files.exists(RUTA_ARCHIVO);
    }

    // Escribe la partida; sobrescribe el archivo anterior
    public void guardarPartida(Partida partida) throws PersistenciaException {
        if (partida == null) {
            throw new PersistenciaException("No hay partida para guardar");
        }
        // Solo se guarda entre turnos (tablero listo)
        if (!partida.puedeGuardar()) {
            throw new PersistenciaException("No se puede guardar ahora; espera a terminar el turno");
        }
        // abre el archivo y lo cierra solo al terminar
        try (ObjectOutputStream out = new ObjectOutputStream(
                Files.newOutputStream(RUTA_ARCHIVO))) {
            out.writeObject(partida);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar la partida", e);//Fallo de disco/ruta: mensaje amable, causa técnica
        }
    }

    // Lee la partida guardada; si falla, limpia el archivo corrupto
    public Partida cargarPartida() throws PersistenciaException {
        if (!existeArchivoGuardado()) {
            throw new PersistenciaException("No hay una partida guardada");
        }

        try (ObjectInputStream in = new ObjectInputStream(
                Files.newInputStream(RUTA_ARCHIVO))) {
            Object leido = in.readObject();

            /*Preguta si el archivo es una Partida, si es otro tipo de dato, no sirve*/
            if (!(leido instanceof Partida)) {
                eliminarArchivoCorrupto();
                throw new PersistenciaException("El archivo guardado no es una partida válida");
            }
            /*Cuando esta seguro que es una partida verifica que el archivo este completo y sea coherente
            sino se borra el archivo y se avisa*/
            Partida partida = (Partida) leido;
            if (!partida.validarIntegridad()) {
                eliminarArchivoCorrupto();
                throw new PersistenciaException("La partida guardada está dañada");
            }

            sanitizarAntesDeCargar(partida);
            return partida;
        } catch (PersistenciaException e) {
            // Error que ya lanzamos arriba (tipo inválido / partida dañada):
            // lo reenviamos sin cambiar el mensaje
            throw e;
        } catch (IOException | ClassNotFoundException e) {
            // Fallo al leer el archivo o al encontrar la clase:
            // no llegamos a los if; borramos y avisamos
            eliminarArchivoCorrupto();
            throw new PersistenciaException("No se pudo cargar la partida", e);
        }
    }
    // Deja la partida lista para mostrar tras cargar
    private void sanitizarAntesDeCargar(Partida partida) {
    }

    public void eliminarArchivoCorrupto() {
        try {
            Files.deleteIfExists(RUTA_ARCHIVO);
        } catch (IOException e) {
            // Si no se puede borrar, no detenemos al jugador; el error de carga ya se avisó
        }
    }

} //Fin clase



