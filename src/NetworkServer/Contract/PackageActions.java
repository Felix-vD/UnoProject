package NetworkServer.Contract;

public interface PackageActions {
    // CONSTANT(S):
    public static final String DELIMITER = "|";

    /**
     * This method simply creates the dataPackage from the arguments that are passed to it.
     * This data package contains the arguments adn the delimiter.
     * @param args is a list of Strings, and the parameters are the protocol code and appropriate messages.
     * @return of type String, representing the complete data packet.
     */
    default String dataPackager(String... args) {
        String result = "";
        if (args.length == 1) {
            return result += args[0];
        } else {
            for (int i = 0; i < args.length; i++) {
                if (i == args.length - 1) {
                    result += args[i];
                } else {
                    result += args[i] + DELIMITER;
                }
            }
        }
        return result;
    }

    /**
     * This method returns all the potential arguments within the received input, if passed correctly.
     * @param receivedInput of type String, containing delimiters.
     * @return of type String[], representing all the arguments received.
     */
    default String[] dataUnpacker(String receivedInput) {
        return receivedInput.split("\\" + DELIMITER);
    }
}
