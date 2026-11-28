package cr.ac.ucenfotec.dl.daos;

import cr.ac.ucenfotec.bl.logica.Cuerpo;
import cr.ac.ucenfotec.bl.logica.Figura;

import java.util.ArrayList;

// DAO que guarda los datos en memoria (se usa si no hay conexion a MySQL)
public class FormaDAOMemoria implements FormaDAO {

    private ArrayList<Figura> figuras = new ArrayList<>();
    private ArrayList<Cuerpo> cuerpos = new ArrayList<>();
    private int siguienteIdFigura = 1;
    private int siguienteIdCuerpo = 1;

    @Override
    public void guardarFigura(Figura figura) {
        figura.setId(siguienteIdFigura++);
        figuras.add(figura);
    }

    @Override
    public void guardarCuerpo(Cuerpo cuerpo) {
        cuerpo.setId(siguienteIdCuerpo++);
        cuerpos.add(cuerpo);
    }

    @Override
    public ArrayList<Figura> obtenerFiguras() {
        return new ArrayList<>(figuras);
    }

    @Override
    public ArrayList<Cuerpo> obtenerCuerpos() {
        return new ArrayList<>(cuerpos);
    }

    @Override
    public void actualizarFigura(Figura figura) {
        for (int i = 0; i < figuras.size(); i++) {
            if (figuras.get(i).getId() == figura.getId()) {
                figuras.set(i, figura);
            }
        }
    }

    @Override
    public void actualizarCuerpo(Cuerpo cuerpo) {
        for (int i = 0; i < cuerpos.size(); i++) {
            if (cuerpos.get(i).getId() == cuerpo.getId()) {
                cuerpos.set(i, cuerpo);
            }
        }
    }

    @Override
    public boolean eliminarFigura(int id) {
        return figuras.removeIf(f -> f.getId() == id);
    }

    @Override
    public boolean eliminarCuerpo(int id) {
        return cuerpos.removeIf(c -> c.getId() == id);
    }

    @Override
    public void borrarTodo() {
        figuras.clear();
        cuerpos.clear();
    }
}
