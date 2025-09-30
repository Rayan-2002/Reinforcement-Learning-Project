package fr.polytech.mnia.agent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import fr.polytech.mnia.Evironnement;
import fr.polytech.mnia.reward.YouTubeRewardFunction;
import de.prob.statespace.State;
import de.prob.statespace.Transition;

/**
 * EpsilonGreedyAgent.java
 *
 * Implementation of a reinforcement learning agent using the Epsilon-Greedy strategy.
 * 
 * The agent chooses an action at random with probability ε (exploration),
 * or selects the best known action with probability 1-ε (exploitation).
 * 
 * Example usage:
 * Agent agent = new EpsilonGreedyAgent(0.1);
 * agent.train(env, 1000, true);
 */
public class EpsilonGreedyAgent implements Agent {

    private final double epsilon;
    private final Map<String, Double> estimates = new HashMap<>();
    private final Map<String, Integer> counts = new HashMap<>();
    private final Random random = new Random();
    private final List<Double> rewards = new ArrayList<>();
    private final List<String> actionsChosen = new ArrayList<>();

    /**
     * Constructs an Epsilon-Greedy agent with a probability ε of exploration.
     *
     * @param epsilon value of ε between 0 and 1 (e.g., 0.1 for 10% exploration)
     *
     *                Example:
     *                EpsilonGreedyAgent agent = new EpsilonGreedyAgent(0.1);
     */
    public EpsilonGreedyAgent(double epsilon) {
        this.epsilon = epsilon;
    }

    /**
     * Trains the agent in a given environment for a fixed number of steps.
     *
     * @param env     the learning environment (instance of Evironnement)
     * @param nbSteps the number of training steps
     * @param verbose true for detailed display, false for silent execution
     * @throws Exception in case of an error during a transition
     *
     *                   Example:
     *                   agent.train(env, 500, true);
     */
    @Override
    public void train(Evironnement env, int nbSteps, boolean verbose) throws Exception {
        for (int episode = 0; episode < nbSteps; episode++) {
            State state = env.getInitialState();
            List<Transition> actions = env.getActions();

            Transition chosen;
            if (random.nextDouble() < epsilon) {
                // Exploration
                chosen = actions.get(random.nextInt(actions.size()));
            } else {
                // Exploitation
                chosen = bestAction(actions);
            }

            if (env.getRewardFunction() instanceof YouTubeRewardFunction) {
                ((YouTubeRewardFunction) env.getRewardFunction()).updateChosenVideo(chosen);
            }

            env.runAction(chosen);
            state = env.getState();

            double reward = env.getReward(state);
            rewards.add(reward);
            actionsChosen.add(chosen.getParameterPredicate());

            if (verbose) {
                System.out.println("Evaluation : " + state.eval(env.getRewardVariable()));
                System.out.println("State ID : " + state.getId());
                env.getAnimator().printState(state);
                env.getAnimator().printActions(env.getActions());
                System.out.println();
            }

            String key = getActionKey(chosen);
            counts.compute(key, (k, v) -> v == null ? 1 : v + 1);
            estimates.compute(key, (k, oldEstimate) -> {
                int n = counts.get(key);
                if (oldEstimate == null) oldEstimate = 0.0;
                return oldEstimate + (1.0 / n) * (reward - oldEstimate);
            });
        }
    }

    /**
     * Selects the best action according to the accumulated reward estimates.
     *
     * @param actions list of possible actions
     * @return the action with the best estimated value
     *
     *         Example:
     *         Transition bestAction = agent.bestAction(availableActions);
     */
    private Transition bestAction(List<Transition> actions) {
        return Collections.max(actions, Comparator.comparingDouble(a -> estimates.getOrDefault(getActionKey(a), 0.0)));
    }
    private String getActionKey(Transition action) {
        return action.getName() + action.getParameterPredicate();
    }

    /**
     * Returns the list of rewards obtained during training.
     *
     * @return list of rewards (Double)
     *
     *         Example:
     *         List<Double> rewards = agent.getRewards();
     */
    @Override
    public List<Double> getRewards() {
        return rewards;
    }

    /**
     * Returns the list of actions chosen by the agent during training.
     *
     * @return list of actions chosen (String)
     *
     *         Example:
     *         List<String> actions = agent.getActionsChosen();
     */
    @Override
    public List<String> getActionsChosen() {
        return actionsChosen;
    }
}
