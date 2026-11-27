package cr.ac.ucenfotec.ui;

import cr.ac.ucenfotec.tl.ColeccionControlador;

import java.util.Scanner;

public class OpcionPerimetroTotal extends Opcion {

    public OpcionPerimetroTotal(ColeccionControlador controlador, Scanner scanner) {
        super("Calcular perimetro total", controlador, scanner);
    }

    @Override
    public void ejecutar() {
        System.out.println("Perimetro total: " + String.format("%.2f", getControlador().getPerimetroTotal()));
    }
}
