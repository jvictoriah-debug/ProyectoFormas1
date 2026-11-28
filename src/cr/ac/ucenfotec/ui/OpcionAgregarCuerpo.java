package cr.ac.ucenfotec.ui;

import cr.ac.ucenfotec.bl.logica.Cuerpo;
import cr.ac.ucenfotec.tl.ColeccionControlador;

import java.util.Scanner;

public class OpcionAgregarCuerpo extends Opcion {

    public OpcionAgregarCuerpo(ColeccionControlador controlador, Scanner scanner) {
        super("Agregar cuerpo", controlador, scanner);
    }

    @Override
    public void ejecutar() {
        Cuerpo cuerpo = leerCuerpo();
        getControlador().agregarCuerpo(cuerpo);
        System.out.println("Se agrego: " + cuerpo);
    }
}
