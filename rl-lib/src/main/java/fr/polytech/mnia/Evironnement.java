package fr.polytech.mnia;

import java.util.List;

import de.prob.statespace.State;
import de.prob.statespace.Transition;
import fr.polytech.mnia.reward.RewardFunction;

/**
 * Evironnement.java
 *
 * Represents the interface between a reinforcement agent and a B model loaded
 * via ProB.
 *
 * It provides:
 * - the current and initial state,
 * - the list of available actions,
 * - the reward associated with a state,
 * - the information about episode termination,
 * - direct access to the ProB animator for display.
 *
 * Example usage:
 * Evironnement env = new Evironnement(runner, rewardFunction, "res");
 * List<Transition> actions = env.getActions();
 * double reward = env.getReward(state);
 */
public class Evironnement {

    // === Fields ===
    private State state; // Current state of the environment
    private final State initial; // Initial state of the environment
    private final RewardFunction rewardFunction; // Specific reward function
    private final MyProb animator; // Direct access to the ProB animator
    private final String rewardVariable; // Name of the reward variable (e.g., "res", "step", etc.)

    // === Constructor ===

    /**
     * Initializes the environment from a Runner and a reward function.
     *
     * @param runner         Runner responsible for initializing the B machine
     * @param rewardFunction Reward function specific to the environment
     * @param rewardVariable Name of the variable to evaluate for rewards
     *
     *                       Example:
     *                       Evironnement env = new Evironnement(runner, new
     *                       SimpleRewardFunction(), "res");
     */
    public Evironnement(Runner runner, RewardFunction rewardFunction, String rewardVariable) {
        this.state = runner.getState();
        this.initial = runner.getInitialState();
        this.rewardFunction = rewardFunction;
        this.animator = runner.animator;
        this.rewardVariable = rewardVariable;
    }

    // === Main methods ===

    /**
     * Applies an action (transition) to the environment and updates the current state.
     *
     * @param t transition to apply
     *
     *          Example:
     *          env.runAction(transition);
     */
    public void runAction(Transition t) {
        state = t.getDestination().explore();
    }

    /**
     * Returns the list of available actions from the current state.
     *
     * @return list of possible transitions
     *
     *         Example:
     *         List<Transition> actions = env.getActions();
     */
    public List<Transition> getActions() {
        return this.state.getOutTransitions();
    }

    /**
     * Returns the list of available actions from a given state.
     *
     * @param s state to explore
     * @return list of possible transitions
     *
     *         Example:
     *         List<Transition> actions = env.getActions(state);
     */
    public List<Transition> getActions(State s) {
        return s.getOutTransitions();
    }

    /**
     * Returns the current state of the environment.
     *
     * @return current state
     *
     *         Example:
     *         State currentState = env.getState();
     */
    public State getState() {
        return this.state;
    }

    /**
     * Returns the initial state of the environment.
     *
     * @return initial state
     *
     *         Example:
     *         State initialState = env.getInitialState();
     */
    public State getInitialState() {
        return this.initial;
    }

    /**
     * Returns the reward associated with a given state.
     *
     * @param s state to evaluate
     * @return reward value
     *
     *         Example:
     *         double reward = env.getReward(state);
     */
    public double getReward(State s) {
        return rewardFunction.getReward(s);
    }

    /**
     * Indicates if a given state is terminal (end of episode).
     *
     * @param s state to test
     * @return true if the state is terminal, false otherwise
     *
     *         Example:
     *         boolean terminal = env.isTerminal(state);
     */
    public boolean isTerminal(State s) {
        return rewardFunction.isTerminal(s);
    }

    /**
     * Returns the ProB animator (MyProb) associated with the environment.
     *
     * @return instance of MyProb
     *
     *         Example:
     *         MyProb animator = env.getAnimator();
     */
    public MyProb getAnimator() {
        return animator;
    }

    /**
     * Returns the name of the reward variable used.
     *
     * @return variable name
     *
     *         Example:
     *         String var = env.getRewardVariable();
     */
    public String getRewardVariable() {
        return rewardVariable;
    }

    /**
     * Returns the reward function associated with the environment.
     *
     * @return reward function
     *
     *         Example:
     *         RewardFunction r = env.getRewardFunction();
     */
    public RewardFunction getRewardFunction() {
        return rewardFunction;
    }

    /**
     * Resets the environment to the initial state.
     *
     * Example:
     * env.reset();
     */
    public void reset() {
        State state = animator.getStateSpace().getRoot();
        Transition setup = state.findTransition(Transition.SETUP_CONSTANTS_NAME);
        if (setup != null) {
            state = setup.getDestination();
        }
        Transition initialise = state.findTransition(Transition.INITIALISE_MACHINE_NAME);
        if (initialise != null) {
            state = initialise.getDestination();
        }
        this.state = state.exploreIfNeeded();
    }
}
