package fr.polytech.mnia.agent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import fr.polytech.mnia.Evironnement;
import fr.polytech.mnia.reward.YouTubeRewardFunction;
import de.prob.statespace.State;
import de.prob.statespace.Transition;

/**
 * UCBAgent.java
 *
 * Implementation of an agent using the UCB (Upper Confidence Bound) algorithm
 * for reinforcement learning.
 * 
 * The agent chooses its actions by balancing exploitation and exploration
 * based on the reward estimate and the level of uncertainty.
 * 
 * Example usage:
 * Agent agent = new UCBAgent();
 * agent.train(env, 1000, true);
 */
public class UCBAgent implements Agent {

    private final Map<String, Double> estimates = new HashMap<>();
    private final Map<String, Integer> counts = new HashMap<>();
    private final List<Double> rewards = new ArrayList<>();
    private final List<String> actionsChosen = new ArrayList<>();

    /**
     * Trains the agent in a given environment for a fixed number of steps.
     *
     * @param env     the learning environment
     * @param nbSteps number of actions (steps) to perform
     * @param verbose true for detailed display, false for silent execution
     * @throws Exception in case of a problem during training
     *
     *                   Example:
     *                   agent.train(env, 1000, false);
     */
    @Override
    public void train(Evironnement env, int nbSteps, boolean verbose) throws Exception {
        int totalActions = 0;
        for (int episode = 0; episode < nbSteps; episode++) {
            State state = env.getInitialState();
            List<Transition> actions = env.getActions();

            Transition chosen = ucbSelect(actions, totalActions);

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

            totalActions++;
        }
    }

    /**
     * Selects an action among the available ones using the UCB formula.
     *
     * @param actions list of possible actions
     * @param total   total number of actions performed so far
     * @return action chosen according to the UCB strategy
     *
     *         Example:
     *         Transition bestAction = agent.ucbSelect(availableActions, totalActions);
     */
    private Transition ucbSelect(List<Transition> actions, int total) {
        Transition best = null;
        double bestValue = Double.NEGATIVE_INFINITY;
        for (Transition t : actions) {
            double value = ucbValue(t, total);
            if (best == null || value > bestValue) {
                best = t;
                bestValue = value;
            }
        }
        return best;
    }

    /**
     * Computes the UCB value of an action.
     *
     * @param action action to evaluate
     * @param total  total number of actions performed
     * @return computed UCB value
     *
     *         Example:
     *         double ucbValue = agent.ucbValue(action, totalActions);
     */
    private double ucbValue(Transition action, int total) {
        String key = getActionKey(action);
        double mean = estimates.getOrDefault(key, 0.0);
        int n = counts.getOrDefault(key, 0) + 1;
        return mean + Math.sqrt(2 * Math.log(Math.max(1, total)) / n);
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
     * Returns the list of actions chosen during training.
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
