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

    void borrarTodo();
}
