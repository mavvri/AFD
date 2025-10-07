# Procesador de AFD deterministas

Aplicación Java (Swing) para cargar, inspeccionar y ejecutar autómatas finitos deterministas (AFD) definidos en archivos de texto. La interfaz minimalista permite seleccionar un archivo, elegir el autómata deseado, procesar cadenas y observar una bitácora detallada en español con cada transición y el resultado final.

## Características principales

- Carga de archivos externos con múltiples AFD y ejemplos de cadenas.
- Colección de 10 autómatas complejos de referencia incluidos en `src/main/resources/automatas/ejemplos.afd`.
- Detalles de cada autómata (estados, alfabeto, estado inicial y finales).
- Ejecución interactiva de cadenas personalizadas o de los ejemplos incluidos, con historial de logs en español.
- Mensajes de error, advertencias y bitácoras totalmente en español, manteniendo el código y las variables en inglés.

## Formato del archivo de entrada

Cada autómata se describe mediante etiquetas en mayúsculas y se separa con una línea `---`. Ejemplo:

```
AFD: Paridad de unos
ESTADOS: s0,s1
ALFABETO: 0,1
ESTADO_INICIAL: s0
ESTADOS_FINALES: s0
TRANSICIONES:
s0,0,s0
s0,1,s1
s1,0,s1
s1,1,s0
EJEMPLO_ACEPTA: 1100
EJEMPLO_RECHAZA: 111
---
```

Las transiciones se listan como `origen,símbolo,destino` y existe soporte para comentarios iniciados con `#` y líneas en blanco.

## Ejecución rápida

Compila el proyecto y lanza la interfaz gráfica desde la raíz del repositorio:

```powershell
mvn clean package
mvn -q exec:java -Dexec.mainClass=org.example.Application
```

La primera instrucción construye el artefacto y la segunda abre la ventana principal.

## Pruebas automatizadas

```powershell
mvn clean test
```

Las pruebas verifican que los 10 autómatas de ejemplo se cargan correctamente y que sus cadenas de ejemplo se comportan como se espera.

## Estructura relevante

- `src/main/java/org/example/automata/` — Lógica de dominio (modelos, evaluador y cargador).
- `src/main/java/org/example/ui/AutomatonFrame.java` — Interfaz Swing minimalista.
- `src/main/java/org/example/Application.java` — Punto de entrada de la aplicación.
- `src/main/resources/automatas/ejemplos.afd` — Catálogo de 10 AFD de muestra con cadenas aceptadas y rechazadas.
- `src/test/java/org/example/automata/AutomatonLoaderTest.java` — Pruebas unitarias de carga y validación.

¡Listo! Abre la app, elige un archivo y explora cómo se procesan las cadenas paso a paso.
