# Evaluación de Rendimiento: Conteo de Palabras (Secuencial vs Paralelo)

Este proyecto es una práctica de Computación Paralela en Java. El objetivo es comparar el rendimiento de una CPU al procesar un conteo masivo de palabras utilizando un algoritmo estrictamente secuencial frente a un algoritmo paralelo (utilizando múltiples hilos o *threads*).

## Requisitos del Programa
El sistema lee el libro "Don Quijote de la Mancha" y procesa los datos para encontrar:
1. El número total de palabras del documento.
2. El número de apariciones de una palabra específica (`sancho`).
3. El número de palabras que contienen una secuencia de caracteres determinada (`cion`).

## Estructura del Proyecto
El código está dividido en dos implementaciones independientes:
* `src/secuencial/Main.java`: Implementación en 1 solo hilo (Secuencial).
* `src/paralela/Main.java`: Implementación multi-hilo (Paralelo a 1, 2 y 4 hilos).

## Requisitos Previos
* Java Development Kit (JDK) 11 o superior instalado.
* Terminal de comandos (Linux, macOS, CMD/PowerShell en Windows).

## Preparación de los Datos
El repositorio incluye el archivo base `quijote.txt` (~1.3 MB). 
Para evaluar correctamente el rendimiento, el programa también espera un archivo gigante llamado `quijoteA.txt` (~128 MB), el cual es simplemente el archivo original repetido 100 veces.

**Por restricciones de peso de GitHub, el archivo `quijoteA.txt` no está incluido. Para generarlo localmente, abre tu terminal en la carpeta principal del proyecto y ejecuta:**

### En Mac/Linux:
```bash
for i in {1..100}; do cat quijote.txt >> quijoteA.txt; done
```
### En Windows (PowerShell):
```powershell
1..100 | ForEach-Object { Get-Content quijote.txt | Add-Content quijoteA.txt }
```

---

## Cómo Ejecutar el Programa

Abre la terminal en la raíz del proyecto (`Actividad1/`) y ejecuta los siguientes comandos:

### 1. Evaluar versión Secuencial
Este comando compilará y ejecutará el benchmark de la versión secuencial:
```bash
javac src/secuencial/Main.java && java -cp src/secuencial Main
```

### 2. Evaluar versión Paralela
Este comando compilará y ejecutará el benchmark paralelo evaluando automáticamente cargas de 1, 2 y 4 hilos:
```bash
javac src/paralela/Main.java && java -cp src/paralela Main
```

## Entendiendo el Benchmark
El programa medirá **exclusivamente el tiempo de CPU** usando `System.nanoTime()`, excluyendo de forma intencional el tiempo que demora el disco duro en leer el archivo de texto para asegurar una evaluación de paralelismo pura. Cada prueba se repite 5 veces para estabilizar la caché de la máquina virtual de Java (JIT Compiler) y obtener un promedio realista.
