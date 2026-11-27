package cr.ac.ucenfotec.ui;

import cr.ac.ucenfotec.tl.ColeccionControlador;

import java.util.Scanner;

public class OpcionVolumenTotal extends Opcion {

    public OpcionVolumenTotal(ColeccionControlador controlador, Scanner scanner) {
        super("Calcular volumen total", controlador, scanner);
    }

    @Override
    public void ejecutar() {
        System.out.println("Volumen total: " + String.format("%.2f", getControlador().getVolumenTotal()));
    }
}
