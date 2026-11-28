package cr.ac.ucenfotec.ui;

import cr.ac.ucenfotec.bl.logica.Figura;
import cr.ac.ucenfotec.tl.ColeccionControlador;

import java.util.Scanner;

// Elimina una figura segun el id del registro
public class OpcionEliminarFigura extends Opcion {

    public OpcionEliminarFigura(ColeccionControlador controlador, Scanner scanner) {
        super("Eliminar figura", controlador, scanner);
    }

    @Override
    public void ejecutar() {
        if (getControlador().getFiguras().isEmpty()) {
            System.out.println("No hay figuras registradas.");
            return;
        }
        for (Figura x : getControlador().getFiguras()) {
            x.imprimirInformacion();
        }

        int id = leerEntero("Digite el id de la figura que desea eliminar: ");
        if (getControlador().eliminarFigura(id)) {
            System.out.println("Figura con id " + id + " eliminada.");
        } else {
            System.out.println("No existe una figura con id " + id + ".");
        }
    }
}
