package fr.polytech.mnia.reward;

import de.prob.animator.domainobjects.AbstractEvalResult;
import de.prob.statespace.State;

/**
 * TicTacToeRewardFunction.java
 *
 * Specific reward function for the TicTacToe environment.
 * 
 * Features:
 * - +1 if player 0 wins
 * - -1 if player 1 wins
 * - 0 for a draw
 * - -0.25 if the game is still ongoing
 *
 * Example usage:
 * RewardFunction rewardFunction = new TicTacToeRewardFunction();
 * double r = rewardFunction.getReward(state);
 * boolean terminal = rewardFunction.isTerminal(state);
 */
public class TicTacToeRewardFunction implements RewardFunction {

    /**
     * Computes the reward associated with the given game state.
     *
     * @param state game state to evaluate
     * @return the reward:
     *         - 1.0 if 0 wins
     *         - -1.0 if 1 wins
     *         - 0.0 for a draw
     *         - -0.25 if the game is still ongoing
     *
     *         Example:
     *         double reward = rewardFunction.getReward(state);
     */
    @Override
    public double getReward(State state) {
        String win1 = state.eval("win(1)").toString();
        String win0 = state.eval("win(0)").toString();
        int numSquares = getCardinality(state);

        if (win0.equals("TRUE")) {
            return 1.0; // 0 gagne
        } else if (win1.equals("TRUE")) {
            return -1.0; // 1 gagne
        } else if (numSquares == 9) {
            return 0.0; // Match nul
        } else {
            return -0.25; // Partie en cours
        }
    }

    /**
     * Checks if the state corresponds to a terminal state (end of game).
     *
     * @param state state to check
     * @return true if a player has won or it's a draw, false otherwise
     *
     *         Example:
     *         boolean isTerminal = rewardFunction.isTerminal(state);
     */
    @Override
    public boolean isTerminal(State state) {
        String win1 = state.eval("win(1)").toString();
        String win0 = state.eval("win(0)").toString();
        int numSquares = getCardinality(state);

        return win0.equals("TRUE") || win1.equals("TRUE") || numSquares == 9;
    }

    /**
     * Returns the number of squares played in the given state (cardinality of dom(square)).
     *
     * @param state game state
     * @return number of occupied squares
     *
     *         Example:
     *         int nbCases = rewardFunction.getCardinality(state);
     */
    private int getCardinality(State state) {
        try {
            AbstractEvalResult result = state.eval("card(dom(square))");
            String value = result.toString().trim();
            return Integer.parseInt(value);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse card(dom(square)) result", e);
        }
    }
}
