package NetworkServer.Game.View.Contract;

import NetworkServer.Game.Model.ColorSequences;

public interface UI {

    // CONSTANT(S):
    final static String BORDER_WARNING = ColorSequences.CYAN_BOLD + "\n===========================================================================" + ColorSequences.RESET;
    final static String BORDER_INSTRUCTION = ColorSequences.BLUE_BOLD + "\n***************************************************************************" + ColorSequences.RESET;

    // METHOD(S):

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
}
