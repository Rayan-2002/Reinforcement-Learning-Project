package fr.polytech.mnia.reward;

import de.prob.statespace.Transition;
import de.prob.statespace.State;

/**
 * YouTubeRewardFunction.java
 *
 * Specific reward function for the YouTube environment.
 * 
 * Features:
 * - The reward depends on the chosen video.
 * - The environment has no terminal states (simulates an infinite stream of videos).
 * 
 * Example usage:
 * RewardFunction rewardFunction = new YouTubeRewardFunction();
 * rewardFunction.updateChosenVideo(transition);
 * double r = rewardFunction.getReward(state);
 * boolean terminal = rewardFunction.isTerminal(state);
 */
public class YouTubeRewardFunction implements RewardFunction {

    private String lastChosenVideo = null;

    /**
     * Updates the last chosen video from a performed transition.
     *
     * @param t performed transition (normally "choose")
     *
     *          Example:
     *          rewardFunction.updateChosenVideo(transition);
     */
    public void updateChosenVideo(Transition t) {
        if (t.getName().equals("choose")) {
            String params = t.getParameterPredicate();
            if (params != null && params.contains("vv =")) {
                lastChosenVideo = params.split("=")[1].trim();
            }
        }
    }

    /**
     * Computes the reward associated with the last chosen video.
     *
     * @param state current state (used for compatibility, but only lastChosenVideo is used)
     * @return reward between 0 and 1 depending on the interest of the video
     *
     *         Example:
     *         double reward = rewardFunction.getReward(state);
     */
    @Override
    public double getReward(State state) {
        if (lastChosenVideo == null) {
            return 0.0;
        }

        switch (lastChosenVideo) {
            case "Gaming":
                return 1.0;
            case "Musique_populaire":
                return 0.8;
            case "Tutoriel_Python":
                return 0.6;
            case "Vlog_de_voyage":
                return 0.2;
            default:
                return 0.0;
        }
    }

    /**
     * Indicates if the state is terminal.
     *
     * @param state current state
     * @return always false because YouTube models an infinite stream
     *
     *         Example:
     *         boolean terminal = rewardFunction.isTerminal(state);
     */
    @Override
    public boolean isTerminal(State state) {
        return false;
    }
}
