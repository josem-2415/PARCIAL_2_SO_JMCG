# Simuladores de Administración de Memoria

Proyecto universitario de Sistemas Operativos. Contiene **dos simuladores
independientes**, cada uno con su propia ventana JavaFX:

1. **Traducción de Direcciones Virtuales a Físicas** (paginación de un nivel).
2. **Reemplazo de Páginas**: FIFO, LRU y OPT, con comparación entre los tres.

## Requisitos

- Java 21 (JDK).
- Maven 3.9+.
- Docker y Docker Compose (opcional, para ejecución en contenedor).
- Un servidor X11 (Linux nativo, o VcXsrv/XQuartz en Windows/macOS) si se
  ejecuta vía Docker, porque JavaFX necesita una pantalla gráfica.

## Ejecución local (sin Docker)

```bash
mvn clean javafx:run
```

O generar el JAR ejecutable y correrlo directamente:

```bash
mvn clean package
java -jar target/os-simulator.jar
```

> Si compila en Windows o macOS en lugar de Linux, cambie la propiedad
> `javafx.platform` en `pom.xml` de `linux` a `win` o `mac` respectivamente.

## Ejecución con Docker

En Linux, con un entorno gráfico activo:

```bash
xhost +local:docker
docker compose up --build
```

En Windows/macOS se requiere un servidor X11 externo (VcXsrv o XQuartz)
escuchando y la variable `DISPLAY` apuntando a la IP del host; ajuste
`docker-compose.yml` según su configuración de red.

> **¿Estás en Windows?** Sigue la guía paso a paso en [`WINDOWS.md`](WINDOWS.md),
> que incluye la instalación de VcXsrv y el archivo `docker-compose.windows.yml`
> ya preparado para esa configuración.

Para detener y eliminar el contenedor:

```bash
docker compose down
```

## Estructura del proyecto

```
src/main/java/co/edu/os/simulator/
  Main.java                     Punto de entrada JavaFX (arranca SceneManager)
  Launcher.java                 Punto de entrada real del JAR empaquetado
  model/translation/            Dominio del simulador de traducción
  model/replacement/            Dominio del simulador de reemplazo
  model/algorithm/               Algoritmos FIFO, LRU, OPT (Template Method)
  controller/                    Controladores MVC (lógica de negocio)
  view/                          Controladores FXML (fx:controller de cada pantalla)
    navigation/
      FxmlPath.java              Enum con la ruta, título y tamaño de cada FXML
      SceneManager.java          Cambia la escena del Stage principal según un FxmlPath
  util/                          Carga de archivos y validación
src/main/resources/
  fxml/                          Diseño de cada ventana en FXML
    MainView.fxml
    AddressTranslationView.fxml
    PageReplacementView.fxml
  styles/application.css         Hoja de estilos compartida
test-data/                       Archivos TXT de ejemplo
docker/                          Recursos auxiliares de Docker
REPORT.md                        Borrador del informe del proyecto
WINDOWS.md                       Guía paso a paso para Docker en Windows
```

### Navegación: `FxmlPath` + `SceneManager`

La aplicación usa **una sola ventana** (`Stage`); cambiar de pantalla
significa reemplazar la `Scene` que esa ventana muestra, no abrir
ventanas nuevas.

- **`FxmlPath`** (enum): es la única fuente de verdad sobre dónde vive
  cada `.fxml`, qué título debe llevar la ventana y qué tamaño debe
  tener la escena. Ningún otro archivo del proyecto escribe una ruta
  `"/fxml/..."` a mano — todos usan una constante como
  `FxmlPath.PAGE_REPLACEMENT`.
- **`SceneManager`** (singleton, un solo objeto por ejecución): recibe
  el `Stage` principal una vez en `Main.start(...)`, y expone
  `switchTo(FxmlPath)`, que carga ese FXML, arma una `Scene` del tamaño
  correcto, le aplica la hoja de estilos compartida y la pone en el
  `Stage`. También expone `getPrimaryStage()` para que los controladores
  puedan usarlo como ventana dueña de diálogos (`FileChooser`).
- Cada controlador de vista (`MainView`, `AddressTranslationView`,
  `PageReplacementView`) navega llamando a
  `SceneManager.getInstance().switchTo(FxmlPath.ALGO)` desde el método
  del botón correspondiente (`onAction` en el FXML), incluyendo un botón
  "← Menú Principal" en los dos simuladores para volver.

### Separación diseño/lógica (FXML)

Cada pantalla está partida en dos archivos con responsabilidades
distintas:

- **`.fxml`** (en `src/main/resources/fxml/`): describe *qué se ve* —
  controles, textos, disposición (`GridPane`, `VBox`, `HBox`), estilos,
  y declara su controlador con `fx:controller`. No contiene ninguna
  línea de lógica Java.
- **Clase Java correspondiente en `view/`**: describe *qué pasa* — lee
  los campos anotados con `@FXML`, valida, llama al controlador de
  negocio (`AddressTranslationController` / `PageReplacementController`)
  y actualiza la pantalla con el resultado. No construye ningún control
  manualmente ni carga su propio FXML (eso ya lo hace `SceneManager`).

La única excepción intencional es `PageReplacementView#buildResultTab`:
el contenido de cada pestaña de resultados (tabla + estadísticas) se
arma en Java porque depende de datos que solo existen después de
ejecutar una simulación (número de marcos, algoritmo elegido), así que
no se puede declarar de antemano en FXML.

## Formato de los archivos TXT de entrada

**Reemplazo de páginas** (línea 1: número de marcos, línea 2: cadena de
referencias separada por espacios):

```
3
7 0 1 2 0 3 0 4 2 3 0 3
```

**Traducción de direcciones** (pares clave=valor):

```
pageSize=1024
frames=8
pages=16
virtualAddress=12000
```

Ambos formatos se validan al cargarse; cualquier error (archivo vacío,
línea mal formada, valor no numérico, valor no positivo) se reporta con
un mensaje descriptivo en un diálogo de error.

## Casos de prueba incluidos (`test-data/`)

| Archivo | Descripción | Resultado esperado |
|---|---|---|
| `reemplazo_caso1_3marcos.txt` | 3 marcos, 12 referencias | FIFO: 10 fallos · LRU: 9 fallos · OPT: 7 fallos |
| `reemplazo_caso2_4marcos.txt` | Mismas referencias, 4 marcos | FIFO: 7 fallos · LRU: 6 fallos · OPT: 6 fallos |
| `reemplazo_caso3_2marcos.txt` | 2 marcos, referencias `1 2 1 2 1 2` | Los tres algoritmos: 2 fallos, 4 hits (caso trivial sin reemplazos) |
| `traduccion_caso1_fallo.txt` | Dirección virtual cae en página no cargada | Fallo de página (página 11, con 8 marcos disponibles) |
| `traduccion_caso2_valido.txt` | Página válida | Página 1 → Marco 2 → Dirección física 9096 |
| `traduccion_caso3_valido.txt` | Página válida, página pequeña | Página 1 → Marco 2 → Dirección física 556 |

Todos estos valores fueron verificados de forma independiente antes de
escribir el código (ver metodología en `REPORT.md`).
