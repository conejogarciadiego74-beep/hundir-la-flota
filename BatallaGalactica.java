import java.util.Scanner;

public class BatallaGalactica {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        // ==============================================================
        // 1. DATOS DE LAS FLOTAS
        // Los arrays van "en paralelo": la nave número i tiene tamaño tamanos[i],
        // orientación horizontal[i], símbolo simbolos[i] y nombre nombres[i]
        // ==============================================================
        int[] tamanos = {1, 1, 3, 3, 4, 5};
        boolean[] horizontal = {true, true, true, true, true, false};
        char[] simbolosImperial = {'T', 'T', 'L', 'L', 'C', 'D'};
        char[] simbolosRebelde = {'A', 'A', 'Y', 'Y', 'R', 'M'};
        String[] nombresImperial = {"Caza TIE", "Caza TIE", "Lanzadera imperial",
                "Lanzadera imperial", "Crucero imperial", "Destructor Estelar"};
        String[] nombresRebelde = {"Caza Ala-X", "Caza Ala-X", "Caza Ala-Y",
                "Caza Ala-Y", "Corbeta CR90", "Crucero Mon Calamari"};

        // ==============================================================
        // 2. TABLEROS (10 x 10)
        // real...      -> donde están las naves (E = espacio vacío)
        // ids...       -> número de nave de cada casilla (-1 = no hay nave);
        //                 sirve para saber qué nave CONCRETA se ha tocado
        // ataques...   -> historial de disparos (- sin atacar, O fallo, X impacto)
        // restantes... -> casillas aún sin destruir de cada nave
        // ==============================================================
        char[][] realImperial = new char[10][10];
        int[][] idsImperial = new int[10][10];
        char[][] ataquesRebeldes = new char[10][10];
        int[] restantesImperial = new int[6];

        char[][] realRebelde = new char[10][10];
        int[][] idsRebelde = new int[10][10];
        char[][] ataquesImperio = new char[10][10];
        int[] restantesRebelde = new int[6];

        // Se inicializan todos los tableros
        for (int f = 0; f < 10; f++) {
            for (int c = 0; c < 10; c++) {
                realImperial[f][c] = 'E';
                idsImperial[f][c] = -1;
                ataquesRebeldes[f][c] = '-';
                realRebelde[f][c] = 'E';
                idsRebelde[f][c] = -1;
                ataquesImperio[f][c] = '-';
            }
        }
        for (int i = 0; i < 6; i++) {
            restantesImperial[i] = tamanos[i];
            restantesRebelde[i] = tamanos[i];
        }

        // ==============================================================
        // 3. COLOCACIÓN ALEATORIA DE LAS DOS FLOTAS
        // El bucle exterior se ejecuta dos veces (bando 0 = imperial,
        // bando 1 = rebelde) para reutilizar el mismo código con ambos
        // ==============================================================
        for (int bando = 0; bando < 2; bando++) {

            // Se elige con qué tableros se trabaja en esta vuelta
            char[][] real;
            int[][] ids;
            char[] simbolos;
            if (bando == 0) {
                real = realImperial;
                ids = idsImperial;
                simbolos = simbolosImperial;
            } else {
                real = realRebelde;
                ids = idsRebelde;
                simbolos = simbolosRebelde;
            }

            // Se coloca cada una de las 6 naves
            for (int nave = 0; nave < 6; nave++) {
                int fila;
                int col;
                boolean valida;

                // Se prueban posiciones aleatorias hasta que la nave cabe
                // entera en el tablero y no se solapa con otra
                do {
                    fila = (int) (Math.random() * 10);
                    col = (int) (Math.random() * 10);

                    int filaFinal = fila;
                    int colFinal = col;
                    if (horizontal[nave]) {
                        colFinal = col + tamanos[nave] - 1;
                    } else {
                        filaFinal = fila + tamanos[nave] - 1;
                    }

                    valida = true;
                    if (filaFinal >= 10 || colFinal >= 10) {
                        valida = false; // se sale del tablero
                    } else {
                        for (int i = 0; i < tamanos[nave]; i++) {
                            int fi = fila;
                            int ci = col;
                            if (horizontal[nave]) {
                                ci = col + i;
                            } else {
                                fi = fila + i;
                            }
                            if (ids[fi][ci] != -1) {
                                valida = false; // choca con otra nave
                            }
                        }
                    }
                } while (!valida);

                // Posición válida: se escribe la nave en los tableros
                for (int i = 0; i < tamanos[nave]; i++) {
                    int fi = fila;
                    int ci = col;
                    if (horizontal[nave]) {
                        ci = col + i;
                    } else {
                        fi = fila + i;
                    }
                    real[fi][ci] = simbolos[nave];
                    ids[fi][ci] = nave;
                }
            }
        }

