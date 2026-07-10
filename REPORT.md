# Informe: Simuladores de Administración de Memoria

## 1. Introducción

La administración de memoria es uno de los servicios centrales de un
sistema operativo: decide cómo se traduce el espacio de direcciones
lógico de un proceso al espacio físico real, y qué hacer cuando la
memoria física es insuficiente para mantener todas las páginas
necesarias. Este proyecto implementa dos simuladores complementarios que
permiten observar ambos mecanismos de forma interactiva: la traducción
de direcciones mediante paginación de un nivel, y el reemplazo de
páginas cuando ocurre un fallo con la memoria física llena.

## 2. Objetivos

- Implementar un simulador de traducción de direcciones virtuales a
  físicas mediante paginación de un nivel, mostrando cada paso del
  proceso (división de la dirección, número de página, offset, consulta
  en la tabla de páginas, marco obtenido, dirección física resultante).
- Implementar un simulador de reemplazo de páginas con los algoritmos
  FIFO, LRU y OPT, permitiendo comparar su comportamiento sobre la misma
  cadena de referencias.
- Aplicar una arquitectura MVC con separación estricta de
  responsabilidades, principios SOLID y patrones de diseño que eliminen
  la duplicación de código entre los tres algoritmos de reemplazo.
- Empaquetar la solución en Docker para garantizar su ejecución en
  cualquier entorno.

## 3. Arquitectura

El proyecto sigue el patrón **Modelo-Vista-Controlador (MVC)**:

- **model**: contiene toda la lógica de negocio, dividida en tres
  subpaquetes por responsabilidad: `translation` (traducción de
  direcciones), `replacement` (resultados del reemplazo de páginas) y
  `algorithm` (los algoritmos de reemplazo en sí). El modelo no conoce
  JavaFX ni ninguna clase de la capa de presentación.
- **controller**: `AddressTranslationController` y
  `PageReplacementController` median entre las vistas y el modelo.
  Exponen operaciones de alto nivel (`configure`, `translate`,
  `runSingle`, `runComparison`, `loadFromFile`) y traducen errores del
  modelo a `ValidationException`, que la vista sabe mostrar.
- **view**: `MainView`, `AddressTranslationView` y `PageReplacementView`
  son las tres ventanas JavaFX. Solo contienen código de presentación:
  construyen controles, leen su contenido y delegan toda la lógica a su
  controlador correspondiente.
- **util**: `FileLoader`, `InputValidator` y las excepciones/DTOs
  compartidas, para no duplicar parsing ni validación entre los dos
  simuladores.

### Decisión de diseño clave: Template Method para los algoritmos

FIFO, LRU y OPT comparten exactamente la misma estructura de control:
recorrer la cadena de referencias, detectar hits/fallos, llenar marcos
vacíos primero, y solo cuando todos los marcos están ocupados, elegir
una víctima. Lo único que cambia entre los tres algoritmos es **cómo se
elige la víctima** y qué información de uso necesitan recordar.

Para evitar duplicar esa estructura de control tres veces, se aplicó el
patrón **Template Method**: `AbstractPageReplacementAlgorithm`
implementa el método `simulate()` de forma final (no se puede
sobrescribir) y delega en tres "ganchos" (`hooks`) protegidos que cada
subclase implementa según su estrategia:

- `onSimulationStart`: reinicia las estructuras internas de seguimiento.
- `onAccess`: se invoca en cada hit (LRU la usa para actualizar
  recencia; FIFO y OPT no la necesitan).
- `onPlacement`: se invoca cuando una página se coloca en un marco
  (FIFO la usa para registrar el orden de llegada).
- `selectVictimIndex` (abstracto): el único método que cada algoritmo
  **debe** implementar; decide qué marco se libera.

Esto satisface simultáneamente el requisito de "no código repetido", el
principio abierto/cerrado (agregar un cuarto algoritmo, por ejemplo
Segunda Oportunidad, solo requeriría una nueva subclase) y el uso
correcto de herencia, polimorfismo y abstracción.

