import java.util.Scanner;

public class comparador {

    public static void main(String[] args) {

        // muestro el titulo del programa
        System.out.println("=== COMPARADOR DE SERVICIOS HTTP ===");

        try (Scanner teclado = new Scanner(System.in)) {

            // solicito la primera url
            System.out.print("Introduce la primera URL: ");
            String url1 = teclado.nextLine().trim();

            // solicito la segunda url
            System.out.print("Introduce la segunda URL: ");
            String url2 = teclado.nextLine().trim();

            // compruebo que ninguna url este vacia
            if (url1.isEmpty() || url2.isEmpty()) {
                System.out.println("Las URLs no pueden estar vacias");
                return;
            }

            // compruebo que las urls sean distintas
            if (url1.equals(url2)) {
                System.out.println("Debes introducir dos URLs distintas");
                return;
            }

            // muestro las urls que voy a comparar
            System.out.println("\nURLs seleccionadas:");
            System.out.println("Primera web: " + url1);
            System.out.println("Segunda web: " + url2);
        }
    }
}