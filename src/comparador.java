import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.Scanner;

public class comparador {

    public static void main(String[] args) {

        // muestro el titulo del programa
        System.out.println("=== COMPARADOR DE SERVICIOS HTTP ===");

        try (Scanner teclado = new Scanner(System.in)) {

            // solicito la primera url
            System.out.print("Introduce la primera URL: ");

            if (!teclado.hasNextLine()) {
                return;
            }

            String url1 = teclado.nextLine().trim();

            // solicito la segunda url
            System.out.print("Introduce la segunda URL: ");

            if (!teclado.hasNextLine()) {
                return;
            }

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

            // creo un unico cliente http para todas las peticiones
            HttpClient cliente = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(3))
                    .followRedirects(HttpClient.Redirect.NORMAL)
                    .build();

            // guardo los resultados de cada web
            double[] resultado1 = realizarPeticiones(cliente, url1);
            double[] resultado2 = realizarPeticiones(cliente, url2);

            System.out.println("\n=== COMPARACION FINAL ===");

            // compruebo si ninguna web esta disponible
            if (resultado1 == null && resultado2 == null) {
                System.out.println("Ninguna de las dos webs esta disponible");
                return;
            }

            // compruebo si la primera web no esta disponible
            if (resultado1 == null) {
                System.out.println("Web no disponible: " + url1);
                System.out.println("Web disponible: " + url2);
                System.out.println("No se pueden comparar ambas webs");
                return;
            }

            // compruebo si la segunda web no esta disponible
            if (resultado2 == null) {
                System.out.println("Web no disponible: " + url2);
                System.out.println("Web disponible: " + url1);
                System.out.println("No se pueden comparar ambas webs");
                return;
            }

            // comparo los tiempos medios de respuesta
            if (resultado1[0] < resultado2[0]) {
                System.out.printf("La web mas rapida es: %s con %.2f ms%n",
                        url1, resultado1[0]);

            } else if (resultado2[0] < resultado1[0]) {
                System.out.printf("La web mas rapida es: %s con %.2f ms%n",
                        url2, resultado2[0]);

            } else {
                System.out.println("Ambas webs tienen el mismo tiempo medio");
            }

            // comparo el numero de caracteres
            if (resultado1[1] > resultado2[1]) {
                System.out.println("La web con mas contenido es: " + url1
                        + " con " + (int) resultado1[1] + " caracteres");

            } else if (resultado2[1] > resultado1[1]) {
                System.out.println("La web con mas contenido es: " + url2
                        + " con " + (int) resultado2[1] + " caracteres");

            } else {
                System.out.println("Ambas webs tienen la misma cantidad de contenido");
            }
        }
    }

    public static double[] realizarPeticiones(HttpClient cliente, String url) {

        // inicializo las variables
        long tiempoTotal = 0;
        int tamano = 0;

        System.out.println("\nWeb: " + url);

        try {

            // construyo la peticion get
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();

            // realizo tres peticiones a la web
            for (int i = 1; i <= 3; i++) {

                // guardo el instante inicial
                long inicio = System.nanoTime();

                // envio la peticion y espero la respuesta
                HttpResponse<String> respuesta = cliente.send(peticion,
                        HttpResponse.BodyHandlers.ofString());

                // guardo el instante final
                long fin = System.nanoTime();

                // calculo el tiempo transcurrido en milisegundos
                long tiempo = (fin - inicio) / 1_000_000;

                // muestro los resultados de cada peticion
                System.out.println("Peticion " + i + ": " + tiempo + " ms");
                System.out.println("Codigo de estado: " + respuesta.statusCode());

                // compruebo que la respuesta sea correcta
                if (respuesta.statusCode() < 200 || respuesta.statusCode() >= 300) {
                    System.out.println("La web no ha devuelto una respuesta correcta");
                    return null;
                }

                // acumulo el tiempo de cada peticion
                tiempoTotal += tiempo;

                // obtengo el numero de caracteres del cuerpo
                tamano = respuesta.body().length();
            }

            // calculo el tiempo medio de las tres peticiones
            double tiempoMedio = tiempoTotal / 3.0;

            // muestro los resultados de la web
            System.out.printf("Tiempo medio: %.2f ms%n", tiempoMedio);
            System.out.println("Numero de caracteres: " + tamano);

            // devuelvo el tiempo medio y el numero de caracteres
            return new double[]{tiempoMedio, tamano};

        } catch (IllegalArgumentException e) {
            System.out.println("URL incorrecta: " + url);

        } catch (HttpTimeoutException e) {
            System.out.println("El servidor tarda demasiado: " + url);

        } catch (IOException e) {
            System.out.println("Error de red en: " + url);

        } catch (InterruptedException e) {
            System.out.println("Peticion interrumpida: " + url);
            Thread.currentThread().interrupt();
        }

        // devuelvo null si se produce algun error
        return null;
    }
}