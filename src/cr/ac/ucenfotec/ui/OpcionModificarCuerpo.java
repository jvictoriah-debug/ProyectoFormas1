package cr.ac.ucenfotec.ui;

import cr.ac.ucenfotec.bl.logica.Cuerpo;
import cr.ac.ucenfotec.tl.ColeccionControlador;

import java.util.Scanner;

// Modifica un cuerpo segun el id del registro: se piden de nuevo el tipo y las medidas
public class OpcionModificarCuerpo extends Opcion {

    public OpcionModificarCuerpo(ColeccionControlador controlador, Scanner scanner) {
        super("Modificar cuerpo", controlador, scanner);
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

        int id = leerEntero("Digite el id del cuerpo que desea modificar: ");
        Cuerpo actual = getControlador().buscarCuerpo(id);
        if (actual == null) {
            System.out.println("No existe un cuerpo con id " + id + ".");
            return;
        }

        System.out.println("Datos actuales: " + actual);
        System.out.println("Digite los nuevos datos:");
        Cuerpo nuevo = leerCuerpo();
        getControlador().modificarCuerpo(id, nuevo);
        System.out.println("Cuerpo con id " + id + " modificado: " + nuevo);
    }
}
