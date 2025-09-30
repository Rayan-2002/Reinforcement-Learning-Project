package fr.polytech.mnia;

/**
 * Runner for the TicTacToe B machine.
 * Allows animating a game by executing random moves,
 * while displaying the state of the board.
 */
public class TicTacToeRunner extends Runner {

    /**
     * Constructor: loads and initializes the tictac.mch B machine.
     */
    public TicTacToeRunner() {
        super("/TicTacToe/tictac.mch");
        this.initialise();
    }

    /**
     * Executes a sequence of random moves
     * until a player wins or the board is full.
     * Displays the board and win states after each move.
     */
    public void execSequence() throws Exception {
        String win1 = state.eval("win(1)").toString();
        String win0 = state.eval("win(0)").toString();

        while (win1.equals("FALSE") && win0.equals("FALSE") && !state.getOutTransitions().isEmpty()) {
            state = state.anyOperation(null).explore();
            win1 = state.eval("win(1)").toString();
            win0 = state.eval("win(0)").toString();
            this.prettyPrintTicTacToe();

            System.out.println("\nResults:");
            System.out.println("win(1) = " + win1);
            System.out.println("win(0) = " + win0 + "\n");
        }
    }

    /**
     * Displays the game board in a human-readable format.
     */
    private void prettyPrintTicTacToe() {
        String input = state.eval("square").toString();

        // 3x3 board filled with spaces by default
        String[][] board = { { " ", " ", " " }, { " ", " ", " " }, { " ", " ", " " } };

        // Extract values: keep only digits and separators
        input = input.replaceAll("[^0-9\u21a6,]", "");
        String[] entries = input.split(",");

        for (String entry : entries) {
            if (entry.isEmpty()) continue;
            String[] parts = entry.split("\u21a6");
            if (parts.length < 3) continue; // skip malformed entries
            try {
                int row = Integer.parseInt(parts[0]) - 1; // Convert to index (0-2)
                int col = Integer.parseInt(parts[1]) - 1;
                String value = parts[2]; // Value (0 or 1)
                if (row >= 0 && row < 3 && col >= 0 && col < 3) {
                    board[row][col] = value;
                }
            } catch (NumberFormatException e) {
                // Skip invalid entries
                continue;
            }
        }

        // Display the board
        for (int i = 0; i < 3; i++) {
            System.out.println(" " + board[i][0] + " | " + board[i][1] + " | " + board[i][2]);
            if (i < 2)
                System.out.println("---+---+---");
        }
    }
}
