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

            // creo un unico cliente http para todas las peticiones
            HttpClient cliente = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(3))
                    .followRedirects(HttpClient.Redirect.NORMAL)
                    .build();

            // realizo una peticion a cada web
            realizarPeticion(cliente, url1);
            realizarPeticion(cliente, url2);
        }
    }

    public static void realizarPeticion(HttpClient cliente, String url) {

        try {

            // construyo la peticion get
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();

            // guardo el instante inicial
            long inicio = System.nanoTime();

            // envio la peticion y espero la respuesta
            HttpResponse<String> respuesta = cliente.send(peticion,
                    HttpResponse.BodyHandlers.ofString());

            // guardo el instante final
            long fin = System.nanoTime();

            // calculo el tiempo transcurrido en milisegundos
            long tiempo = (fin - inicio) / 1_000_000;

            // obtengo el numero de caracteres del cuerpo
            int tamano = respuesta.body().length();

            // muestro los resultados de la peticion
            System.out.println("\nWeb: " + url);
            System.out.println("Codigo de estado: " + respuesta.statusCode());
            System.out.println("Tiempo de respuesta: " + tiempo + " ms");
            System.out.println("Numero de caracteres: " + tamano);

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
    }
}