package cr.ac.ucenfotec.ui;

import cr.ac.ucenfotec.bl.logica.Cuerpo;
import cr.ac.ucenfotec.tl.ColeccionControlador;

import java.util.Scanner;

// Elimina un cuerpo segun el id del registro
public class OpcionEliminarCuerpo extends Opcion {

    public OpcionEliminarCuerpo(ColeccionControlador controlador, Scanner scanner) {
        super("Eliminar cuerpo", controlador, scanner);
    }

    @Override
    public void ejecutar() {
        if (getControlador().getCuerpos().isEmpty()) {
            System.out.println("No hay cuerpos registrados.");
            return;
        }
        for (Cuerpo x : getControlador().getCuerpos()) {
            x.imprimirInformacion();
        }

        int id = leerEntero("Digite el id del cuerpo que desea eliminar: ");
        if (getControlador().eliminarCuerpo(id)) {
            System.out.println("Cuerpo con id " + id + " eliminado.");
        } else {
            System.out.println("No existe un cuerpo con id " + id + ".");
        }
    }
}
