package cr.ac.ucenfotec.dl.daos;

import cr.ac.ucenfotec.bl.logica.Cuerpo;
import cr.ac.ucenfotec.bl.logica.Figura;

import java.util.ArrayList;

// Patron DAO: metodos para guardar y leer las formas
public interface FormaDAO {

    void guardarFigura(Figura figura);

    void guardarCuerpo(Cuerpo cuerpo);

    ArrayList<Figura> obtenerFiguras();

    ArrayList<Cuerpo> obtenerCuerpos();

    // Actualizan el registro que tiene el mismo id que la forma recibida
    void actualizarFigura(Figura figura);

    void actualizarCuerpo(Cuerpo cuerpo);

    // Eliminan un registro por su id. Devuelven true si se encontro y se elimino
    boolean eliminarFigura(int id);

    boolean eliminarCuerpo(int id);

    void borrarTodo();
}
