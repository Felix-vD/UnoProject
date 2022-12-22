package Server.Game.View.Contract;

public interface UI {

    /**
     * Accepts a parameter (String message) and prints it to Standard Output.
     * @param message of type String.
     */
    void message(String message);

    /**
     * Accepts a parameter (String message) and prints it to Standard Output.
     * @param message of type String.
     */
    void messageWarning(String message);

    /**
     * Accepts a parameter (String message) and prints it to Standard Output.
     * @param message of type String.
     */
    void messageError(String message);

    /**
     * Accepts a parameter (Object object) and prints the state to Standard Output.
     * @param object of type String.
     */
    void printObjectState(Object object);
}
