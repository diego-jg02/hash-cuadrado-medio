# Simulador de tablas hash

Compara dos formas de ubicar datos en una tabla hash, el cuadrado medio y el residuo, y muestra cada colisión paso a paso. Proyecto final de Estructura de Datos II, Universidad Tecnológica de Panamá.

**Demo:** https://diego-jg02.github.io/hash-cuadrado-medio/

![Simulador](docs/simulador.png)

## Mi parte

Me encargué de la documentación y la revisión del informe del proyecto.

## Los dos métodos

- **Cuadrado medio:** eleva la llave al cuadrado, toma los tres dígitos centrales y aplica el módulo.
- **Residuo:** divide la llave entre el tamaño de la tabla y usa el resto.

Si la posición está ocupada, el programa busca la siguiente celda libre (sondeo lineal).

## Resultados

Colisiones con una tabla de 10 posiciones:

| Llaves | Cuadrado medio | Residuo |
| --- | --- | --- |
| Cortas | 5 | 1 |
| Largas | 3 | 0 |
| Similares | 2 | 0 |
| Aleatorias | 3 | 0 |

El residuo dio menos colisiones en los cuatro conjuntos. Son conjuntos pequeños, de 7 a 10 llaves, así que el resultado no se puede generalizar.

## Cómo ejecutarlo

Abre `index.html` en el navegador. Para la versión de consola:

```bash
javac -encoding UTF-8 CodigoEstructura.java
java CodigoEstructura
```

## Equipo

| Integrante | Aporte |
| --- | --- |
| Luis Peñaloza | Coordinación e investigación |
| José Reyes | Programación e interfaz |
| Winston Martínez | Pruebas |
| Isaac Vega | Análisis de resultados |
| Moisés Ángeles | Presentación y conclusiones |
| Diego González | Documentación y revisión |
