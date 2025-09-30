package fr.polytech.mnia.agent;

import fr.polytech.mnia.Evironnement;
import de.prob.statespace.State;
import de.prob.statespace.Transition;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ValueIterationAgent.java
 *
 * Implementation of an agent using the Value Iteration algorithm for a deterministic MDP.
 *
 * This agent is fully generic and works with SimpleRL, YouTube, and TicTacToe.
 * It computes the optimal value of states before simulating an optimal trajectory.
 * 
 * Example usage:
 * Agent agent = new ValueIterationAgent(0.9, 0.01);
 * agent.train(env, 1000, true);
 */
public class ValueIterationAgent implements Agent {

    private final double gamma;
    private final double theta;
    private final Map<State, Double> V = new HashMap<>();
    private final List<Double> rewards = new ArrayList<>();
    private final List<String> actionsChosen = new ArrayList<>();

    /**
     * Constructs a Value Iteration agent with the specified parameters.
     *
     * @param gamma discount factor (between 0 and 1)
     * @param theta convergence threshold (small positive number)
     *
     *              Example:
     *              ValueIterationAgent agent = new ValueIterationAgent(0.95, 0.01);
     */
    public ValueIterationAgent(double gamma, double theta) {
        this.gamma = gamma;
        this.theta = theta;
    }

    /**
     * Trains the agent using Value Iteration for a limited number of steps.
     *
     * @param env     working environment
     * @param nbSteps maximum number of iterations before stopping
     * @param verbose true to display steps, false otherwise
     * @throws Exception in case of an error during execution
     *
     *                   Example:
     *                   agent.train(env, 500, true);
     */
    @Override
    public void train(Evironnement env, int nbSteps, boolean verbose) throws Exception {
        State initialState = env.getInitialState();
        explore(initialState, env);

        int steps = 0;
        boolean converged;

        do {
            converged = true;
            for (State s : V.keySet()) {
                if (env.isTerminal(s)) {
                    V.put(s, env.getReward(s));
                    continue;
                }
                double maxQ = Double.NEGATIVE_INFINITY;
                for (Transition t : env.getActions(s)) {
                    State next = t.getDestination().explore();
                    double reward = env.getReward(next);
                    double q = reward + gamma * V.getOrDefault(next, 0.0);
                    if (q > maxQ) {
                        maxQ = q;
                    }
                }
                double delta = Math.abs(maxQ - V.getOrDefault(s, 0.0));
                if (delta > theta) {
                    converged = false;
                }
                V.put(s, maxQ);
            }
            steps++;
            if (steps >= nbSteps)
                break;
        } while (!converged);

    // After Value Iteration: simulation of the optimal policy
        env.reset();
        State state = env.getInitialState();

        while (!env.isTerminal(state)) {
            List<Transition> actions = env.getActions(state);
            if (actions.isEmpty())
                break;

            Transition bestAction = Collections.max(actions, Comparator.comparingDouble(t -> {
                State next = t.getDestination().explore();
                double reward = env.getReward(next);
                return reward + gamma * V.getOrDefault(next, 0.0);
            }));

            actionsChosen.add(bestAction.getParameterPredicate());

            env.runAction(bestAction);
            State nextState = env.getState();
            double reward = env.getReward(nextState);
            rewards.add(reward);

            state = nextState;
        }
    }

    /**
     * Recursively explores all states accessible from the given state.
     *
     * @param state starting state
     * @param env   environment used to retrieve transitions
     *
     *              Example:
     *              agent.explore(initialState, env);
     */
    private void explore(State state, Evironnement env) {
        if (V.containsKey(state))
            return;
        V.put(state, 0.0);
        for (Transition t : env.getActions(state)) {
            explore(t.getDestination().explore(), env);
        }
    }

    /**
     * Returns the list of rewards obtained during the simulation.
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
     * Returns the list of actions chosen during the simulation.
     *
     * @return list of actions (String)
     *
     *         Example:
     *         List<String> actions = agent.getActionsChosen();
     */
    @Override
    public List<String> getActionsChosen() {
        return actionsChosen;
    }
}
