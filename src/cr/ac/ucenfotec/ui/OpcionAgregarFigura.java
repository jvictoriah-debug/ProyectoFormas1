package cr.ac.ucenfotec.ui;

import cr.ac.ucenfotec.bl.logica.Figura;
import cr.ac.ucenfotec.tl.ColeccionControlador;

import java.util.Scanner;

public class OpcionAgregarFigura extends Opcion {

    public OpcionAgregarFigura(ColeccionControlador controlador, Scanner scanner) {
        super("Agregar figura", controlador, scanner);
    }

    @Override
    public void ejecutar() {
        Figura figura = leerFigura();
        getControlador().agregarFigura(figura);
        System.out.println("Se agrego: " + figura);
    }
}
