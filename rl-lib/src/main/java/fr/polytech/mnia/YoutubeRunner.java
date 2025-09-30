package fr.polytech.mnia;

/*
 * This class illustrates the execution of YouTube.mch
 */
public class YoutubeRunner extends Runner {
    /*
     * The constructor launches ProB on the YouTube.mch machine
     * and initializes the machine
     */
    public YoutubeRunner() throws Exception {
        super("/Simple/Youtube.mch");
        this.initialise();
    }

    /*
     * The execSequence method gives an example of step-by-step interaction with the animator.
     * At each step, it displays the state and the transitions
     * that can be triggered in this state.
     */
    public void execSequence() throws Exception {
    // Here we start by choosing Tutoriel_Python
        this.state = state.perform("choose", "vv = Tutoriel_Python").explore();
        System.out.println("Evaluation : " + this.state.eval("duration"));
        animator.printState(state);
        animator.printActions(state.getOutTransitions());

    // Then we choose Musique_populaire
        this.state = state.perform("choose", "vv = Musique_populaire").explore();
        System.out.println("Evaluation : " + this.state.eval("duration"));
        animator.printState(state);
        animator.printActions(state.getOutTransitions());

    // Then we choose Gaming
        this.state = state.perform("choose", "vv = Gaming").explore();
        System.out.println("Evaluation : " + this.state.eval("duration"));
        animator.printState(state);
        animator.printActions(state.getOutTransitions());

    // Then we choose Vlog_de_voyage
        this.state = state.perform("choose", "vv = Vlog_de_voyage").explore();
        System.out.println("Evaluation : " + this.state.eval("duration"));
        animator.printState(state);
        animator.printActions(state.getOutTransitions());

    // Here we explore transition number 1 (example)
        this.showTransition(state.getOutTransitions().get(1));
    }
}
