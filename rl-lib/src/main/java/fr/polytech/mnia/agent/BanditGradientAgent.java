package fr.polytech.mnia.agent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import fr.polytech.mnia.Evironnement;
import fr.polytech.mnia.reward.YouTubeRewardFunction;
import de.prob.statespace.State;
import de.prob.statespace.Transition;

/**
 * BanditGradientAgent.java
 *
 * Implementation of a reinforcement agent based on the Bandit Gradient algorithm.
 *
 * The agent dynamically adjusts its preferences for each action based on the rewards obtained,
 * following a selection policy based on the Softmax function.
 * 
 * Example usage:
 * Agent agent = new BanditGradientAgent(0.1);
 * agent.train(env, 1000, true);
 */
public class BanditGradientAgent implements Agent {

    private final double alpha;
    private final Map<String, Double> preferences = new HashMap<>();
    private final Random random = new Random();

    private final List<Double> rewards = new ArrayList<>();
    private final List<String> actionsChosen = new ArrayList<>();

    /**
     * Constructs a Bandit Gradient agent with a given learning rate.
     *
     * @param alpha the learning rate used to adjust preferences (e.g., 0.1)
     *
     *              Example:
     *              BanditGradientAgent agent = new BanditGradientAgent(0.05);
     */
    public BanditGradientAgent(double alpha) {
        this.alpha = alpha;
    }

    /**
     * Trains the agent in an environment for a given number of steps.
     *
     * @param env     the environment (instance of Evironnement) where the agent acts
     * @param nbSteps number of episodes (steps) of training
     * @param verbose true for detailed display of states and actions, false for silent mode
     * @throws Exception in case of a problem during a transition or evaluation
     *
     *                   Example:
     *                   agent.train(env, 500, true);
     */
    @Override
    public void train(Evironnement env, int nbSteps, boolean verbose) throws Exception {
        for (int episode = 0; episode < nbSteps; episode++) {
            State state = env.getInitialState();
            List<Transition> actions = env.getActions();

            Transition chosen = softmaxSample(actions);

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
                System.out.println("State ID :" + state.getId());
                env.getAnimator().printState(state);
                env.getAnimator().printActions(env.getActions());
            }

            for (Transition t : actions) {
                String key = t.getName() + t.getParameterPredicate();
                double prob = softmaxProbability(t, actions);
                double update = alpha * (reward - baseline()) * ((t.equals(chosen) ? 1 : 0) - prob);
                preferences.put(key, preferences.getOrDefault(key, 0.0) + update);
            }
        }
    }

    /**
     * Selects an action among the available actions according to a Softmax distribution.
     *
     * @param actions list of possible actions
     * @return an action randomly chosen according to the Softmax probability
     *
     *         Example:
     *         Transition action = agent.softmaxSample(availableActions);
     */
    private Transition softmaxSample(List<Transition> actions) {
        double total = actions.stream()
                .mapToDouble(a -> Math.exp(preferences.getOrDefault(a.getName() + a.getParameterPredicate(), 0.0)))
                .sum();
        double r = random.nextDouble() * total;
        double sum = 0.0;
        for (Transition a : actions) {
            sum += Math.exp(preferences.getOrDefault(a.getName() + a.getParameterPredicate(), 0.0));
            if (r <= sum) {
                return a;
            }
        }
        return actions.get(actions.size() - 1);
    }

    /**
     * Computes the Softmax probability associated with an action among all available actions.
     *
     * @param action  the action for which we want the probability
     * @param actions list of possible actions
     * @return the Softmax probability of the action
     *
     *         Example:
     *         double prob = agent.softmaxProbability(myAction, availableActions);
     */
    private double softmaxProbability(Transition action, List<Transition> actions) {
        double numerator = Math.exp(preferences.getOrDefault(action.getName() + action.getParameterPredicate(), 0.0));
        double denominator = actions.stream()
                .mapToDouble(a -> Math.exp(preferences.getOrDefault(a.getName() + a.getParameterPredicate(), 0.0)))
                .sum();
        return numerator / denominator;
    }

    /**
     * Returns the value of the baseline (average reward used in the Bandit Gradient algorithm).
     *
     * @return 0.0 (constant baseline in this implementation)
     *
     *         Example:
     *         double base = agent.baseline();
     */
    private double baseline() {
        return 0.0;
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