Los controladores y vistas trabajan exclusivamente contra la interfaz
`PageReplacementAlgorithm`, nunca contra las clases concretas, lo cual
es un ejemplo de inversión de dependencias.

## 4. Diagrama de clases (UML)

```mermaid
classDiagram
    class PageReplacementAlgorithm {
        <<interface>>
        +simulate(references, numberOfFrames) SimulationResult
        +getName() String
    }
    class AbstractPageReplacementAlgorithm {
        <<abstract>>
        #onSimulationStart()
        #onAccess()
        #onPlacement()
        #selectVictimIndex()* int
        +simulate() SimulationResult
    }
    class FIFOAlgorithm
    class LRUAlgorithm
    class OPTAlgorithm

    PageReplacementAlgorithm <|.. AbstractPageReplacementAlgorithm
    AbstractPageReplacementAlgorithm <|-- FIFOAlgorithm
    AbstractPageReplacementAlgorithm <|-- LRUAlgorithm
    AbstractPageReplacementAlgorithm <|-- OPTAlgorithm

    class PageReplacementController {
        -algorithms Map~AlgorithmType,PageReplacementAlgorithm~
        +runSingle(type, refs, frames) SimulationResult
        +runComparison(refs, frames) ComparisonResult
        +loadFromFile(file) ReplacementFileData
    }
    PageReplacementController --> PageReplacementAlgorithm
    PageReplacementController --> ComparisonResult
    PageReplacementController --> SimulationResult

    class SimulationResult {
        -algorithmName String
        -steps List~FrameState~
        -hits int
        -faults int
        -replacements int
        -faultPercentage double
    }
    class FrameState {
        -frames List~Integer~
        -referencedPage int
        -hit boolean
        -evictedPage Integer
    }
    SimulationResult --> FrameState

    class AddressTranslationController {
        -configuration MemoryConfiguration
        -pageTable PageTable
        +configure(pages, frames, pageSize)
        +translate(virtualAddress) TranslationResult
    }
    class AddressTranslator {
        +translate(va, config, table) TranslationResult
    }
    class MemoryConfiguration {
        -numberOfPages int
        -numberOfFrames int
        -pageSize int
    }
    class PageTable {
        -entries List~PageTableEntry~
        +buildDefault(config)$ PageTable
        +findByPageNumber(n) Optional~PageTableEntry~
    }
    class PageTableEntry {
        -pageNumber int
        -frameNumber int
        -valid boolean
    }
    class TranslationResult {
        -pageNumber int
        -offset int
        -frameNumber Integer
        -physicalAddress Long
        -pageFault boolean
        -steps List~TranslationStep~
    }
    AddressTranslationController --> AddressTranslator
    AddressTranslationController --> MemoryConfiguration
    AddressTranslationController --> PageTable
    AddressTranslator --> TranslationResult
    PageTable --> PageTableEntry
    TranslationResult --> TranslationStep

    class MainView
    class AddressTranslationView
    class PageReplacementView
    MainView --> AddressTranslationView
    MainView --> PageReplacementView
    AddressTranslationView --> AddressTranslationController
    PageReplacementView --> PageReplacementController

    class FileLoader
    class InputValidator
    FileLoader --> InputValidator
    AddressTranslationController --> FileLoader
    PageReplacementController --> FileLoader
```

### Relaciones y justificación

- **Herencia + polimorfismo**: `FIFOAlgorithm`, `LRUAlgorithm` y
  `OPTAlgorithm` heredan de `AbstractPageReplacementAlgorithm` y se
  invocan siempre a través de la interfaz `PageReplacementAlgorithm`.
- **Composición**: `SimulationResult` está compuesto por una lista de
  `FrameState`; `TranslationResult` está compuesto por una lista de
  `TranslationStep`; `PageTable` está compuesto por `PageTableEntry`.
  Estas relaciones representan "todo/parte" con tiempo de vida
  compartido, apropiadas para composición y no para simple asociación.
