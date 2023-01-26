package NetworkServer.NetworkServerHandler;

import NetworkClient.ClientProtocol.ClientProtocol;
import NetworkServer.NetworkServer;
import NetworkServer.Contract.PackageActions;
import NetworkServer.ServerProtocol.ServerProtocol;

import java.io.*;
import java.net.Socket;

public class NetworkServerHandler implements ServerProtocol, PackageActions, Runnable {
    // CONSTANTS:
    public static final String NO_NEW_INFORMATION = "NO NEW INFORMATION";

    // FIELD VARIABLES:
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private String latestClientInformation;
    private String playerName;
    private NetworkServer server;
    int strikes;

    // CONSTRUCTOR:

    /**
     * This method creates a new NetworkServerHandler.
     * @param socket of type Socket, used for data communication.
     */
    public NetworkServerHandler(Socket socket, NetworkServer server) {
        this.socket = socket;
        this.server = server;
        this.strikes = 0;
        this.playerName = "";
        try {
            in = new BufferedReader(new InputStreamReader(getSocket().getInputStream()));
            out = new PrintWriter(getSocket().getOutputStream(), true);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // GETTERS:

    /**
     * Returns the socket used for the connection with the client.
     * @return of type Socket, representing the socket.
     */
    public Socket getSocket() {
        return this.socket;
    }

    /**
     * This method returns the latest server information that is received by the Handler (server passed all information to the handler).
     * @return of type String, representing the latest information from the server.
     */
    public String getLatestClientInformation() {
        return this.latestClientInformation;
    }

    /**
     * This method returns the name of the player that the ServerHandler is managing.
     * @return of type String, representing the name of the player.
     */
    public String getPlayerName() {
        return this.playerName;
    }

    /**
     * Returns the server that the thread is managing.
     * @return of type NetworkServer, representing the server.
     */
    public NetworkServer getServer() {
        return this.server;
    }

    // SETTERS:

    /**
     * The handler changes the buffer of stored client information through this method.
     * @param latestClientInformation of type String, representing the latest information from the client. Can be the NO_NEW_INFORMATION constant as well.
     */
    public void setLatestClientInformationInfo(String latestClientInformation) {
        this.latestClientInformation = latestClientInformation;
    }

    /**
     * This method sets the player name according to what is passed.
     * @param playerName of type String, representing the player name.
     */
    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    // UNIVERSAL READ METHOD -
    /**
     * This method will read from the input stream of the socket, and then call the appropriate do-method.
     */
    public String readInputFromSocket() {
        String result = "";
        try {
            String input = "";
            input = in.readLine();
            getServer().printToMain(getPlayerName() + "'s Server Handler received: " + input);
            // TODO: Switch case for the protocol code.
            String[] args = dataUnpacker(input);
            ClientProtocol.ClientCommand command = ClientProtocol.ClientCommand.valueOf(args[0]);
            switch(args.length) {
                case 1:
                    switch(command) {
                        case DC:
                            handleDrawCard();
                            break;
                        case LG:
                            handleLeaveGame();
                            break;
                        case UNO:
                            handleSayUno();
                            break;
                    }
                    break;
                case 2:
                    switch(command) {
                        case SG:
                            handleStartGame(args[1]);
                            break;
                        case PC:
                            handlePlayCard(args[1]);
                            break;
                        case CL:
                            handleCreateLobby(args[1]);
                            break;
                        case JL:
                            handleJoinLobby(args[1]);
                            break;
                        case SM:
                            handleSendMessage(args[1]);
                            break;
                        case RC:
                            handleRetainedCard(args[1]);
                            break;
                    }
                    break;
                case 3:
                    switch(command) {
                        case MH:
                            handleHandshake(args[1], args[2]);
                            break;
                        case ACP:
                            handleAddComputerPlayer(args[1], args[2]);
                            break;
                    }
                    break;
                default:
                    System.out.println("Server Handler fault."); // TODO: REMOVE
                    doSendErrorCode(Errors.E003);
            }
        } catch (IOException e) {
            System.out.println("Invalid response from socket of player "); // TODO: ADD player name.
            result = "BREAK";
        }
        return result;
    }

    // UNIVERSAL SEND METHOD:
    /**
     * This method is the sole sender of messages through the socket connection for the class.
     * @param input of type String, representing the proper argument with delimiters.
     * @requires input contains appropriate delimiters (with the dataPackager()) method.
     */
    public void sendThroughSocket(String input) {
//        try {
            out.println(input);
//            out.flush();
//        } catch (IOException e) {
        System.out.println("ServerHandler for " + getPlayerName() + " Sent: " + input);
//        }
    }

    // HANDLE METHODS:

    /**
     * This method is used to handle when the corresponding player is not playing a card that they picked.
     * @param card of type String, representing the card.
     */
    public void handleRetainedCard(String card) {
        getServer().moveToNextPlayer();
    }
    /**
     * This method is called when a connection is first made, and the client performs a "potentially valid" handshake.
     * <p>
     * The method assesses whether the client has performed a valid handshake, and if this is the case, the method returns an
     * appropriate correspondence containing relevant information that the verified UnoClient needs to know in the form of a
     * welcome message (AH).
     * Once the data packet is produced, it is sent.
     * <p>
     * If the handshake is not valid, the method itself invokes the sendErrorCode() method to send the appropriate error code.
     *
     * @param playerName of type {@code String} representing the unique name of the player
     * @param playerType of type {@code String} representing computer_player ot human_player
     */
    @Override
    public void handleHandshake(String playerName, String playerType) {
        setPlayerName(playerName);
        System.out.println(getPlayerName());
        if (!getServer().validName(getPlayerName(), playerType, this)) {
            doSendErrorCode(Errors.E002);
//            System.out.println(getPlayerName());
            setPlayerName("");
        } else {
            sendThroughSocket("AH");
        }
    }

    /**
     * This method handles the creation of a computerPlayer as requested by the client (admin) (ACP).
     * It relates heavily with the game-logic.
     *
     * @param playerName of type {@code String} representing the name of the computer player
     * @param strategy   of type {@code String} representing the strategy for the computer player
     */
    @Override
    public void handleAddComputerPlayer(String playerName, String strategy) {
        if (!getServer().createPlayer(playerName, "Computer", strategy)) {
            doSendErrorCode(Errors.E011);
        }
    }

    /**
     * This method handles the command from the client (admin) to start the game (SG).
     * It relates heavily with the game-logic.
     *
     * @param gameMode of type {@code String} representing the type/mode of the game
     */
    @Override
    public void handleStartGame(String gameMode) {
        if (!getServer().startGame(gameMode)) {
            doSendErrorCode(Errors.E006);
        }
    }

    /**
     * This method handles the response from a client regarding the card that they chose to play (PC).
     * It relates heavily with the game-logic.
     * @param card of type {@code String} representing the card that the client wants to play
     */
    @Override
    public void handlePlayCard(String card) {
        String playerName = getPlayerName();
        System.out.println(card);
        System.out.println("Server Handler");
        if (!getServer().applyCardPlayed(card, playerName, true)) {
            doSendErrorCode(Errors.E010);
        }
    }

    /**
     * This method handles the response from a client regarding the fact that they chose to draw a card (DC).
     * It relates heavily with the game-logic.
     */
    @Override
    public void handleDrawCard() {
        String playerName = getPlayerName();
        if (!getServer().applyCardPlayed("", playerName, false)) {
            doSendErrorCode(Errors.E010);
        }
    }

    /**
     * This method handles the command from the client to leave the game (LG).
     */
    @Override
    public void handleLeaveGame() {
        if (!getServer().removePlayer(getPlayerName())) {
            doSendErrorCode(Errors.E008);
        }
    }

    /**
     * This method handles the client-side request for the creation of a lobby, and responds in an appropriate manner (CL).
     * // TODO: NOT IMPLEMENTED!
     * @param lobbyName of type String, representing the name of the lobby.
     */
    @Override
    public void handleCreateLobby(String lobbyName) {

    }

    /**
     * This method handles the client-side request for joining a lobby, and responds in an appropriate manner (JL).
     * // TODO: NOT IMPLEMENTED!
     * @param lobbyName of type String, representing the name of the lobby.
     */
    @Override
    public void handleJoinLobby(String lobbyName) {

    }

    /**
     * The method processes the message and forwards it to all other clients within the chat (SM).
     * // TODO: NOT IMPLEMENTED!
     * @param message of type String, representing the message.
     */
    @Override
    public void handleSendMessage(String message) {

    }

    /**
     * The method processes the client saying Uno, which then needs to be processed (UNO).
     * // TODO: NOT IMPLEMENTED!
     */
    @Override
    public void handleSayUno() {

    }

    // SEND METHODS:

    /**
     * This method is used to send the information that a card that was picked is indeed playable, and hence requires input from the user
     * about whether to play it.
     * @param card of type String, representing the card.
     * @param playerName of type String, representing the player.
     */
    public void doPickedPlayableCardInformation(String card, String playerName) {
        String message = dataPackager(ServerCommands.PPC.toString(), card, playerName);
        sendThroughSocket(message);
    }

    /**
     * This method creates the appropriate tag and message corresponding to the player being informed that they are the admin (IAD).
     * Once the data packet is produced, it is sent.
     */
    @Override
    public void doInformAdmin() {
        String message = dataPackager(ServerCommands.IAD.toString());
        sendThroughSocket(message);
    }

    /**
     * This method creates the appropriate tag and message corresponding to a new player joining the lobby (BPJ).
     * Once the data packet is produced, it is sent.
     * TODO: should also give an indication of how many players have joined in total.
     * @param playerName Refers to the name of the player that joined the lobby.
     */
    @Override
    public void doBroadcastPlayerJoined(String playerName) {
        String message = dataPackager(ServerCommands.BJL.toString(), playerName);
        sendThroughSocket(message);
    }

    /**
     * This method creates the appropriate tag and message corresponding to the game commencing (GST).
     * Once the data packet is produced, it is sent.
     *
     * @param gameMode of type GameMode, referring to the gameMode of this particular game (normal, progressive, seven_o, jump)in).
     */
    @Override
    public void doGameStarted(String gameMode) {
        String message = dataPackager(ServerCommands.GST.toString(), gameMode);
        sendThroughSocket(message);
    }

    /**
     * This method creates the appropriate tag and message corresponding to the round beginning (RST).
     * Once the data packet is produced, it is sent.
     */
    @Override
    public void doRoundStarted() {
        String message = dataPackager(ServerCommands.RST.toString());
        sendThroughSocket(message);
    }

    /**
     * This method creates the appropriate tag and message corresponding to the game information being sent to clients (BGI).
     * Once the data packet is produced, it is sent.
     *
     * @param topCard     of type String, representing the card.
     * @param playerHand  of type String, representing this particular network client player's hand.
     * @param playersList of type {@code String} representing the list of players of the game sorted by the order of turn
     * @param isYourTurn  of type {@code String} indicates if it is the player’s turn
     */
    @Override
    public void doBroadcastGameInformation(String topCard, String playerHand, String playersList, String isYourTurn) {
        String message = dataPackager(ServerCommands.BGI.toString(), topCard, playerHand, playersList, isYourTurn);
        sendThroughSocket(message);
    }

    /**
     * This method creates the appropriate tag and message corresponding to a card being played in the game (BCP).
     * Once the data packet is produced, it is sent.
     *
     * @param playerName of type String, representing the name of the player who played the card.
     * @param playedCard of type {@code String} representing the card played
     */
    @Override
    public void doBroadcastCardPlayed(String playerName, String playedCard) {
        String message = dataPackager(ServerCommands.BCP.toString(), playerName, playedCard);
        sendThroughSocket(message);
    }

    /**
     * This method creates the appropriate tag and message corresponding to a player drawing a card in the game (BDC).
     * Once the data packet is produced, it is sent.
     *
     * @param playerName of type String, representing the name of the player who played the card.
     */
    @Override
    public void doBroadcastDrewCard(String playerName) {
        String message = dataPackager(ServerCommands.BDC.toString(), playerName);
        sendThroughSocket(message);
    }

    /**
     * This method creates the appropriate tag and message corresponding to a player's turn being skipped in the game (BTS).
     * Once the data packet is produced, it is sent.
     *
     * @param playerName of type String, representing the name of the player who played the card.
     */
    @Override
    public void doBroadcastTurnSkipped(String playerName) {
        String message = dataPackager(ServerCommands.BTS.toString(), playerName);
        sendThroughSocket(message);
    }

    /**
     * This method creates the appropriate tag and message corresponding to the direction of the game reversing (BRS).
     * Once the data packet is produced, it is sent.
     *
     * @param direction of type String, representing the direction (clockwise, anti-clockwise).
     */
    @Override
    public void doBroadcastReverse(String direction) {
        String message = dataPackager(ServerCommands.BRS.toString(), direction);
        sendThroughSocket(message);
    }

    /**
     * This method creates the appropriate tag and message to inform other players that a network player has left/forfeited (BLG).
     * Once the data packet is produced, it is sent.
     *
     * @param playerName of type String, representing the name of the player who left.
     */
    @Override
    public void doBroadcastLeftGame(String playerName) {
        String message = dataPackager(ServerCommands.BLG.toString(), playerName);
        sendThroughSocket(message);
    }

    /**
     * This method creates the appropriate tag and message corresponding to reminding a player that it is his turn(RP).
     * Once the data packet is produced, it is sent.
     *
     * @param timeLeft of type int, representing the seconds that the player has left to make a move.
     */
    @Override
    public void doRemindPlay(String timeLeft) {
        String message = dataPackager(ServerCommands.RP.toString(), timeLeft);
        sendThroughSocket(message);
    }

    /**
     * This method creates the appropriate tag and message corresponding to when a round has ended (RE).
     * Once the data packet is produced, it is sent.
     *
     * @param winnerName of type String, representing the name of the player who won that round.
     */
    @Override
    public void doRoundEnded(String winnerName) {
        String message = dataPackager(ServerCommands.RE.toString(), winnerName);
        sendThroughSocket(message);
    }

    /**
     * This method creates the appropriate tag and message corresponding to a player winning the game (GE).
     * Once the data packet is produced, it is sent.
     *
     * @param winnerName of type String, representing the name of the player who won the game.
     */
    @Override
    public void doGameEnded(String winnerName) {
        String message = dataPackager(ServerCommands.GE.toString(), winnerName);
        sendThroughSocket(message);
    }

    /**
     * This method creates the appropriate tag and message corresponding to an error code (E***).
     * Once the data packet is produced, it is sent.
     *
     * @param errorCode of type Errors, representing the error code.
     */
    @Override
    public void doSendErrorCode(Errors errorCode) {
        String message = dataPackager(errorCode.toString());
        sendThroughSocket(message);
    }

    /**
     * This method exists so that the server can implement a mechanism to handle an inactive player (RP can be used).
     * TODO: Implement timer per turn and already have variable variable called strikes to assess if player inactive.
     */
    @Override
    public void doHandleInactivePlayer() {
        if (strikes == 3) {
            doHandleClientDisconnected();
        } else {
            strikes = strikes + 1;
        }
    }

    /**
     * This method exists so that the server can handle a client that disconnected (by terminating the socket and adjusting the game).
     */
    @Override
    public void doHandleClientDisconnected() {
        getServer().removePlayer(getPlayerName());
        try {
            getSocket().close();
            getServer().terminateHandler(this);
        } catch (IOException e) {
        }
        // TODO: How to explicitly terminate a thread? Will be terminated when run method has ended.
    }

    /**
     * This method creates the appropriate tag and message corresponding to listing the available lobbies (LOL).
     * The method lists the available lobbies, that clients can join.
     * Once the data packet is produced, it is sent.
     * TODO: NOT IMPLEMENTED YET.
     * @param lobbiesList
     */
    @Override
    public void doBroadcastListOfLobbies(String lobbiesList) {

    }

    /**
     * This method creates the appropriate tag and message corresponding to a user creating a lobby (BCL).
     * The method returns a message if the creation of the lobby was successful.
     * Once the data packet is produced, it is sent.
     * TODO: NOT IMPLEMENTED YET.
     * @param lobbyName of type {@code String} representing the unique name of the lobby
     */
    @Override
    public void doBroadcastCreatedLobby(String lobbyName) {

    }

    /**
     * This method creates the appropriate tag and message corresponding to player joining a lobby (BJL).
     * Once the data packet is produced, it is sent.
     * TODO: NOT IMPLEMENTED YET.
     * @param playerName of type {@code String} representing the unique name of the winner of the game
     */
    @Override
    public void doBroadcastPlayerJoinedLobby(String playerName) {

    }

    /**
     * This method creates the appropriate tag and message corresponding to player sending a message (BM).
     * The method broadcasts a message sent my a client to the other clients.
     * Once the data packet is produced, it is sent.
     * TODO: NOT IMPLEMENTED YET.
     * @param message of type String, representing the chat message.
     */
    @Override
    public void doBroadcastMessage(String message) {

    }

    /**
     * This is the run method for the socket which keeps running until it sees that the socket breaks, to which is disconnects.
     */
    @Override
    public void run() {
        boolean keepRunning = true;
        while (getSocket() != null && getSocket().isConnected() && keepRunning) {
            String result = readInputFromSocket();
            if (result.equals("BREAK")) {
                keepRunning = false;
                getServer().printToMain(getPlayerName() + "'s Server Handler is disconnecting.");
            }
        }
    }
}
