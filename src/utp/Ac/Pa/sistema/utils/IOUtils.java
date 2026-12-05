package utp.Ac.Pa.sistema.utils;

import java.util.Scanner;

public class IOUtils {
    private static final Scanner scanner = new Scanner(System.in);

    // Clase de utilidades: no se deben crear instancias.
    private IOUtils() {
    }

    public static String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("[!] Entrada invalida. Por favor ingrese un numero entero.");
            }
        }
    }

    public static void printHeader(String title) {
        System.out.println("\n==================================================");
        System.out.println(" " + title.toUpperCase());
        System.out.println("==================================================");
    }

    public static int showMenu() {
        System.out.println("\n--- MENU PRINCIPAL ---");
        System.out.println("1. Registrar Libro");
        System.out.println("2. Registrar Usuario");
        System.out.println("3. Solicitar Prestamo");
        System.out.println("4. Registrar Devolucion");
        System.out.println("5. Consultar Catalogo");
        System.out.println("6. Generar Reportes");
        System.out.println("7. Consultar Monto Pendiente");
        System.out.println("8. Salir");
        return readInt("Seleccione una opcion (1-8): ");
    }
}
