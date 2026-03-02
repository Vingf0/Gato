import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.LineBorder;

//FLORES ORTUÑO IRVING :)

public class gato extends JFrame implements ActionListener {
    JButton botones[] = new JButton[9];
    JButton btnReinciar;
    boolean turnoX = true; // true -> X, false -> O
    Font fuente = new Font("Arial", Font.BOLD, 60);
    JPanel pJuego, pOpciones;
    String letra;

    // NUEVO: color de resaltado para sugerencias de jugada ganadora
    private final Color HINT_BG = new Color(255, 249, 196); // amarillo suave
    private final Color HINT_BORDER = new Color(255, 193, 7); // ámbar

    public gato() {
        setTitle("Gato");
        setSize(400, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        pJuego = new JPanel(new GridLayout(3, 3));
        for (int i = 0; i < botones.length; i++) {
            botones[i] = new JButton("");
            botones[i].setFont(fuente);
            botones[i].setFocusPainted(false);
            botones[i].setBackground(Color.WHITE);
            botones[i].setBorder(new LineBorder(Color.LIGHT_GRAY, 1));
            botones[i].addActionListener(this);
            pJuego.add(botones[i]);
        }
        add(pJuego, BorderLayout.CENTER);

        btnReinciar = new JButton("Reiniciar Juego");
        btnReinciar.addActionListener(e -> resetBoard());

        pOpciones = new JPanel();
        pOpciones.add(btnReinciar);
        add(pOpciones, BorderLayout.SOUTH);
    }

    public static void main(String a[]) {
        gato g01 = new gato();
        g01.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent btnApretado) {
        // Determinar letra del jugador actual
        letra = turnoX ? "X" : "O";

        // Colocar jugada
        for (int i = 0; i < botones.length; i++) {
            if (btnApretado.getSource() == botones[i]) {
                if (botones[i].isEnabled()) {
                    botones[i].setText(letra);
                    botones[i].setEnabled(false);

                    // Limpiar cualquier hint previo
                    clearHints();

                    // ¿Hay ganador?
                    int[] lineaGanadora = checkWinner();
                    if (lineaGanadora != null) {
                        endGame("¡Ganó " + letra + "!", lineaGanadora);
                        return;
                    }

                    // ¿Hay empate?
                    if (checkDraw()) {
                        endGame("¡Empate!", null);
                        return;
                    }

                    // Cambiar turno
                    turnoX = !turnoX;

                    // NUEVO: Validación de “formas para ganar” para el que sigue
                    // Si ahora juega X, buscamos forma de ganar de X; si O, de O.
                    String siguiente = turnoX ? "X" : "O";
                    int idxHint = findWinningMove(siguiente);
                    if (idxHint != -1) {
                        // Resaltar la casilla y mostrar aviso amigable
                        highlightHint(idxHint);
                        // Si no quieres diálogo, comenta la siguiente línea:
                        //JOptionPane.showMessageDialog(
                            //this,
                            //"Atención: " + siguiente + " puede ganar colocando en la casilla resaltada.",
                            //"Oportunidad de victoria",
                          //  JOptionPane.INFORMATION_MESSAGE
                        //);
                    }
                }
                break;
            }
        }
    }

    /** Revisa todas las combinaciones ganadoras. Si hay, regresa los índices; si no, null. */
    private int[] checkWinner() {
        int[][] wins = new int[][]{
            {0, 1, 2}, // filas
            {3, 4, 5},
            {6, 7, 8},
            {0, 3, 6}, // columnas
            {1, 4, 7},
            {2, 5, 8},
            {0, 4, 8}, // diagonales
            {2, 4, 6}
        };

        for (int[] trio : wins) {
            String a = botones[trio[0]].getText().trim();
            String b = botones[trio[1]].getText().trim();
            String c = botones[trio[2]].getText().trim();
            if (!a.isEmpty() && a.equals(b) && b.equals(c)) {
                return trio;
            }
        }
        return null;
    }

    /** Devuelve true si todas las casillas están ocupadas y no hay ganador. */
    private boolean checkDraw() {
        for (JButton b : botones) {
            if (b.getText().trim().isEmpty()) {
                return false;
            }
        }
        return checkWinner() == null;
        // Nota: no re-llamamos a checkWinner aquí en flujo normal; es un guard extra.
    }

    /** Termina el juego: bloquea todo, resalta la línea ganadora (si aplica) y muestra aviso. */
    private void endGame(String mensaje, int[] lineaGanadora) {
        // Deshabilitar todo
        for (JButton b : botones) {
            b.setEnabled(false);
        }

        // Resaltar ganador
        if (lineaGanadora != null) {
            for (int idx : lineaGanadora) {
                botones[idx].setBackground(new Color(198, 239, 206)); // verde suave
                botones[idx].setBorder(new LineBorder(new Color(0, 176, 80), 2));
            }
        }

        // Mostrar diálogo
        JOptionPane.showMessageDialog(this, mensaje, "Resultado", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Restablece el tablero y el estado del juego. */
    private void resetBoard() {
        for (JButton b : botones) {
            b.setText("");
            b.setEnabled(true);
            b.setBackground(Color.WHITE);
            b.setBorder(new LineBorder(Color.LIGHT_GRAY, 1));
            b.setToolTipText(null);
        }
        turnoX = true;
    }

    // =========================
    //      NUEVAS FUNCIONES
    // =========================

    /**
     * Busca una casilla que complete tres en línea para la letra dada (X u O).
     * Regresa el índice de la casilla vacía que haría ganar, o -1 si no hay.
     */
    private int findWinningMove(String letra) {
        int[][] wins = new int[][]{
            {0, 1, 2}, // filas
            {3, 4, 5},
            {6, 7, 8},
            {0, 3, 6}, // columnas
            {1, 4, 7},
            {2, 5, 8},
            {0, 4, 8}, // diagonales
            {2, 4, 6}
        };

        for (int[] trio : wins) {
            String a = botones[trio[0]].getText().trim();
            String b = botones[trio[1]].getText().trim();
            String c = botones[trio[2]].getText().trim();

            // Contar coincidencias y hallar vacía
            int countLetra = 0;
            int emptyIdx = -1;

            String[] vals = {a, b, c};
            int[] idxs = {trio[0], trio[1], trio[2]};

            for (int i = 0; i < 3; i++) {
                if (vals[i].isEmpty()) {
                    emptyIdx = idxs[i];
                } else if (vals[i].equals(letra)) {
                    countLetra++;
                }
            }

            // Si hay dos de 'letra' y una vacía, esa vacía gana
            if (countLetra == 2 && emptyIdx != -1) {
                return emptyIdx;
            }
        }

        return -1;
    }

    /** Resalta visualmente una casilla como sugerencia de jugada ganadora. */
    private void highlightHint(int idx) {
        if (idx < 0 || idx >= botones.length) return;
        JButton b = botones[idx];
        if (b.isEnabled() && b.getText().trim().isEmpty()) {
            b.setBackground(HINT_BG);
            b.setBorder(new LineBorder(HINT_BORDER, 2));
            b.setToolTipText("Jugada ganadora aquí");
        }
    }

    /** Limpia todos los resaltados de sugerencia. */
    private void clearHints() {
        for (JButton b : botones) {
            // Solo limpiar si es hint (no tocar verde de victoria)
            if (HINT_BG.equals(b.getBackground())) {
                b.setBackground(Color.WHITE);
                b.setBorder(new LineBorder(Color.LIGHT_GRAY, 1));
                b.setToolTipText(null);
            }
        }
    }
}