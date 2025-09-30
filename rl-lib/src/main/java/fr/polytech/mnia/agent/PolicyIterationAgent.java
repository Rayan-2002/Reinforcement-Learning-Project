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
import java.util.Random;

/**
 * PolicyIterationAgent.java
 *
 * Implementation of an agent using the Policy Iteration algorithm for a deterministic MDP.
 * 
 * This agent is fully generic and works with environments like SimpleRL, YouTube, or TicTacToe.
 * It explores the state space to estimate the best policy, then executes this policy.
 * 
 * Example usage:
 * Agent agent = new PolicyIterationAgent(0.9);
 * agent.train(env, 1000, true);
 */
public class PolicyIterationAgent implements Agent {

    private final double gamma;
    private final Map<State, Transition> policy = new HashMap<>();
    private final Map<State, Double> V = new HashMap<>();
    private final List<Double> rewards = new ArrayList<>();
    private final List<String> actionsChosen = new ArrayList<>();
    private final Random random = new Random();

    /**
     * Constructs a Policy Iteration agent with a given discount factor.
     *
     * @param gamma discount factor (0 ≤ gamma ≤ 1), controls the importance of future rewards
     *
     *              Example:
     *              PolicyIterationAgent agent = new PolicyIterationAgent(0.95);
     */
    public PolicyIterationAgent(double gamma) {
        this.gamma = gamma;
    }

    /**
     * Trains the agent in an environment using Policy Iteration for a maximum number of steps.
     *
     * @param env     the training environment (instance of Evironnement)
     * @param nbSteps maximum number of Policy Iteration steps
     * @param verbose true for detailed display, false for silent execution
     * @throws Exception in case of a problem during transitions or exploration
     *
     *                   Example:
     *                   agent.train(env, 1000, false);
     */
    @Override
    public void train(Evironnement env, int nbSteps, boolean verbose) throws Exception {
        State initialState = env.getInitialState();
        explore(initialState, env);

    // Random initialization of the policy
        for (State s : V.keySet()) {
            List<Transition> actions = env.getActions(s);
            if (!actions.isEmpty()) {
                policy.put(s, actions.get(random.nextInt(actions.size())));
            }
        }

        int steps = 0;
        boolean stable;

        do {
            // Policy Evaluation: updates V(s) for each state
            for (State s : V.keySet()) {
                if (env.isTerminal(s)) {
                    V.put(s, env.getReward(s));
                    continue;
                }
                Transition t = policy.get(s);
                if (t != null && t.getSource().equals(s)) {
                    State next = t.getDestination().explore();
                    double reward = env.getReward(next);
                    V.put(s, reward + gamma * V.getOrDefault(next, 0.0));
                }
            }

            // Policy Improvement: improves the policy by choosing the best action
            stable = true;
            for (State s : V.keySet()) {
                if (env.isTerminal(s))
                    continue;

                Transition oldAction = policy.get(s);
                Transition bestAction = bestAction(env, s);

                if (bestAction != null && !bestAction.equals(oldAction)) {
                    policy.put(s, bestAction);
                    stable = false;
                }
            }

            steps++;
            if (steps >= nbSteps)
                break;
        } while (!stable);

    // Simulation of the final policy
        env.reset();
        State state = env.getInitialState();

        while (!env.isTerminal(state)) {
            Transition action = policy.get(state);
            if (action == null)
                break;

            actionsChosen.add(action.getParameterPredicate());

            env.runAction(action);
            State nextState = env.getState();
            double reward = env.getReward(nextState);
            rewards.add(reward);

            state = nextState;
        }
    }

    /**
     * Recursively explores all states accessible from a given state.
     *
     * @param state the starting state
     * @param env   the exploration environment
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
     * Selects the best action from a given state by maximizing the expected value.
     *
     * @param env the environment
     * @param s   the current state
     * @return the best transition/action
     *
     *         Example:
     *         Transition bestAction = agent.bestAction(env, state);
     */
    private Transition bestAction(Evironnement env, State s) {
        List<Transition> actions = env.getActions(s);
        if (actions.isEmpty()) return null;
        return Collections.max(actions, Comparator.comparingDouble(t -> {
            State next = t.getDestination().explore();
            double reward = env.getReward(next);
            return reward + gamma * V.getOrDefault(next, 0.0);
        }));
    }

    /**
     * Returns the list of rewards obtained during the policy simulation.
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
     * Returns the list of actions chosen during the policy simulation.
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
