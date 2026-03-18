import java.util.*;

public class PiedraPapelTijera {

    // ─── Constantes ───────────────────────────────────────────────
    static final int PIEDRA = 1;
    static final int PAPEL  = 2;
    static final int TIJERA = 3;

    static Random  random  = new Random();
    static Scanner scanner = new Scanner(System.in);

    // ─── Clase Jugador ────────────────────────────────────────────
    static class Jugador {
        String  nombre;
        boolean esBot;

        Jugador(String nombre, boolean esBot) {
            this.nombre = nombre;
            this.esBot  = esBot;
        }

        @Override public String toString() { return nombre; }
    }

    // ═══════════════════════════════════════════════════════════════
    //  MAIN
    // ═══════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        mostrarBienvenida();

        // 1. Nombre del jugador real
        System.out.print("  Ingresa tu nombre: ");
        String nombreJugador = scanner.nextLine().trim();
        if (nombreJugador.isEmpty()) nombreJugador = "Jugador";
        Jugador humano = new Jugador(nombreJugador, false);

        // 2. Tamaño del torneo
        System.out.println();
        System.out.println("  Tamaño del torneo:");
        System.out.println("    1 →  4 participantes (2 rondas)");
        System.out.println("    2 →  8 participantes (3 rondas)");
        System.out.println("    3 → 16 participantes (4 rondas)");
        System.out.print("  Elige (1-3): ");
        int opTamanio = leerEntero(1, 3);
        int totalSlots = new int[]{4, 8, 16}[opTamanio - 1];
        int totalRondas = (int)(Math.log(totalSlots) / Math.log(2));

        // 3. Ronda de entrada del humano
        System.out.println();
        System.out.println("  ¿En qué ronda quieres entrar al torneo?");
        for (int r = 1; r <= totalRondas; r++) {
            int sobrevivientes = totalSlots / (int) Math.pow(2, r - 1);
            String etiqueta = "";
            if      (r == totalRondas)     etiqueta = "  ← FINAL";
            else if (r == totalRondas - 1) etiqueta = "  ← Semifinal";
            System.out.printf("    %d → Ronda %d  (%2d jugadores activos)%s%n",
                    r, r, sobrevivientes, etiqueta);
        }
        System.out.print("  Elige ronda de entrada (1-" + totalRondas + "): ");
        int rondaEntrada = leerEntero(1, totalRondas);

        // 4. Crear bracket solo con bots
        List<Jugador> bracket = new ArrayList<>();
        for (int i = 1; i < totalSlots; i++) {
            bracket.add(new Jugador("Bot-" + i, true));
        }
        Collections.shuffle(bracket);

        // 5. Mostrar bracket inicial
        System.out.println();
        mostrarBracketInicial(bracket);

        // 6. Correr torneo con bucles
        Jugador campeon = correrTorneo(bracket, humano, rondaEntrada, totalRondas);