        // ==============================================================
        // 4. ELEGIR MODO DE JUEGO (se repite hasta que sea 1 o 2)
        // ==============================================================
        System.out.println("=== BATALLA GALACTICA: ASALTO A LA FLOTA IMPERIAL ===\n");
        int modo = 0;
        while (modo == 0) {
            System.out.println("Elige el modo de juego:");
            System.out.println("  1 - VICTORIA ABSOLUTA (sin limite de rondas)");
            System.out.println("  2 - CONTRARRELOJ (maximo 30 rondas)");
            System.out.print("Modo: ");
            String entradaModo = sc.nextLine().trim();
            if (entradaModo.equals("1")) {
                modo = 1;
            } else if (entradaModo.equals("2")) {
                modo = 2;
            } else {
                System.out.println("Opcion no valida. Escribe 1 o 2.\n");
            }
        }

        // ==============================================================
        // 5. BUCLE PRINCIPAL DE LA PARTIDA (una vuelta = una ronda)
        // ==============================================================
        int ronda = 1;
        boolean partidaTerminada = false;
        boolean victoriaRebelde = false;

        while (!partidaTerminada) {

            if (modo == 2) {
                System.out.println("\n############ RONDA " + ronda + " de 30 ############\n");
            } else {
                System.out.println("\n############ RONDA " + ronda + " ############\n");
            }

            // ----------------------------------------------------------
            // 5.1 TURNO REBELDE
            // vistaPantalla: 1 = lo que ve el jugador, 2 = vista DEBUG
            // El bucle se repite hasta que se haga un disparo válido
            // (DEBUG no es disparo, así que no termina el turno)
            // ----------------------------------------------------------
            int vistaPantalla = 1;
            boolean disparado = false;

            while (!disparado) {

                // Se muestran los tableros según la vista actual
                int numTableros;
                if (vistaPantalla == 1) {
                    numTableros = 2;
                } else {
                    numTableros = 4;
                }

                // Vista de la flota rebelde: sus naves con los impactos recibidos
                char[][] vistaFlota = new char[10][10];
                for (int f = 0; f < 10; f++) {
                    for (int c = 0; c < 10; c++) {
                        if (ataquesImperio[f][c] == '-') {
                            vistaFlota[f][c] = realRebelde[f][c];
                        } else {
                            vistaFlota[f][c] = ataquesImperio[f][c];
                        }
                    }
                }

                for (int t = 0; t < numTableros; t++) {
                    char[][] tablero;
                    String titulo;
                    if (vistaPantalla == 1) {
                        if (t == 0) {
                            tablero = vistaFlota;
                            titulo = "=== TU FLOTA REBELDE (X = impacto recibido, O = fallo imperial) ===";
                        } else {
                            tablero = ataquesRebeldes;
                            titulo = "=== TUS ATAQUES AL IMPERIO ===";
                        }
                    } else {
                        if (t == 0) {
                            tablero = realImperial;
                            titulo = "--- DEBUG: TABLERO REAL IMPERIAL ---";
                        } else if (t == 1) {
                            tablero = ataquesRebeldes;
                            titulo = "--- DEBUG: ATAQUES REBELDES ---";
                        } else if (t == 2) {
                            tablero = realRebelde;
                            titulo = "--- DEBUG: TABLERO REAL REBELDE ---";
                        } else {
                            tablero = ataquesImperio;
                            titulo = "--- DEBUG: ATAQUES IMPERIALES ---";
                        }
                    }

                    // Se dibuja el tablero con columnas 0-9 y filas A-J
                    System.out.println(titulo);
                    System.out.print("   ");
                    for (int c = 0; c < 10; c++) {
                        System.out.print(c + " ");
                    }
                    System.out.println();
                    for (int f = 0; f < 10; f++) {
                        System.out.print((char) ('A' + f) + "  ");
                        for (int c = 0; c < 10; c++) {
                            System.out.print(tablero[f][c] + " ");
                        }
                        System.out.println();
                    }
                    System.out.println();
                }
                // Tras enseñar la vista DEBUG se vuelve a la vista normal
                vistaPantalla = 1;

                // Se pide la jugada hasta que sea DEBUG o una coordenada
                // con formato correcto y no atacada antes
                String entrada = "";
                int filaDisparo = 0;
                int colDisparo = 0;
                boolean entradaValida = false;

                while (!entradaValida) {
                    System.out.print("Introduce coordenada de ataque (ej. A7) o DEBUG: ");
                    entrada = sc.nextLine().trim().toUpperCase();

                    if (entrada.equals("DEBUG")) {
                        entradaValida = true;
                    } else if (entrada.length() == 2
                            && entrada.charAt(0) >= 'A' && entrada.charAt(0) <= 'J'
                            && entrada.charAt(1) >= '0' && entrada.charAt(1) <= '9') {
                        // Se convierte la letra y el número en índices de la matriz
                        filaDisparo = entrada.charAt(0) - 'A';
                        colDisparo = entrada.charAt(1) - '0';
                        if (ataquesRebeldes[filaDisparo][colDisparo] != '-') {
                            System.out.println("Ya has atacado esa posicion. Elige otra.");
                        } else {
                            entradaValida = true;
                        }
                    } else {
                        System.out.println("Coordenada no valida. Formato: letra A-J + numero 0-9.");
                    }
                }

                if (entrada.equals("DEBUG")) {
                    // No consume turno: solo se cambia la vista y se vuelve a pedir
                    vistaPantalla = 2;
                } else {
                    // Disparo rebelde sobre la flota imperial
                    int naveTocada = idsImperial[filaDisparo][colDisparo];
                    String resultado;
                    if (naveTocada == -1) {
                        ataquesRebeldes[filaDisparo][colDisparo] = 'O';
                        resultado = "ESPACIO VACIO";
                    } else {
                        ataquesRebeldes[filaDisparo][colDisparo] = 'X';
                        restantesImperial[naveTocada]--;
                        if (restantesImperial[naveTocada] == 0) {
                            resultado = "NAVE DESTRUIDA (" + nombresImperial[naveTocada] + ")";
                        } else {
                            resultado = "IMPACTO";
                        }
                    }
                    System.out.println("Disparo rebelde a " + entrada + ": " + resultado);
                    disparado = true;
                }
            }

            // ----------------------------------------------------------
            // 5.2 COMPROBAR SI LA FLOTA IMPERIAL HA SIDO DESTRUIDA
            // ----------------------------------------------------------
            boolean imperialDestruida = true;
            for (int i = 0; i < 6; i++) {
                if (restantesImperial[i] > 0) {
                    imperialDestruida = false;
                }
            }

            if (imperialDestruida) {
                // El Imperio no ataca si ya ha perdido su última nave
                partidaTerminada = true;
                victoriaRebelde = true;
            } else {

                // ------------------------------------------------------
                // 5.3 TURNO IMPERIAL
                // La IA genera coordenadas al azar hasta encontrar una
                // que no haya atacado antes
                // ------------------------------------------------------
                int filaIA;
                int colIA;
                do {
                    filaIA = (int) (Math.random() * 10);
                    colIA = (int) (Math.random() * 10);
                } while (ataquesImperio[filaIA][colIA] != '-');

                int naveRebeldeTocada = idsRebelde[filaIA][colIA];
                String resultadoIA;
                if (naveRebeldeTocada == -1) {
                    ataquesImperio[filaIA][colIA] = 'O';
                    resultadoIA = "ESPACIO VACIO";
                } else {
                    ataquesImperio[filaIA][colIA] = 'X';
                    restantesRebelde[naveRebeldeTocada]--;
                    if (restantesRebelde[naveRebeldeTocada] == 0) {
                        resultadoIA = "NAVE DESTRUIDA (" + nombresRebelde[naveRebeldeTocada] + ")";
                    } else {
                        resultadoIA = "IMPACTO";
                    }
                }
                System.out.println("El Imperio dispara a " + (char) ('A' + filaIA) + colIA
                        + ": " + resultadoIA);

                // ------------------------------------------------------
                // 5.4 COMPROBAR SI LA FLOTA REBELDE HA SIDO DESTRUIDA
                // ------------------------------------------------------
                boolean rebeldeDestruida = true;
                for (int i = 0; i < 6; i++) {
                    if (restantesRebelde[i] > 0) {
                        rebeldeDestruida = false;
                    }
                }

                // ------------------------------------------------------
                // 5.5 FIN DE PARTIDA O SIGUIENTE RONDA
                // ------------------------------------------------------
                if (rebeldeDestruida) {
                    partidaTerminada = true;
                } else if (modo == 2 && ronda == 30) {
                    partidaTerminada = true; // se agotaron las 30 rondas
                } else {
                    ronda++;
                }
            }
        }

        // ==============================================================
        // 6. RESULTADO FINAL Y TABLEROS REALES
        // ==============================================================
        System.out.println();
        if (victoriaRebelde) {
            System.out.println("*** VICTORIA REBELDE! La flota imperial ha sido destruida. ***");
        } else {
            System.out.println("*** DERROTA REBELDE ***");
        }
        System.out.println("\nEstado final de las flotas:\n");

        for (int t = 0; t < 2; t++) {
            char[][] tablero;
            String titulo;
            if (t == 0) {
                tablero = realImperial;
                titulo = "--- FLOTA IMPERIAL ---";
            } else {
                tablero = realRebelde;
                titulo = "--- FLOTA REBELDE ---";
            }
            System.out.println(titulo);
            System.out.print("   ");
            for (int c = 0; c < 10; c++) {
                System.out.print(c + " ");
            }
            System.out.println();
            for (int f = 0; f < 10; f++) {
                System.out.print((char) ('A' + f) + "  ");
                for (int c = 0; c < 10; c++) {
                    System.out.print(tablero[f][c] + " ");
                }
                System.out.println();
            }
            System.out.println();
        }

        sc.close();
    }
}