- **Responsabilidad única**: cada clase de `model` tiene un único
  motivo de cambio (por ejemplo, `AddressTranslator` solo cambiaría si
  cambia la aritmética de traducción; `PageTable` solo si cambia cómo se
  almacenan las entradas).
- **Encapsulamiento**: todos los objetos del modelo son inmutables
  (campos `final`, sin setters); cualquier cambio de estado se modela
  devolviendo un nuevo objeto, lo cual simplifica el razonamiento sobre
  el flujo de datos hacia la vista.

## 5. Lógica de los simuladores

### 5.1. Traducción de direcciones

Dada una dirección virtual `va` y un tamaño de página `pageSize`:

```
numeroPagina = va / pageSize
offset       = va % pageSize
```

`AddressTranslator` busca `numeroPagina` en la `PageTable`. Si la
entrada no existe o su bit de validez es falso, se reporta un **fallo
de página** (no se calcula dirección física). Si es válida, se obtiene
`frameNumber` y:

```
direccionFisica = (frameNumber * pageSize) + offset
```

La tabla de páginas se genera automáticamente a partir de la
configuración: las primeras `min(paginas, marcos)` páginas se marcan
como cargadas (para que existan casos de éxito), y el resto quedan sin
cargar (para poder demostrar el caso de fallo). La asignación de marcos
se hace en orden inverso (página 0 → último marco disponible, etc.)
para que la dirección física resultante no coincida trivialmente con la
dirección virtual, lo cual hace más clara la demostración del cálculo.

### 5.2. Reemplazo de páginas

Estructuras de datos utilizadas:

- `List<Integer> frames`: representa el contenido físico de los marcos
  en todo momento (`-1` = marco vacío).
- **FIFO**: una `Deque<Integer>` con los índices de marco en el orden en
  que fueron ocupados; la víctima siempre es la cabeza de la cola.
- **LRU**: un `Map<Integer, Integer>` de página → último índice
  (tiempo lógico) en que fue referenciada; la víctima es el marco cuya
  página tiene el valor más antiguo.
- **OPT**: no necesita estructura persistente; en cada fallo recorre la
  cadena de referencias hacia adelante para encontrar, para cada página
  actualmente en memoria, el índice de su próximo uso (o "nunca más" si
  no vuelve a aparecer) y elige como víctima la de uso más lejano.

Cada referencia genera un `FrameState` (foto de los marcos, si fue hit
o fallo, y qué página fue reemplazada, si aplica), que la vista muestra
fila por fila en una tabla.

## 6. Explicación de los algoritmos de reemplazo

- **FIFO** evict a la página que lleva más tiempo cargada en memoria,
  sin importar si se usó recientemente. Es simple pero puede desalojar
  páginas muy usadas.
- **LRU** aproxima el comportamiento óptimo evict-ando la página que no
  se usa desde hace más tiempo, asumiendo que el pasado reciente predice
  el futuro cercano.
- **OPT** (algoritmo de Belady) evict-a la página que no se necesitará
  durante más tiempo en el futuro. No es implementable en un sistema
  real porque requiere conocer las referencias futuras, pero sirve como
  cota inferior teórica de fallos de página para comparar la eficacia
  de FIFO y LRU.

## 7. Casos de prueba

Los archivos de `test-data/` fueron verificados de forma independiente
antes de escribir el código (simulación de referencia en Python que
replica exactamente la lógica de `AbstractPageReplacementAlgorithm`),
para asegurar que los resultados mostrados por la interfaz sean
correctos.

