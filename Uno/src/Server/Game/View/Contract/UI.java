package Server.Game.View.Contract;

import Server.Game.Model.ColorSequences;

public interface UI {

    final static String BORDER_WARNING = ColorSequences.CYAN_BOLD + "\n===========================================================================" + ColorSequences.RESET;
    final static String BORDER_INSTRUCTION = ColorSequences.BLUE_BOLD + "\n***************************************************************************" + ColorSequences.RESET;

    /**
     * Accepts a parameter (String message) and prints it to Standard Output.
     * @param message of type String.
     */
    default void message(String message) {
        String output = BORDER_INSTRUCTION + "\n" + message + BORDER_INSTRUCTION;
        System.out.print(output);
    }

    default void messageScanner(String message) {
        String output = BORDER_INSTRUCTION + "\n" + message;
        System.out.print(output);
    }

    /**
     * Accepts a parameter (String message) and prints it to Standard Output.
     * @param message of type String.
     */
    default void messageWarning(String message) {
        String output = BORDER_WARNING + "\n" + message + BORDER_WARNING + "\n";
        System.out.print(output);
    }

    /**
     * Accepts a parameter (Object object) and prints the state to Standard Output.
     * @param object of type String.
     */
    default void printObjectState(Object object) {
        System.out.print(object.toString());
    }
}
