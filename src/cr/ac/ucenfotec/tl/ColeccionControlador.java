package cr.ac.ucenfotec.tl;

import cr.ac.ucenfotec.bl.logica.Cuerpo;
import cr.ac.ucenfotec.bl.logica.Figura;
import cr.ac.ucenfotec.dl.daos.FormaDAO;

import java.util.ArrayList;

// Controlador del patron MVC: une el menu (vista) con la coleccion (modelo) y el DAO
public class ColeccionControlador {

    private Coleccion coleccion;
    private FormaDAO dao;

    public ColeccionControlador(Coleccion coleccion, FormaDAO dao) {
        this.coleccion = coleccion;
        this.dao = dao;

        // Al iniciar se cargan las formas que ya estaban guardadas
        for (Figura f : dao.obtenerFiguras()) {
            coleccion.agregarFigura(f);
        }
        for (Cuerpo c : dao.obtenerCuerpos()) {
            coleccion.agregarCuerpo(c);
        }
    }

    public void agregarFigura(Figura figura) {
        dao.guardarFigura(figura);
        coleccion.agregarFigura(figura);
    }

    public void agregarCuerpo(Cuerpo cuerpo) {
        dao.guardarCuerpo(cuerpo);
        coleccion.agregarCuerpo(cuerpo);
    }

    public Figura buscarFigura(int id) {
        return coleccion.buscarFigura(id);
    }

    public Cuerpo buscarCuerpo(int id) {
        return coleccion.buscarCuerpo(id);
    }

    // Cambia la figura con el id indicado por la nueva (la nueva conserva el mismo id)
    public boolean modificarFigura(int id, Figura nueva) {
        nueva.setId(id);
        boolean modificada = coleccion.reemplazarFigura(nueva);
        if (modificada) {
            dao.actualizarFigura(nueva);
        }
        return modificada;
    }

    // Cambia el cuerpo con el id indicado por el nuevo (el nuevo conserva el mismo id)
    public boolean modificarCuerpo(int id, Cuerpo nuevo) {
        nuevo.setId(id);
        boolean modificado = coleccion.reemplazarCuerpo(nuevo);
        if (modificado) {
            dao.actualizarCuerpo(nuevo);
        }
        return modificado;
    }

    // Elimina la figura con el id indicado de la coleccion y de los datos guardados
    public boolean eliminarFigura(int id) {
        boolean eliminada = coleccion.eliminarFigura(id);
        if (eliminada) {
            dao.eliminarFigura(id);
        }
        return eliminada;
    }

    // Elimina el cuerpo con el id indicado de la coleccion y de los datos guardados
    public boolean eliminarCuerpo(int id) {
        boolean eliminado = coleccion.eliminarCuerpo(id);
        if (eliminado) {
            dao.eliminarCuerpo(id);
        }
        return eliminado;
    }

    // Limpia la coleccion y los datos guardados para hacer una consulta nueva
    public void limpiar() {
        coleccion.limpiar();
        dao.borrarTodo();
    }

    public ArrayList<Figura> getFiguras() {
        return coleccion.getFiguras();
    }

    public ArrayList<Cuerpo> getCuerpos() {
        return coleccion.getCuerpos();
    }

    public double getAreaTotal() {
        return coleccion.calcularAreaTotal();
    }

    public double getPerimetroTotal() {
        return coleccion.calcularPerimetroTotal();
    }

    public double getVolumenTotal() {
        return coleccion.calcularVolumenTotal();
    }
}