| Caso | Marcos | Cadena de referencias | FIFO | LRU | OPT |
|---|---|---|---|---|---|
| `reemplazo_caso1_3marcos.txt` | 3 | `7 0 1 2 0 3 0 4 2 3 0 3` | 10 fallos, 7 reemplazos | 9 fallos, 6 reemplazos | 7 fallos, 4 reemplazos |
| `reemplazo_caso2_4marcos.txt` | 4 | (misma cadena) | 7 fallos, 3 reemplazos | 6 fallos, 2 reemplazos | 6 fallos, 2 reemplazos |
| `reemplazo_caso3_2marcos.txt` | 2 | `1 2 1 2 1 2` | 2 fallos, 0 reemplazos | 2 fallos, 0 reemplazos | 2 fallos, 0 reemplazos |

El caso 3 es intencionalmente trivial: al no haber más páginas distintas
que marcos disponibles, los tres algoritmos producen el mismo resultado
(2 fallos de arranque, sin reemplazos), lo cual sirve para verificar que
la lógica de "llenar marcos vacíos primero" funciona igual en las tres
implementaciones.

| Caso de traducción | pageSize | frames | pages | virtualAddress | Resultado esperado |
|---|---|---|---|---|---|
| `traduccion_caso1_fallo.txt` | 1024 | 8 | 16 | 12000 | Página 11, **fallo de página** (fuera de las 8 páginas cargables) |
| `traduccion_caso2_valido.txt` | 4096 | 4 | 8 | 5000 | Página 1, offset 904, marco 2, dirección física **9096** |
| `traduccion_caso3_valido.txt` | 256 | 4 | 8 | 300 | Página 1, offset 44, marco 2, dirección física **556** |

## 8. Capturas sugeridas

Para el video/informe final se recomienda capturar:

1. Pantalla principal con los dos botones de simuladores.
2. Simulador de traducción: configuración aplicada y tabla de páginas
   generada (mostrando al menos una página válida y una no cargada).
3. Simulador de traducción: resultado de una traducción válida con la
   tabla de pasos completa.
4. Simulador de traducción: resultado de un fallo de página
   (`traduccion_caso1_fallo.txt`).
5. Simulador de reemplazo: ejecución de un solo algoritmo mostrando la
   tabla de estados de marcos por referencia.
6. Simulador de reemplazo: modo "Comparar los 3 algoritmos" con las tres
   pestañas de resultados y el resumen de la mejor opción.

## 9. Análisis de resultados

En el caso 1 (3 marcos), OPT logra el menor número de fallos (7),
seguido de LRU (9) y luego FIFO (10), lo cual coincide con la teoría:
OPT es la cota inferior, LRU normalmente se acerca más a ella que FIFO
porque usa información de recencia real en lugar de solo el orden de
llegada. Al aumentar a 4 marcos (caso 2), los fallos de los tres
algoritmos bajan, y LRU logra igualar a OPT (6 fallos cada uno) porque,
con más espacio disponible, hay menos presión para desalojar páginas
que se van a volver a usar pronto.

En el caso de traducción con fallo, el ejercicio muestra explícitamente
por qué una dirección virtual válida (dentro del espacio de
direcciones total del proceso) puede aun así no ser traducible: la
página correspondiente sencillamente no está cargada en memoria física
en este momento, que es exactamente el escenario que dispara un fallo
de página real en un sistema operativo con paginación por demanda.

## 10. Conclusiones

- Separar la lógica de traducción y de reemplazo en paquetes de modelo
  independientes, y aislarla completamente de JavaFX, permitió
  verificar los resultados de forma independiente (con un script en
  Python) antes de conectar la interfaz gráfica, reduciendo el riesgo de
  errores silenciosos en la UI.
- El patrón Template Method resultó ser la herramienta correcta para
  cumplir el requisito de "cero código duplicado" entre FIFO, LRU y OPT,
  al mismo tiempo que deja la puerta abierta a agregar nuevos algoritmos
  de reemplazo sin tocar el código existente (principio abierto/cerrado).
- Los resultados numéricos confirman el comportamiento esperado por la
  teoría de sistemas operativos: OPT ≤ LRU ≤ FIFO en número de fallos de
  página, para las mismas condiciones de memoria.