        // 7. Resultado final
        mostrarCampeon(campeon, humano);
        scanner.close();
    }

    // ═══════════════════════════════════════════════════════════════
    //  TORNEO  (iterativo — while externo por rondas)
    // ═══════════════════════════════════════════════════════════════

    static Jugador correrTorneo(List<Jugador> bracket, Jugador humano,
                                int rondaEntrada, int totalRondas) {
        List<Jugador> actuales = new ArrayList<>(bracket);
        int rondaActual = 1;

        while (actuales.size() > 1) {

            // ── Cabecera de ronda ──
            System.out.println();
            linea('═', 54);
            String etiqueta = "";
            if      (rondaActual == totalRondas)     etiqueta = "  ★  GRAN FINAL  ★";
            else if (rondaActual == totalRondas - 1) etiqueta = "  —  Semifinal  —";
            System.out.println("  RONDA " + rondaActual + " de " + totalRondas + etiqueta);
            linea('═', 54);

            // ── Insertar al humano si es su ronda de entrada ──
            if (rondaActual == rondaEntrada) {
                actuales.add(humano);
                Collections.shuffle(actuales);
                System.out.println();
                System.out.println("  ► ¡" + humano.nombre + " entra al torneo en esta ronda!");
                pausa();
            }

            // ── Si hay número impar, el último pasa con bye ──
            Jugador byeJugador = null;
            List<Jugador> aJugar = new ArrayList<>(actuales);
            if (aJugar.size() % 2 != 0) {
                byeJugador = aJugar.remove(aJugar.size() - 1);
            }

            // ── Separar partidos: bots primero, humano al final ──
            List<Jugador[]> partidosBots  = new ArrayList<>();
            Jugador[]       partidoHumano = null;

            for (int i = 0; i < aJugar.size(); i += 2) {
                Jugador a = aJugar.get(i);
                Jugador b = aJugar.get(i + 1);
                if (!a.esBot || !b.esBot) {
                    partidoHumano = new Jugador[]{a, b};
                } else {
                    partidosBots.add(new Jugador[]{a, b});
                }
            }

            List<Jugador> ganadores = new ArrayList<>();

            // ── Aviso si el humano va a jugar esta ronda ──
            if (partidoHumano != null && !partidosBots.isEmpty()) {
                System.out.println();
                System.out.println("  Observa las partidas antes de la tuya:");
            }

            // ── Jugar partidos de bots (for iterativo) ──
            for (Jugador[] par : partidosBots) {
                Jugador g = jugarPartido(par[0], par[1], false);
                ganadores.add(g);
            }

            // ── Jugar el partido del humano ──
            if (partidoHumano != null) {
                System.out.println();
                System.out.println("  ► ¡Es tu turno, " + humano.nombre + "!");
                Jugador g = jugarPartido(partidoHumano[0], partidoHumano[1], true);
                ganadores.add(g);

                if (g.esBot) {
                    System.out.println();
                    System.out.println("  Has sido eliminado en la ronda " + rondaActual + ".");
                    System.out.println("  Continuando el torneo...");
                    pausa();
                }
            }

            // ── Bye ──
            if (byeJugador != null) {
                System.out.println();
                System.out.println("  » " + byeJugador.nombre + " pasa directo (bracket impar).");
                ganadores.add(byeJugador);
            }

            // ── Resumen de clasificados ──
            System.out.println();
            System.out.println("  Clasificados para la siguiente ronda:");
            for (Jugador g : ganadores) {
                String marca = g.esBot ? "" : " ★";
                System.out.println("    ✓" + marca + " " + g.nombre);
            }

            actuales = ganadores;
            rondaActual++;
        }

        return actuales.get(0);
    }

    // ═══════════════════════════════════════════════════════════════
    //  PARTIDO  (mejor de 3 — while iterativo)
    // ═══════════════════════════════════════════════════════════════

    static Jugador jugarPartido(Jugador a, Jugador b, boolean turnoHumano) {
        System.out.println();
        linea('-', 50);
        System.out.println("  ⚔  " + a.nombre + "  vs  " + b.nombre);
        linea('-', 50);
        System.out.println("  (Mejor de 3)");

        int wA = 0, wB = 0, numJuego = 1;

        while (wA < 2 && wB < 2) {
            System.out.println();
            System.out.println("  Juego " + numJuego
                    + "  [" + a.nombre + " " + wA + " — " + wB + " " + b.nombre + "]");

            int eA = obtenerEleccion(a);
            int eB = obtenerEleccion(b);

            System.out.println("    " + a.nombre + ":  " + nombreOpcion(eA));
            System.out.println("    " + b.nombre + ":  " + nombreOpcion(eB));

            int res = resultado(eA, eB);
            if      (res ==  1) { wA++; System.out.println("    → Punto para " + a.nombre + "  (" + wA + "-" + wB + ")"); }
            else if (res == -1) { wB++; System.out.println("    → Punto para " + b.nombre + "  (" + wA + "-" + wB + ")"); }
            else                {       System.out.println("    → Empate, se repite."); }

            numJuego++;
        }

        Jugador ganador = (wA == 2) ? a : b;
        System.out.println();
        System.out.println("  ★ Ganador del partido: " + ganador.nombre
                + "  (" + wA + " - " + wB + ")");
        if (turnoHumano) pausa();
        return ganador;
    }

    // ═══════════════════════════════════════════════════════════════
    //  ELECCIÓN
    // ═══════════════════════════════════════════════════════════════

    static int obtenerEleccion(Jugador j) {
        if (j.esBot) return random.nextInt(3) + 1;
        System.out.print("  Tu elección (1=Piedra  2=Papel  3=Tijera): ");
        return leerEleccionIterativo();
    }

    static int leerEleccionIterativo() {
        while (true) {
            String linea = scanner.nextLine().trim();
            try {
                int op = Integer.parseInt(linea);
                if (op >= 1 && op <= 3) return op;
            } catch (NumberFormatException ignored) {}
            System.out.print("  Opción inválida. Ingresa 1, 2 o 3: ");
        }
    }

    // ═══════════════════════════════════════════════════════════════
    //  LÓGICA
    // ═══════════════════════════════════════════════════════════════

    static int resultado(int a, int b) {
        if (a == b) return 0;
        if ((a == PIEDRA && b == TIJERA) ||
                (a == PAPEL  && b == PIEDRA) ||
                (a == TIJERA && b == PAPEL)) return 1;
        return -1;
    }

    static String nombreOpcion(int op) {
        switch (op) {
            case PIEDRA: return "Piedra ";
            case PAPEL:  return "Papel  ";
            case TIJERA: return "Tijera ";
            default:     return "???";
        }
    }

    // ═══════════════════════════════════════════════════════════════
    //  VISUALES
    // ═══════════════════════════════════════════════════════════════

    static void mostrarBienvenida() {
        System.out.println("╔════════════════════════════════════════════════════╗");
        System.out.println("║      TORNEO DE PIEDRA, PAPEL O TIJERA              ║");
        System.out.println("╚════════════════════════════════════════════════════╝");
        System.out.println();
    }

    static void mostrarBracketInicial(List<Jugador> bots) {
        System.out.println("  BRACKET INICIAL (bots — tú entras en tu ronda elegida):");
        linea('-', 48);
        for (int i = 0; i < bots.size(); i += 2) {
            String a = bots.get(i).nombre;
            String b = (i + 1 < bots.size()) ? bots.get(i + 1).nombre : "BYE";
            System.out.printf("  [%2d] %-10s  vs  %-10s%n", (i / 2) + 1, a, b);
        }
        linea('-', 48);
        System.out.println();
        System.out.print("  Presiona ENTER para comenzar...");
        scanner.nextLine();
    }

    static void mostrarCampeon(Jugador campeon, Jugador humano) {
        System.out.println();
        linea('═', 54);
        if (!campeon.esBot) {
            System.out.println("    ¡FELICIDADES, " + campeon.nombre.toUpperCase() + "!");
            System.out.println("      ¡ERES EL CAMPEÓN DEL TORNEO!  ");
        } else {
            System.out.println("    CAMPEÓN: " + campeon.nombre + "  ");
            System.out.println("      Mejor suerte la próxima, " + humano.nombre + "!");
        }
        linea('═', 54);
        System.out.println("  Gracias por jugar!");
        System.out.println();
    }

    // ═══════════════════════════════════════════════════════════════
    //  UTILIDADES
    // ═══════════════════════════════════════════════════════════════

    static int leerEntero(int min, int max) {
        while (true) {
            String linea = scanner.nextLine().trim();
            try {
                int n = Integer.parseInt(linea);
                if (n >= min && n <= max) return n;
            } catch (NumberFormatException ignored) {}
            System.out.print("  Ingresa un número entre " + min + " y " + max + ": ");
        }
    }

    static void pausa() {
        System.out.print("  [ENTER para continuar] ");
        scanner.nextLine();
    }

    static void linea(char c, int n) {
        StringBuilder sb = new StringBuilder("  ");
        for (int i = 0; i < n; i++) sb.append(c);
        System.out.println(sb);
    }
}