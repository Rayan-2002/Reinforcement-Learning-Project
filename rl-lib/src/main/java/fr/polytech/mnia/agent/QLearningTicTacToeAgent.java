package fr.polytech.mnia.agent;

import fr.polytech.mnia.Evironnement;
import fr.polytech.mnia.tictactoe.TicTacToeEpisodeManager;
import de.prob.statespace.State;
import de.prob.statespace.Transition;

import java.util.*;

/**
 * QLearningTicTacToeAgent.java
 *
 * Implementation of an agent using the Q-Learning algorithm specialized for the Tic-Tac-Toe game.
 * 
 * Features:
 * - The agent learns by playing as player 0.
 * - Player 1 plays randomly.
 * - Training is done by a number of complete episodes (matches).
 * 
 * Example usage:
 *     Agent agent = new QLearningTicTacToeAgent(0.5, 0.9, 0.1);
 *     agent.train(env, 1000, true);
 */
public class QLearningTicTacToeAgent implements Agent {

    private final double alpha;
    private final double gamma;
    private final double epsilon;
    private final Map<State, Map<Transition, Double>> Q = new HashMap<>();
    private final Random random = new Random();
    private final List<Double> rewards = new ArrayList<>();
    private final List<String> actionsChosen = new ArrayList<>();

    /**
     * Constructs a Q-Learning agent specialized for Tic-Tac-Toe.
     *
     * @param alpha learning rate (0 ≤ alpha ≤ 1)
     * @param gamma discount factor for future rewards (0 ≤ gamma ≤ 1)
     * @param epsilon probability of random exploration (0 ≤ epsilon ≤ 1)
     *
     * Example:
     *     QLearningTicTacToeAgent agent = new QLearningTicTacToeAgent(0.5, 0.9, 0.1);
     */
    public QLearningTicTacToeAgent(double alpha, double gamma, double epsilon) {
        this.alpha = alpha;
        this.gamma = gamma;
        this.epsilon = epsilon;
    }

    /**
     * Trains the agent in the Tic-Tac-Toe environment for a certain number of episodes.
     *
     * @param env game environment
     * @param nbEpisodes number of training episodes
     * @param verbose true to display game steps, false otherwise
     * @throws Exception in case of an error during execution
     *
     * Example:
     *     agent.train(env, 1000, true);
     */
    @Override
    public void train(Evironnement env, int nbEpisodes, boolean verbose) throws Exception {
        TicTacToeEpisodeManager manager = new TicTacToeEpisodeManager(env);

        for (int episode = 0; episode < nbEpisodes; episode++) {
            env.reset();
            State state = env.getInitialState();

            if (verbose) {
                System.out.println("\n=== Début de l'épisode " + (episode + 1) + " ===");
                manager.prettyPrintGrid();
            }

            while (!env.isTerminal(state)) {
                String turn = state.eval("turn").toString().trim();

                List<Transition> actions = env.getActions(state);
                if (actions.isEmpty())
                    break;

                if (turn.equals("0")) {
                    // Agent's turn (player 0)
                    Transition chosen = chooseAction(state, actions);

                    env.runAction(chosen);
                    State nextState = env.getState();

                    double reward = env.getReward(nextState);
                    updateQValue(state, chosen, reward, nextState);

                    rewards.add(reward);
                    actionsChosen.add(chosen.getParameterPredicate());

                    if (verbose) {
                        System.out.println("\n[Agent 0 joue] : " + chosen.getName() + " " + chosen.getParameterPredicate());
                        manager.prettyPrintGrid();
                    }

                    state = nextState;
                } else {
                    // Player 1's turn (random opponent)
                    Transition randomMove = actions.get(random.nextInt(actions.size()));
                    env.runAction(randomMove);
                    state = env.getState();

                    if (verbose) {
                        System.out.println("\n[Joueur 1 (aléatoire) joue] : " + randomMove.getName() + " " + randomMove.getParameterPredicate());
                        manager.prettyPrintGrid();
                    }
                }
            }

            if (verbose) {
                System.out.println("\n=== Fin de l'épisode " + (episode + 1) + " ===");
                manager.prettyPrintGrid();
            }
        }
    }

    /**
     * Updates the Q value for a (state, action) pair.
     *
     * @param state current state
     * @param action action performed
     * @param reward reward obtained after the action
     * @param nextState next state after the action
     *
     * Example:
     *     agent.updateQValue(state, action, 1.0, nextState);
     */
    private void updateQValue(State state, Transition action, double reward, State nextState) {
        Map<Transition, Double> qMap = Q.computeIfAbsent(state, k -> new HashMap<>());
        double oldQ = qMap.getOrDefault(action, 0.0);
        double nextMaxQ = maxQ(nextState);
        double newQ = oldQ + alpha * (reward + gamma * nextMaxQ - oldQ);
        qMap.put(action, newQ);
    }

    /**
     * Chooses an action according to an ε-Greedy strategy.
     *
     * @param state current state
     * @param actions list of available actions
     * @return chosen action
     *
     * Example:
     *     Transition chosenAction = agent.chooseAction(state, availableActions);
     */
    private Transition chooseAction(State state, List<Transition> actions) {
        if (random.nextDouble() < epsilon) {
            return actions.get(random.nextInt(actions.size()));
        }
        return bestAction(state, actions);
    }

    /**
     * Selects the best action based on the learned Q values.
     *
     * @param state current state
     * @param actions list of available actions
     * @return best estimated action
     *
     * Example:
     *     Transition bestAction = agent.bestAction(state, availableActions);
     */
    private Transition bestAction(State state, List<Transition> actions) {
        Map<Transition, Double> qMap = Q.getOrDefault(state, Collections.emptyMap());
        return Collections.max(actions, Comparator.comparingDouble(a -> qMap.getOrDefault(a, 0.0)));
    }

    /**
     * Returns the best Q value for a given state.
     *
     * @param state current state
     * @return best estimated Q value
     *
     * Example:
     *     double maxQValue = agent.maxQ(state);
     */
    private double maxQ(State state) {
        Map<Transition, Double> qMap = Q.getOrDefault(state, Collections.emptyMap());
        return qMap.values().stream().mapToDouble(v -> v).max().orElse(0.0);
    }

    /**
     * Returns the list of rewards obtained during training.
     *
     * @return list of rewards (Double)
     *
     * Example:
     *     List<Double> rewards = agent.getRewards();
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
     * Example:
     *     List<String> actions = agent.getActionsChosen();
     */
    @Override
    public List<String> getActionsChosen() {
        return actionsChosen;
    }

    /**
     * Computes and returns the optimal path from a given state by following the learned Q-policy.
     *
     * @param startState starting state
     * @param env associated environment
     * @return optimal path as a list of actions
     *
     * Example:
     *     List<String> optimalPath = agent.getOptimalPath(startState, env);
     */
    public List<String> getOptimalPath(State startState, Evironnement env) throws Exception {
        List<String> optimalPath = new ArrayList<>();
        State state = startState;

        while (!env.isTerminal(state)) {
            List<Transition> actions = env.getActions(state);
            if (actions.isEmpty())
                break;

            Transition bestAction = bestAction(state, actions);
            optimalPath.add(bestAction.getParameterPredicate());

            state = bestAction.getDestination().explore();
        }

        return optimalPath;
    }
}
