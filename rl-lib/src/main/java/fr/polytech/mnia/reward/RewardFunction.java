package fr.polytech.mnia.reward;

import de.prob.statespace.State;

/**
 * RewardFunction.java
 *
 * Generic interface to define a reward function in a given environment.
 * 
 * This interface allows you to:
 * - compute the reward of a state
 * - check if a state is terminal (end of an episode)
 *
 * Example usage:
 * public class MyRewardFunction implements RewardFunction {
 *   public double getReward(State state) { ... }
 *   public boolean isTerminal(State state) { ... }
 * }
 */
public interface RewardFunction {

    /**
     * Evaluates and returns the reward associated with a given state.
     *
     * @param state the state for which the reward should be evaluated
     * @return reward associated with the state, as a double
     *
     *         Example:
     *         double reward = rewardFunction.getReward(currentState);
     */
    double getReward(State state);

    /**
     * Indicates if the given state is a terminal state (i.e., the end of an episode).
     *
     * @param state the state to check
     * @return true if the state is terminal, false otherwise
     *
     *         Example:
     *         if (rewardFunction.isTerminal(currentState)) { ... }
     */
    boolean isTerminal(State state);
}
