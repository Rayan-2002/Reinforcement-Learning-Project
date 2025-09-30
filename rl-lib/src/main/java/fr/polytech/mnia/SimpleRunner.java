package fr.polytech.mnia;

/*
 * This class illustrates the execution of SimpleRL.mch
 */
public class SimpleRunner extends Runner{
    /*
     * The constructor launches ProB on the SimpleRL.mch machine
     * and initializes the machine
     */
    public SimpleRunner() throws Exception{
        super("/Simple/SimpleRL.mch") ;
        this.initialise(); ; 
    } 

    /*
     * The execSequence method gives an example of step-by-step interaction with the animator.
     * At each step, it displays the state and the transitions
     * that can be triggered in this state.
     */
    public void execSequence() throws Exception {        
        // Here we start the animation
        this.state = state.perform("choose", "film = A").explore() ;
        System.out.println("Evaluation : " + this.state.eval("res"));
        animator.printState(state) ;
        animator.printActions(state.getOutTransitions()) ;

        state = state.perform("choose", "film = B").explore() ;
        System.out.println("Evaluation : " + this.state.eval("res"));
        animator.printState(state) ;
        animator.printActions(state.getOutTransitions()) ;

        state = state.perform("choose", "film = C").explore() ;
        System.out.println("Evaluation : " + this.state.eval("res"));
        animator.printState(state) ;
        animator.printActions(state.getOutTransitions()) ;

        state = state.perform("choose", "film = A").explore() ;
        System.out.println("Evaluation : " + this.state.eval("res"));
        animator.printState(state) ;
        animator.printActions(state.getOutTransitions()) ;

    // here we explore the transition at index 2
    this.showTransition(state.getOutTransitions().get(2));
    }

    
}
