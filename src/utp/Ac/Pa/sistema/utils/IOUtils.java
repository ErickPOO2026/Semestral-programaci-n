package utp.Ac.Pa.sistema.utils;

import java.util.Scanner;

public class IOUtils {
    private static Scanner scanner = new Scanner(System.in);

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
        System.out.println("3. Solicitar Préstamo");
        System.out.println("4. Registrar Devolución");
        System.out.println("5. Consultar Catálogo");
        System.out.println("6. Generar Reportes");
        System.out.println("7. Consultar Monto Pendiente");
        System.out.println("8. Salir");
        return readInt("Seleccione una opción (1-8): ");
    }
}
