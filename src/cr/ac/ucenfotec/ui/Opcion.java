package cr.ac.ucenfotec.ui;

import cr.ac.ucenfotec.bl.logica.*;
import cr.ac.ucenfotec.tl.ColeccionControlador;

import java.util.Scanner;

// Clase padre de todas las opciones del menu
// Cada opcion hija sobreescribe el metodo ejecutar() (ligado dinamico)
public abstract class Opcion {

    private String descripcion;
    private ColeccionControlador controlador;
    private Scanner scanner;

    public Opcion(String descripcion, ColeccionControlador controlador, Scanner scanner) {
        this.descripcion = descripcion;
        this.controlador = controlador;
        this.scanner = scanner;
    }

    public abstract void ejecutar();

    // Solo la opcion Salir devuelve true
    public boolean esSalir() {
        return false;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    protected ColeccionControlador getControlador() {
        return controlador;
    }

    protected Scanner getScanner() {
        return scanner;
    }

    // Pide un numero decimal y lo vuelve a pedir si el usuario escribe algo mal
    protected double leerNumero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String texto = scanner.nextLine();
            try {
                return Double.parseDouble(texto.replace(",", "."));
            } catch (NumberFormatException e) {
                System.out.println("Debe escribir un numero.");
            }
        }
    }

    // Pide un numero entero y lo vuelve a pedir si el usuario escribe algo mal
    protected int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String texto = scanner.nextLine();
            try {
                return Integer.parseInt(texto.trim());
            } catch (NumberFormatException e) {
                System.out.println("Debe escribir un numero entero.");
            }
        }
    }

    // Pide un numero entero entre min y max
    protected int leerOpcion(String mensaje, int min, int max) {
        while (true) {
            System.out.print(mensaje);
            String texto = scanner.nextLine();
            try {
                int n = Integer.parseInt(texto.trim());
                if (n >= min && n <= max) {
                    return n;
                }
            } catch (NumberFormatException e) {
                // no se hace nada, se vuelve a pedir
            }
            System.out.println("Opcion invalida, escriba un numero entre " + min + " y " + max);
        }
    }

    // Pide el tipo de figura y sus medidas, y devuelve la figura creada
    protected Figura leerFigura() {
        System.out.println("1. Circulo");
        System.out.println("2. Rectangulo");
        System.out.println("3. Cuadrado");
        System.out.println("4. Rombo");
        System.out.println("5. Triangulo");
        int tipo = leerOpcion("Elija la figura: ", 1, 5);

        Figura figura = null;
        if (tipo == 1) {
            double radio = leerNumero("Radio: ");
            figura = new Circulo(radio);
        } else if (tipo == 2) {
            double base = leerNumero("Base: ");
            double altura = leerNumero("Altura: ");
            figura = new Rectangulo(base, altura);
        } else if (tipo == 3) {
            double lado = leerNumero("Lado: ");
            figura = new Cuadrado(lado);
        } else if (tipo == 4) {
            double diagonalMayor = leerNumero("Diagonal mayor: ");
            double diagonalMenor = leerNumero("Diagonal menor: ");
            figura = new Rombo(diagonalMayor, diagonalMenor);
        } else if (tipo == 5) {
            double a = leerNumero("Lado A: ");
            double b = leerNumero("Lado B: ");
            double c = leerNumero("Lado C: ");
            // El tipo de triangulo se decide segun los lados
            figura = Triangulo.crearTriangulo(a, b, c);
        }
        return figura;
    }

    // Pide el tipo de cuerpo y sus medidas, y devuelve el cuerpo creado
    protected Cuerpo leerCuerpo() {
        System.out.println("1. Cubo");
        System.out.println("2. Cilindro");
        System.out.println("3. Tetraedro");
        System.out.println("4. Esfera");
        int tipo = leerOpcion("Elija el cuerpo: ", 1, 4);

        Cuerpo cuerpo = null;
        if (tipo == 1) {
            double arista = leerNumero("Arista: ");
            cuerpo = new Cubo(new Cuadrado(arista));
        } else if (tipo == 2) {
            double radio = leerNumero("Radio de la base: ");
            double altura = leerNumero("Altura: ");
            cuerpo = new Cilindro(new Circulo(radio), altura);
        } else if (tipo == 3) {
            double arista = leerNumero("Arista: ");
            cuerpo = new Tetraedro(new Equilatero(arista));
        } else if (tipo == 4) {
            double radio = leerNumero("Radio: ");
            cuerpo = new Esfera(radio);
        }
        return cuerpo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Opcion opcion = (Opcion) o;
        return descripcion.equals(opcion.descripcion);
    }

    @Override
    public int hashCode() {
        return descripcion.hashCode();
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
