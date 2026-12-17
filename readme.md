# Tarea 32 - Comparador de servicios
Franco Naraza

## 1. Descripción

En esta tarea he desarrollado un programa en Java que permite comparar dos servicios web mediante peticiones HTTP.

El programa solicita dos URLs distintas y realiza tres peticiones GET a cada una de ellas. A partir de estas peticiones calcula el tiempo medio de respuesta y obtiene el número de caracteres del contenido recibido.

Finalmente, muestra qué web ha sido más rápida y cuál tiene una mayor cantidad de contenido.

También he implementado un control de excepciones para gestionar los casos en los que alguna de las webs no esté disponible.

## 2. Tecnologías utilizadas

- Java.
- IntelliJ.
- HttpClient.

Para desarrollar esta tarea he utilizado como referencia las diapositivas 16, 17 y 19 proporcionadas en clase.

## 3. Funcionamiento del programa

El funcionamiento del programa es el siguiente:

1. Solicito dos URLs mediante `Scanner`.
2. Compruebo que las URLs no estén vacías y sean distintas.
3. Creo un único objeto `HttpClient` para todas las peticiones.
4. Establezco los tiempos límite de conexión y petición.
5. Realizo tres peticiones GET a cada web mediante un bucle `for`.
6. Mido el tiempo de cada petición mediante `System.nanoTime()`.
7. Calculo el tiempo medio de respuesta de cada web.
8. Obtengo el número de caracteres del cuerpo de la última respuesta.
9. Comparo los resultados de ambas webs.
10. Muestro qué web es más rápida y cuál tiene más contenido.

## 4. Medición del tiempo de respuesta

Para medir el tiempo de respuesta utilizo `System.nanoTime()` antes y después de enviar cada petición.

```java
long inicio = System.nanoTime();

HttpResponse<String> respuesta = cliente.send(peticion,
        HttpResponse.BodyHandlers.ofString());

long fin = System.nanoTime();
```

Como el tiempo obtenido está expresado en nanosegundos, divido la diferencia entre un millón para convertirlo a milisegundos.

```java
long tiempo = (fin - inicio) / 1_000_000;
```

Después acumulo los tiempos de las tres peticiones y calculo su media.

```java
double tiempoMedio = tiempoTotal / 3.0;
```

Realizo tres peticiones porque el tiempo de respuesta puede variar entre una petición y otra. La primera petición puede tardar más debido a la resolución DNS y al establecimiento de la conexión.

## 5. Comparación de resultados

Para almacenar los resultados de cada web utilizo un array de tipo `double` con dos posiciones:

| Posición | Contenido |
|---|---|
| `0` | Tiempo medio de respuesta en milisegundos. |
| `1` | Número de caracteres del cuerpo de la última respuesta. |

Mediante estructuras condicionales comparo los valores de ambos arrays para determinar qué web tiene un menor tiempo medio de respuesta y cuál tiene una mayor cantidad de contenido.

También contemplo la posibilidad de que ambas webs obtengan el mismo resultado.

## 6. Configuración del cliente HTTP

Utilizo un único objeto `HttpClient` para realizar todas las peticiones.

```java
HttpClient cliente = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(3))
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build();
```

La configuración utilizada es la siguiente:

| Configuración | Valor |
|---|---|
| Tiempo límite de conexión | 3 segundos |
| Tiempo límite de cada petición | 5 segundos |
| Método HTTP | GET |
| Seguimiento de redirecciones | NORMAL |
| Peticiones por web | 3 |
| Clientes HTTP utilizados | 1 |

## 7. Control de excepciones

He utilizado bloques `try-catch` para controlar los posibles errores durante la ejecución.

| Excepción | Situación |
|---|---|
| `IllegalArgumentException` | La URL introducida no es válida. |
| `HttpTimeoutException` | Se supera el tiempo límite establecido. |
| `IOException` | Se produce un error de conexión o comunicación. |
| `InterruptedException` | Se interrumpe la petición. |

También compruebo que los códigos de estado HTTP pertenezcan al rango 200-299.

Si alguna de las peticiones falla, descarto los resultados de esa web para evitar realizar comparaciones con mediciones incompletas.

Si solamente funciona una de las webs, muestro sus resultados e informo de que no es posible realizar la comparación.

Si ninguna de las dos funciona, muestro un mensaje indicando que ambas webs no están disponibles.


## 8. Compilación y ejecución

Para ejecutar el programa desde IntelliJ IDEA, abro el archivo `comparador.java` y ejecuto su método `main`.

También se puede compilar y ejecutar desde una terminal situada en la raíz del proyecto:

```bash
javac -encoding UTF-8 -d out src/comparador.java
java -cp out comparador
```

Es necesario disponer de Java 11 o una versión posterior para utilizar `HttpClient`.

## 9. Pruebas de funcionamiento

### 9.1. Comparación de dos webs funcionales

**Primera URL:** `https://www.minecraft.com`

**Segunda URL:** `https://www.f1.com`

En esta prueba compruebo que el programa realiza tres peticiones a cada web, calcula sus tiempos medios, obtiene el tamaño del contenido y muestra la comparación final.

![Comparación de dos webs funcionales](capturas/01.png)

### 9.2. Comparación con una web no disponible

**Primera URL:** `https://www.minecraft.com`

**Segunda URL:** `https://noexiste.invalid`

En esta prueba compruebo que el programa controla el error de conexión de la segunda web, muestra los resultados de la web disponible e informa de que no es posible comparar ambas.

![Web no disponible](capturas/02.png)

Los tiempos de respuesta y el número de caracteres pueden variar entre ejecuciones dependiendo de la conexión y del contenido devuelto por los servidores.


## 10. Conclusión

Con esta tarea he practicado el uso de `HttpClient` para realizar varias peticiones HTTP utilizando un mismo cliente.

También he aprendido a medir los tiempos de respuesta mediante `System.nanoTime()`, calcular tiempos medios, comparar el contenido recibido y controlar los errores que pueden producirse durante la comunicación con diferentes servicios web.

## 12. Declaración de uso de IA

He utilizado Claude como herramienta de apoyo para desarrollar el código, organizar el trabajo en commits, comprender el funcionamiento de los métodos utilizados y preparar la documentación, (La he usado más al final, para la parte del control de excepciones).

Prompt:
> Ayudame a controlar las excepciones de mi comparador, si una url está mal escrita, el servidor tarda demasiado en responder o se produce un error de conexión, quiero que se muestre un mensaje por consola sin que el programa termine con una traza de error. 
> 
> Además, si una de las webs falla, quiero que el programa siga consultando la otra y muestre sus resultados, indicando que no es posible realizar la comparación. También quiero controlar el caso en el que ninguna de las dos webs esté disponible.

