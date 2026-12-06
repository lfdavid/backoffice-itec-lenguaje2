package ar.edu.itec.view;

import java.util.Scanner;

public final class ConsoleInput {

    private static final Scanner SCANNER = new Scanner(System.in);

    private ConsoleInput() {
    }

    /** Muestra el mensaje y devuelve la linea leida del teclado. */
    public static String readLine(String message) {
        System.out.print(message);
        return SCANNER.nextLine();
    }

    /** Limpia la pantalla visible y el historial de scrollback (ANSI, terminales Linux). */
    public static void clearScreen() {
        System.out.print("\033[H\033[2J\033[3J");
        System.out.flush();
    }

    /** Pausa para que el usuario pueda leer el mensaje antes de recargar el menú. */
    public static void pause() {
        readLine("Presione Enter para continuar...");
    }
}
