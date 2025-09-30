package fr.polytech.mnia.reward;

import de.prob.statespace.State;

/**
 * SimpleRewardFunction.java
 *
 * Specific reward function for the SimpleRL environment.
 * 
 * Features:
 * - Returns 1.0 if the user makes a good choice (OK), otherwise 0.0.
 * - Each action leads directly to a terminal state.
 *
 * Example usage:
 * RewardFunction rewardFunction = new SimpleRewardFunction();
 * double r = rewardFunction.getReward(state);
 * boolean terminal = rewardFunction.isTerminal(state);
 */
public class SimpleRewardFunction implements RewardFunction {

    /**
     * Computes the reward associated with the given state.
     *
     * @param state the state to evaluate
     * @return 1.0 if the "res" attribute equals "OK", otherwise 0.0
     *
     *         Example:
     *         double reward = rewardFunction.getReward(state);
     */
    @Override
    public double getReward(State state) {
        String res = state.eval("res").toString();
        if (res.equals("OK")) {
            return 1.0; // Bon choix : récompense 1
        } else {
            return 0.0; // Mauvais choix : récompense 0
        }
    }

    /**
     * Determines if the state is a terminal state.
     *
     * @param state the state to check
     * @return always true in SimpleRL (each action leads to a final state)
     *
     *         Example:
     *         boolean isTerminal = rewardFunction.isTerminal(state);
     */
    @Override
    public boolean isTerminal(State state) {
        return true;
    }
}
