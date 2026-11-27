import cr.ac.ucenfotec.tl.Coleccion;
import cr.ac.ucenfotec.tl.ColeccionControlador;
import cr.ac.ucenfotec.dl.daos.FormaDAO;
import cr.ac.ucenfotec.dl.daos.FormaDAOMemoria;
import cr.ac.ucenfotec.dl.daos.FormaDAOMySQL;
import cr.ac.ucenfotec.ui.Menu;

public class Main {

    //Como la rutina menuPrincipal() de la clase Menu es una rutina estatica,
    //se puede invocar directamente desde ella, sin necesidad de que haya un objeto
    //como intermediario

    public static void main(String[] args) {
        // Datos de la base de datos MySQL (cambiar usuario y clave segun su equipo)
        String url = "jdbc:mysql://localhost:3306/proyecto_formas1?createDatabaseIfNotExist=true";
        String usuario = "root";
        String clave = "Jaime2047330";

        FormaDAO dao;
        FormaDAOMySQL daoMySQL = new FormaDAOMySQL(url, usuario, clave);

        // Si se puede conectar a MySQL se usa la base de datos, si no se usa memoria
        if (daoMySQL.conectar()) {
            System.out.println("Conectado a MySQL.");
            dao = daoMySQL;
        } else {
            System.out.println("Se usara la memoria para guardar los datos.");
            dao = new FormaDAOMemoria();
        }

        Coleccion coleccion = new Coleccion();
        ColeccionControlador controlador = new ColeccionControlador(coleccion, dao);
        Menu menu = new Menu(controlador);
        menu.mostrar();
    }
}
