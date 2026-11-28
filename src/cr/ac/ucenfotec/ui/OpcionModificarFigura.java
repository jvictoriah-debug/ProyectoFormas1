package cr.ac.ucenfotec.ui;

import cr.ac.ucenfotec.bl.logica.Figura;
import cr.ac.ucenfotec.tl.ColeccionControlador;

import java.util.Scanner;

// Modifica una figura segun el id del registro: se piden de nuevo el tipo y las medidas
public class OpcionModificarFigura extends Opcion {

    public OpcionModificarFigura(ColeccionControlador controlador, Scanner scanner) {
        super("Modificar figura", controlador, scanner);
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

        int id = leerEntero("Digite el id de la figura que desea modificar: ");
        Figura actual = getControlador().buscarFigura(id);
        if (actual == null) {
            System.out.println("No existe una figura con id " + id + ".");
            return;
        }

        System.out.println("Datos actuales: " + actual);
        System.out.println("Digite los nuevos datos:");
        Figura nueva = leerFigura();
        getControlador().modificarFigura(id, nueva);
        System.out.println("Figura con id " + id + " modificada: " + nueva);
    }
}
