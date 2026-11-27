package cr.ac.ucenfotec.ui;

import cr.ac.ucenfotec.tl.ColeccionControlador;

import java.util.Scanner;

public class OpcionSalir extends Opcion {

    public OpcionSalir(ColeccionControlador controlador, Scanner scanner) {
        super("Salir", controlador, scanner);
    }

    @Override
    public void ejecutar() {
        System.out.println("Gracias por usar el programa. Adios!");
    }

    @Override
    public boolean esSalir() {
        return true;
    }
}
