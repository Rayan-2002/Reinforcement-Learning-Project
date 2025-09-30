package fr.polytech.mnia.tictactoe;

import fr.polytech.mnia.Evironnement;
import de.prob.statespace.State;
import de.prob.statespace.Transition;

import java.util.List;
import java.util.Random;

/**
 * TicTacToeEpisodeManager.java
 *
 * Utility class to manage a complete episode of TicTacToe.
 * 
 * Features:
 * - Player 0 is controlled by the agent
 * - Player 1 plays randomly
 * 
 * Used to simulate and observe the progress of TicTacToe games.
 * 
 * Example usage:
 * TicTacToeEpisodeManager manager = new TicTacToeEpisodeManager(env);
 * manager.playEpisode(true, true);
 */
public class TicTacToeEpisodeManager {

    private final Evironnement env;
    private final Random random = new Random();

    /**
     * Constructs a TicTacToe episode manager for a given environment.
     *
     * @param env TicTacToe environment
     *
     *            Example:
     *            TicTacToeEpisodeManager manager = new TicTacToeEpisodeManager(env);
     */
    public TicTacToeEpisodeManager(Evironnement env) {
        this.env = env;
    }

    /**
     * Runs a complete episode of TicTacToe.
     *
     * @param agentIsPlaying true if the agent should play (as player 0), false to only observe
     * @param verbose        true for detailed display after each move, false otherwise
     * @throws Exception in case of an error during execution
     *
     *                   Example:
     *                   manager.playEpisode(true, true);
     */
    public void playEpisode(boolean agentIsPlaying, boolean verbose) throws Exception {
        State state = env.getInitialState();

        String win0 = state.eval("win(0)").toString();
        String win1 = state.eval("win(1)").toString();

        while (win0.equals("FALSE") && win1.equals("FALSE") && !env.getActions().isEmpty()) {
            String turn = state.eval("turn").toString().trim();

            if (turn.equals("0")) {
                if (agentIsPlaying) {
                    List<Transition> actions = env.getActions();
                    Transition chosen = chooseBestAction(actions); // Par défaut : aléatoire
                    env.runAction(chosen);

                    if (verbose) {
                        System.out.println("Agent joue : " + chosen.getName() + " " + chosen.getParameterPredicate());
                        prettyPrintGrid();
                    }
                }
            } else {
                List<Transition> actions = env.getActions();
                Transition randomMove = actions.get(random.nextInt(actions.size()));
                env.runAction(randomMove);

                if (verbose) {
                    System.out.println("Joueur 1 joue (aléatoire) : " + randomMove.getName() + " "
                            + randomMove.getParameterPredicate());
                    prettyPrintGrid();
                }
            }

            // Mise à jour des états
            state = env.getState();
            win0 = state.eval("win(0)").toString();
            win1 = state.eval("win(1)").toString();
        }

        if (verbose) {
            System.out.println("\nFin de la partie : ");
            System.out.println("win(0) = " + win0);
            System.out.println("win(1) = " + win1);
            prettyPrintGrid();
        }
    }

    /**
     * Chooses the best action to perform for player 0.
     * (Currently, the choice is made randomly among the available actions.)
     *
     * @param actions list of possible actions
     * @return chosen action
     *
     *         Example:
     *         Transition choice = manager.chooseBestAction(availableActions);
     */
    private Transition chooseBestAction(List<Transition> actions) {
        return actions.get(random.nextInt(actions.size()));
    }

    /**
     * Displays the current TicTacToe grid in the console.
     *
     * Example:
     * manager.prettyPrintGrid();
     */
    public void prettyPrintGrid() {
        String input = env.getState().eval("square").toString();
        String[][] board = { { " ", " ", " " }, { " ", " ", " " }, { " ", " ", " " } };

        input = input.replaceAll("[^0-9↦,]", "");
        String[] entries = input.split(",");

        for (String entry : entries) {
            if (entry.isEmpty())
                continue;
            String[] parts = entry.split("↦");
            int row = Integer.parseInt(parts[0]) - 1;
            int col = Integer.parseInt(parts[1]) - 1;
            String value = parts[2];
            board[row][col] = value;
        }

        for (int i = 0; i < 3; i++) {
            System.out.println(" " + board[i][0] + " | " + board[i][1] + " | " + board[i][2]);
            if (i < 2)
                System.out.println("---+---+---");
        }
    }
}
