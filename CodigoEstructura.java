import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class CodigoEstructura {

    // Cuántos dígitos del centro del cuadrado vamos a usar para el hash
    static final int DIGITOS_CENTRALES = 3;

    // Valor que usamos para marcar que una celda de la tabla está vacía
    static final int VACIA = -1;

    // Un solo Scanner para toda la aplicación, así no lo abrimos mil veces
    static Scanner sc = new Scanner(System.in);


    // ─────────────────────────────────────────────
    //  FUNCIONES HASH
    // ─────────────────────────────────────────────

    // Método del Cuadrado Medio:
    // 1. Elevamos la llave al cuadrado
    // 2. Tomamos los dígitos del centro del resultado
    // 3. Hacemos módulo con el tamaño de la tabla para que quepa
    static int calcularCuadradoMedio(int llave, int tamanioTabla) {
        long cuadrado = (long) llave * (long) llave;   // usamos long para no perder dígitos
        String s = Long.toString(cuadrado);

        String centrales;
        if (s.length() <= DIGITOS_CENTRALES) {
            // Si el número ya es muy corto, tomamos todo
            centrales = s;
        } else {
            // Calculamos desde qué posición empezar para quedar en el centro
            int inicio = (s.length() - DIGITOS_CENTRALES) / 2;
            centrales = s.substring(inicio, inicio + DIGITOS_CENTRALES);
        }

        int valorCentral = Integer.parseInt(centrales);
        return valorCentral % tamanioTabla;  // esto nos da el índice en la tabla
    }

    // Método del Residuo (el más simple):
    // Solo dividimos la llave entre el tamaño y nos quedamos con el resto
    static int calcularResiduo(int llave, int tamanioTabla) {
        return llave % tamanioTabla;
    }


    // ─────────────────────────────────────────────
    //  LÓGICA PRINCIPAL
    // ─────────────────────────────────────────────

    // Inserta todas las llaves usando el método que se le indique y
    // cuenta cuántas colisiones hubo (cuando dos llaves van al mismo índice)
    static int probarMetodo(String nombreMetodo, String metodo,
                            int[] llaves, int tamanioTabla) {

        // Creamos la tabla y la llenamos con VACIA
        int[] tabla = new int[tamanioTabla];
        for (int i = 0; i < tamanioTabla; i++) tabla[i] = VACIA;

        int totalColisiones = 0;

        System.out.println("Metodo: " + nombreMetodo);
        System.out.println("Llave   | Direccion | Colision");
        System.out.println("--------+-----------+---------");

        for (int llave : llaves) {
            // Calculamos la dirección (índice) según el método elegido
            int direccion = metodo.equals("CM")
                    ? calcularCuadradoMedio(llave, tamanioTabla)
                    : calcularResiduo(llave, tamanioTabla);

            boolean huboColision = false;
            int pos = direccion;

            // Si ya hay algo en esa posición → colisión
            // Resolvemos con sondeo lineal: buscamos la siguiente celda libre
            if (tabla[pos] != VACIA) {
                huboColision = true;
                totalColisiones++;
                int recorridas = 0;
                while (tabla[pos] != VACIA && recorridas < tamanioTabla) {
                    pos = (pos + 1) % tamanioTabla;  // avanzamos en círculo
                    recorridas++;
                }
            }

            // Insertamos la llave si encontramos espacio libre
            if (tabla[pos] == VACIA) tabla[pos] = llave;

            System.out.printf("%-7d | %-9d | %s%n",
                    llave, direccion, (huboColision ? "SI" : "no"));
        }

        System.out.println();
        mostrarTabla(tabla);
        System.out.println("Total de colisiones (" + nombreMetodo + "): " + totalColisiones);
        System.out.println();

        return totalColisiones;
    }

    // Imprime cómo quedó la tabla al final: índice → valor o (vacia)
    static void mostrarTabla(int[] tabla) {
        System.out.println("Distribucion final de la tabla:");
        for (int i = 0; i < tabla.length; i++) {
            String contenido = (tabla[i] == VACIA) ? "(vacia)" : String.valueOf(tabla[i]);
            System.out.printf("  [%2d] -> %s%n", i, contenido);
        }
        System.out.println();
    }

    // Compara los resultados de ambos métodos y dice cuál fue mejor
    static void compararResultados(int colisionesCM, int colisionesRES) {
        System.out.println(">> RESUMEN DE LA PRUEBA");
        System.out.println("   Total colisiones - Cuadrado Medio: " + colisionesCM);
        System.out.println("   Total colisiones - Residuo:        " + colisionesRES);

        if (colisionesCM < colisionesRES) {
            System.out.println("   Metodo con mejor distribucion: CUADRADO MEDIO");
        } else if (colisionesRES < colisionesCM) {
            System.out.println("   Metodo con mejor distribucion: RESIDUO");
        } else {
            System.out.println("   Ambos metodos generaron la misma cantidad de colisiones.");
        }
        System.out.println();
    }

    // Ejecuta los dos métodos sobre el mismo conjunto de llaves y los compara
    static void ejecutarPrueba(String titulo, int[] llaves, int tamanioTabla) {
        System.out.println("====================================================");
        System.out.println(titulo);
        System.out.println("Tamano de tabla: " + tamanioTabla
                + "   |   Total de llaves: " + llaves.length);
        System.out.println("====================================================");
        System.out.println();

        int colisionesCM  = probarMetodo("Cuadrado Medio", "CM",  llaves, tamanioTabla);
        int colisionesRES = probarMetodo("Residuo",        "RES", llaves, tamanioTabla);

        compararResultados(colisionesCM, colisionesRES);
    }


    // ─────────────────────────────────────────────
    //  MENÚ INTERACTIVO
    // ─────────────────────────────────────────────

    // Lee un número entero desde consola con validación básica
    static int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String linea = sc.nextLine().trim();
            try {
                return Integer.parseInt(linea);
            } catch (NumberFormatException e) {
                System.out.println("  [!] Entrada invalida. Ingresa un numero entero.");
            }
        }
    }

    // Le pide al usuario que ingrese sus propias llaves una por una
    static int[] pedirLlavesManual() {
        int cantidad = leerEntero("  Cuantas llaves deseas ingresar? ");
        while (cantidad <= 0) {
            System.out.println("  [!] Debes ingresar al menos 1 llave.");
            cantidad = leerEntero("  Cuantas llaves deseas ingresar? ");
        }

        int[] llaves = new int[cantidad];
        System.out.println("  Ingresa cada llave (numero entero positivo):");
        for (int i = 0; i < cantidad; i++) {
            llaves[i] = leerEntero("    Llave " + (i + 1) + ": ");
        }
        return llaves;
    }

    // Muestra el submenú de conjuntos predefinidos y devuelve el elegido
    static int[] elegirConjuntoPredefinido() {
        int[] llavesCortas     = {12, 25, 37, 48, 59, 63, 71, 84, 96, 105};
        int[] llavesLargas     = {98765, 87654, 76543, 65432, 54321, 43210, 32109};
        int[] llavesSimilares  = {1234, 1235, 1236, 1237, 1238, 1240, 1241, 1242};
        int[] llavesAleatorias = {4587, 9021, 3376, 7812, 1645, 6903, 2250, 8199};

        System.out.println();
        System.out.println("  Conjuntos disponibles:");
        System.out.println("  [1] Llaves cortas     {12, 25, 37, 48, 59, 63, 71, 84, 96, 105}");
        System.out.println("  [2] Llaves largas     {98765, 87654, 76543, 65432, 54321, 43210, 32109}");
        System.out.println("  [3] Llaves similares  {1234, 1235, 1236, 1237, 1238, 1240, 1241, 1242}");
        System.out.println("  [4] Llaves aleatorias {4587, 9021, 3376, 7812, 1645, 6903, 2250, 8199}");
        System.out.println("  [5] Todos los conjuntos (ejecuta los 4 seguidos)");

        int op = leerEntero("  Elige una opcion: ");
        switch (op) {
            case 1: return llavesCortas;
            case 2: return llavesLargas;
            case 3: return llavesSimilares;
            case 4: return llavesAleatorias;
            case 5: return null;   // null = ejecutar todos
            default:
                System.out.println("  [!] Opcion invalida. Se usara llaves aleatorias.");
                return llavesAleatorias;
        }
    }

    // Corre los 4 conjuntos predefinidos en secuencia (opción 5 del submenú)
    static void ejecutarTodosPredefinidos(int tamanioTabla) {
        int[] llavesCortas     = {12, 25, 37, 48, 59, 63, 71, 84, 96, 105};
        int[] llavesLargas     = {98765, 87654, 76543, 65432, 54321, 43210, 32109};
        int[] llavesSimilares  = {1234, 1235, 1236, 1237, 1238, 1240, 1241, 1242};
        int[] llavesAleatorias = {4587, 9021, 3376, 7812, 1645, 6903, 2250, 8199};

        ejecutarPrueba("PRUEBA 1: LLAVES CORTAS",     llavesCortas,     tamanioTabla);
        ejecutarPrueba("PRUEBA 2: LLAVES LARGAS",     llavesLargas,     tamanioTabla);
        ejecutarPrueba("PRUEBA 3: LLAVES SIMILARES",  llavesSimilares,  tamanioTabla);
        ejecutarPrueba("PRUEBA 4: LLAVES ALEATORIAS", llavesAleatorias, tamanioTabla);
    }

    // Dibuja el menú principal y retorna la opción elegida
    static int mostrarMenuPrincipal(int tamanioActual) {
        System.out.println();
        System.out.println("============================================");
        System.out.println("  PROYECTO 4 - HASHING (Estructura de Datos II)");
        System.out.println("  Tamano actual de la tabla: " + tamanioActual);
        System.out.println("============================================");
        System.out.println("  [1] Ingresar llaves manualmente");
        System.out.println("  [2] Usar un conjunto predefinido");
        System.out.println("  [3] Cambiar tamano de la tabla");
        System.out.println("  [4] Experimento: variar tamano (10, 13, 17)");
        System.out.println("  [5] Salir");
        System.out.println("--------------------------------------------");
        return leerEntero("  Selecciona una opcion: ");
    }


    // ─────────────────────────────────────────────
    //  PROGRAMA PRINCIPAL
    // ─────────────────────────────────────────────

    public static void main(String[] args) {

        int tamanioTabla = 10;   // tamaño por defecto al iniciar
        boolean salir = false;

        // El programa corre en bucle hasta que el usuario elija "Salir"
        while (!salir) {
            int opcion = mostrarMenuPrincipal(tamanioTabla);

            switch (opcion) {

                case 1:  // El usuario ingresa sus propias llaves
                    System.out.println();
                    int[] llavesManual = pedirLlavesManual();
                    System.out.println();
                    ejecutarPrueba("PRUEBA CON LLAVES INGRESADAS MANUALMENTE",
                            llavesManual, tamanioTabla);
                    break;

                case 2:  // Usar uno de los conjuntos predefinidos
                    int[] conjunto = elegirConjuntoPredefinido();
                    System.out.println();
                    if (conjunto == null) {
                        ejecutarTodosPredefinidos(tamanioTabla);
                    } else {
                        ejecutarPrueba("PRUEBA CON CONJUNTO PREDEFINIDO",
                                conjunto, tamanioTabla);
                    }
                    break;

                case 3:  // Cambiar el tamaño de la tabla
                    int nuevoTam = leerEntero("  Nuevo tamano de tabla (>= 2): ");
                    if (nuevoTam >= 2) {
                        tamanioTabla = nuevoTam;
                        System.out.println("  [OK] Tamano de tabla actualizado a " + tamanioTabla);
                    } else {
                        System.out.println("  [!] El tamano debe ser mayor o igual a 2.");
                    }
                    break;

                case 4:  // Experimento: ver cómo cambia el resultado con distintos tamaños
                    int[] llavesExp = {4587, 9021, 3376, 7812, 1645, 6903, 2250, 8199};
                    System.out.println();
                    System.out.println("####################################################");
                    System.out.println("EXPERIMENTO: EFECTO DEL TAMANO DE LA TABLA");
                    System.out.println("Conjunto: llaves aleatorias predefinidas");
                    System.out.println("####################################################");
                    System.out.println();
                    for (int t : new int[]{10, 13, 17}) {
                        ejecutarPrueba("TAMANO DE TABLA = " + t, llavesExp, t);
                    }
                    break;

                case 5:  // Salir del programa
                    salir = true;
                    System.out.println();
                    System.out.println("Fin del programa.");
                    break;

                default:
                    System.out.println("  [!] Opcion invalida. Elige entre 1 y 5.");
            }
        }

        sc.close();  // siempre cerramos el Scanner al final
    }
}
