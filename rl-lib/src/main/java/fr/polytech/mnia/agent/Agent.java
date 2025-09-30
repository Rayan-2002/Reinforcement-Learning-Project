package fr.polytech.mnia.agent;

import fr.polytech.mnia.Evironnement;
import java.util.List;

/**
 * Agent.java
 *
 * This interface defines the basic behavior for any reinforcement agent.
 * 
 * Each agent must be able to:
 * - train in a given environment
 * - retrieve the list of rewards accumulated during training
 * - retrieve the list of actions chosen during training
 * 
 * Example usage:
 * public class MyAgent implements Agent {
 * // Implementations of the methods here
 * }
 */
public interface Agent {

    /**
     * Trains the agent in a given environment.
     *
     * @param env     the environment in which the agent operates (e.g., a game or an optimization problem)
     * @param nbSteps the number of steps (actions) during which the agent should train
     * @param verbose if true, displays training details at each step; if false, silent mode
     * @throws Exception in case of an error during execution (e.g., if an action is invalid)
     *
     *                   Example usage:
     *                   agent.train(myEnvironment, 1000, true);
     */
    void train(Evironnement env, int nbSteps, boolean verbose) throws Exception;

    /**
     * Returns the list of rewards obtained by the agent during training.
     *
     * @return a list of rewards (each element is a Double representing the reward for a step)
     *
     *         Example usage:
     *         List<Double> rewards = agent.getRewards();
     */
    List<Double> getRewards();

    /**
     * Returns the list of actions chosen by the agent during training.
     *
     * @return a list of strings representing the actions chosen
     *
     *         Example usage:
     *         List<String> actions = agent.getActionsChosen();
     */
    List<String> getActionsChosen();
}
