package NetworkServer.Contract;

public interface HandlerActions {
    /**
     * This method will be used to send data over the socket to the receiver.
     * @param message of type String, representing the packaged message to be sent.
     */
    public void sendThroughSocket(String message);

    /**
     * This method is used to read data from the socket.
     * @param input of type String, representing packaged data coming from the socket.
     */
    public void readInputFromSocket(String input);
}
