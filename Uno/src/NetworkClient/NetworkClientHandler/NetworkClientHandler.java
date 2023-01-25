package NetworkClient.NetworkClientHandler;

import NetworkClient.ClientProtocol.ClientProtocol;
import NetworkClient.NetworkCard.NetworkCard;
import NetworkClient.NetworkClient;
import NetworkServer.Contract.PackageActions;
import NetworkServer.ServerProtocol.ServerProtocol;

import java.io.*;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class NetworkClientHandler implements ClientProtocol, PackageActions, Runnable {

    // FIELD VARIABLES:
    private String clientName;
    private Socket socket;
    private NetworkClient client;
    BufferedReader in;
    BufferedWriter out;

    // CONSTRUCTOR:

    /**
     * The socket created after the handshake between NetworkClient and NetworkServer is used to create a thread NetworkClientHandler.
     * @param socket of type Socket, representing the socket that the client and server communicate over.
     * @param client of type NetworkClient, representing the NetworkClient handled by this NetworkClientHandler.
     */
    public NetworkClientHandler(String clientName, Socket socket, NetworkClient client) {
        this.clientName = clientName;
        this.socket = socket;
        this.client = client;
        System.out.println("Connected.");
        this.clientName = "";
        // Initialize streams:
        try {
            this.in = new BufferedReader(new InputStreamReader(getSocket().getInputStream()));
            this.out = new BufferedWriter(new PrintWriter(getSocket().getOutputStream()));
        } catch (IOException e) {

        }
    }

    // GETTER:

    /**
     * Returns the socket monitored by the handler.
     * @return of type Socket.
     */
    public Socket getSocket() {
        return this.socket;
    }

    /**
     * Returns the network client that this handler is managing.
     * @return of type NetworkClient.
     */
    public NetworkClient getClient() {
        return this.client;
    }

    /**
     * This method returns the name of the client.
     * @return of type String.
     */
    public String getClientName() {
        return this.clientName;
    }

    // SETTER:

    /**
     * This method sets the client name.
     * @param clientName of type String.
     */
    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    @Override
    public void run() {
        // TODO: It is throwing an overflow!
        doMakeHandshake(getClient().getName(), "Human");
        boolean keepRunning = true;
        while (getSocket() != null && getSocket().isConnected() && keepRunning) {
            String result = readInputFromSocket();
            if (result.equals("BREAK")) {
                keepRunning = false;
            }
        }
    }

    // READING INPUT FROM SOCKET ------------------------------------------------------

    /**
     * This method reads input from the socket connection to determine what information needs to be broadcasted or provided.
     */
    public String readInputFromSocket() {
        String result = "";
        try {
            String input = "";
            while (getSocket() != null && getSocket().isConnected()) {
                input = in.readLine(); // TODO: Fix breaking up by checking if single value.
                String[] args = dataUnpacker(input);
                if (args.length == 0) {
                    System.out.println(ServerProtocol.Errors.E003.getMessage());
                }
                if (args[0].startsWith("E0")) {
                    handleSendErrorCode(args[0]);
                } else {
                    ServerProtocol.ServerCommands command = ServerProtocol.ServerCommands.valueOf(args[0]);
                    switch(args.length) {
                        case 1:
                            switch(command) {
                                case AH:
                                    handleAcceptHandshake();
                                    break;
                                case IAD:
                                    handleInformAdmin();
                                    break;
                                case RST:
                                    handleRoundStarted();
                                    break;
                            }
                            break;
                        case 2:
                            switch(command) {
                                case BPJ:
                                    handleBroadcastPlayerJoined(args[1]);
                                    break;
                                case GST:
                                    handleGameStarted(args[1]);
                                    break;
                                case BDC:
                                    handleBroadcastDrewCard(args[1]);
                                    break;
                                case BTS:
                                    handleBroadcastTurnSkipped(args[1]);
                                    break;
                                case BRS:
                                    handleBroadcastReverse(args[1]);
                                    break;
                                case BLG:
                                    handleBroadcastLeftGame(args[1]);
                                    break;
                                case RP:
                                    handleRemindPlay(args[1]);
                                    break;
                                case RE:
                                    handleRoundEnded(args[1]);
                                    break;
                                case GE:
                                    handleGameEnded(args[1]);
                                    break;
                                case LOL:
                                    handleBroadcastListOfLobbies(args[1]);
                                    break;
                                case BCL:
                                    handleBroadcastCreatedLobby(args[1]);
                                    break;
                                case BJL:
                                    handleBroadcastPlayerJoinedLobby(args[1]);
                                    break;
                                case BM:
                                    handleBroadcastMessage(args[1]);
                                    break;
                                case BUNO:
                                    handleBroadcastSayUNO();
                                    break;
                            }
                            break;
                        case 3:
                            switch(command) {
                                case BCP:
                                    handleBroadcastCardPlayed(args[1], args[2]);
                                    break;
                                case PPC:
                                    handlePickedPlayableCard(args[1], args[2]);
                                    break;
                            }
                            break;
                        case 5:
                            if (command == ServerProtocol.ServerCommands.BGI) {
                                handleBroadcastGameInformation(args[1], args[2], args[3], args[4]);
                            }
                        default:
                            System.out.println(ServerProtocol.Errors.E003.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Invalid response from socket of player " + getClient().getName()); // TODO: ADD player name.
            result = "BREAK";
        }
        return result;
    }

    // SENDING OUTPUT TO SOCKET ------------------------------------------------------

    /**
     * This method sends the valid data packet through the socket so that it can be used by the NetworkServer to update the state of the game.
     * Assumes that delimiters and all are added as needed.
     * @param input of type String, representing the data packet to be sent.
     */
    public void sendThroughSocket(String input) {
        try {
            out.write(input);
            out.newLine();
            out.flush();
        } catch (IOException e) {
            System.out.println("Error in sending through the output stream.");
        }
    }

    // HANDLE METHODS -----------------------------------------------------------------

    /**
     * This method handles the request for user decision regarding the instance where they pick up a playable card.
     * @param card of type String, representing the playable card that was picked.
     * @param playerName of type String, representing the name of the player.
     */
    public void handlePickedPlayableCard(String card, String playerName) {
        if (getClient().decidePlayOrPick(card)) {
            doPlayCard(card);
        } else {
            doRetainCard(card);
        }
    }
    /**
     * This method informs the client that the handshake was accepted (AH).
     */
    @Override
    public void handleAcceptHandshake() {
        getClient().getNcTUI().message("The connection was made successfully. Awaiting other players...");
    }

    /**
     * This method handles the message being sent by the server regarding informing the client that they are the admin (IAD).
     * TODO: Manage what information to give the admin, waiting for your input to start, add computer players.
     */
    @Override
    public void handleInformAdmin() {
        getClient().getNcTUI().message("You are the admin for this game.");
        HashMap<String, String> mapOfBots = getClient().adminAddComputerPlayers(9); // TODO: Need to be able to update.
        for (Map.Entry<String, String> pair: mapOfBots.entrySet()) {
            doAddComputerPlayer(pair.getKey(), pair.getValue());
        }
        try {
            TimeUnit.SECONDS.sleep(120);
        } catch (InterruptedException e) {

        }
        String gameMode = getClient().startGame();
        doStartGame(gameMode);
    }

    /**
     * This method handles the message being sent by the broadcast player joined (BPJ).
     *
     * @param playerName of type {@code String} representing the unique name of the player
     */
    @Override
    public void handleBroadcastPlayerJoined(String playerName) {
        getClient().getNcTUI().message(playerName + " has joined. Waiting for other players...");
    }

    /**
     * This method handles the message being sent by the game started (GST).
     *
     * @param gameMode of type {@code String} representing the type/mode of the game
     */
    @Override
    public void handleGameStarted(String gameMode) {
        getClient().getNcTUI().message(gameMode + " Uno is the selected game mode. Preparing game...");
    }

    /**
     * This method handles the message being sent by the round started (RST).
     */
    @Override
    public void handleRoundStarted() {
        getClient().getNcTUI().message("The round begins... NOW");
    }

    /**
     * This method handles the message being sent by the broadcast game information method (BGI).
     *
     * @param topCard     of type {@code String} representing the top card on the pile visible to players
     * @param playerHand  of type {@code String} representing the corresponding playre's hand
     * @param playersList of type {@code String} representing the list of players of the game sorted by the order of turn
     * @param isYourTurn  of type {@code String} indicates if it is the player’s turn
     * TODO: verify that topCard is color-coded when sent, and elements should be colored.
     * TODO: need color property here as well for the wild-card!
     */
    @Override
    public void handleBroadcastGameInformation(String topCard, String playerHand, String playersList, String isYourTurn) {
        // RESET HAND:
        getClient().resetHand();
        String output = "";
        // TOP CARD:
        output += "The current top card is: " + topCard + "\nThe player order is: ";
        String[] tcParts = topCard.split(" ");
        NetworkCard tc = new NetworkCard(tcParts[0], tcParts[1]);
        // PLAYER-ORDER:
        String[] players = playersList.split(";");
        for (int i = 0; i < players.length; i++) {
            String[] playerComponents = players[i].split(":"); // 0: name, 1: # cards, 2: score
            output += (i+1) + ") ";
            if (i == 0) {
                output += "(DEALER) ";
            }
            output += playerComponents[0] + " (" + playerComponents[1] + ", " + playerComponents[2] + ")" + "  ";
        }
        output += "\n";
        // HAND:
        String[] cards = playerHand.split(";");
        int counter = 1;
        for (int i = 0; i < cards.length; i++) {
            String[] cardParts = cards[i].split(" ");
            NetworkCard c = new NetworkCard(cardParts[0], cardParts[1]);
            // ADDING CARD:
            getClient().getHand().add(c);
            output += counter + ") " + cards[i] + "     ";
            counter++;
        }
        output += "\n";
        if (isYourTurn.equals("true")) {
            getClient().setTurn(true);
            output += "It is your turn! You have 30 seconds.\n> ";
            getClient().getNcTUI().messageScanner(output);
            String decision = getClient().readTurnInput();
            switch(decision) {
                case "D":
                    doDrawCard();
                    break;
                case "Q":
                    doLeaveGame();
                    break;
                default:
                    doPlayCard(decision);
            }
        } else {
            getClient().setTurn(false);
            output += "Waiting for player to make move...";
            getClient().getNcTUI().message(output);
        }
    }

    /**
     * This method handles the message being sent by the broadcast card played (BCP).
     *
     * @param playerName of type {@code String} representing the unique name of the player
     * @param playedCard of type {@code String} representing the card played
     */
    @Override
    public void handleBroadcastCardPlayed(String playerName, String playedCard) {
        getClient().getNcTUI().message(playerName + " played a " + playedCard + ".");
    }

    /**
     * This method handles the message being set by the broadcast drew card (BDC).
     *
     * @param playerName of type {@code String} representing the unique name of the player
     */
    @Override
    public void handleBroadcastDrewCard(String playerName) {
        getClient().getNcTUI().message(playerName + " drew a card.");
    }

    /**
     * This method handles the message being sent by the broadcast turn skipped(BTS).
     *
     * @param playerName of type {@code String} representing the unique name of the player
     */
    @Override
    public void handleBroadcastTurnSkipped(String playerName) {
        String message = "";
        if (playerName.equals(getClient().getName())) {
            message += "Your turn was skipped!";
        } else {
            message += playerName + "'s turn was skipped!";
        }
        getClient().getNcTUI().message(message);
    }

    /**
     * This method handles the message being sent by the broadcast reverse (BRS).
     *
     * @param direction of type {@code String} representing the direction of the game
     */
    @Override
    public void handleBroadcastReverse(String direction) {
        getClient().getNcTUI().message("A reverse was played and the direction was changed to " + direction + ".");
    }

    /**
     * This method handles the message being sent by the broadcast left game (BLG).
     *
     * @param playerName of type {@code String} representing the unique name of the player
     */
    @Override
    public void handleBroadcastLeftGame(String playerName) {
        getClient().getNcTUI().message(playerName + " left the game.");
    }

    /**
     * This method handles the message being sent by the server, reminding the client to play (RP).
     *
     * @param timeLeft of type {@code String} representing the time left to play
     */
    @Override
    public void handleRemindPlay(String timeLeft) {
        getClient().getNcTUI().message("You have " + timeLeft + " seconds left.");
    }

    /**
     * This method handles the message being sent by the round ended (RE).
     *
     * @param playerName of type {@code String} representing the unique name of the winner of the round
     */
    @Override
    public void handleRoundEnded(String playerName) {
        getClient().getNcTUI().message("The round is completed. " + playerName + " won the round!");
    }

    /**
     * This method handles the message being sent by the game ended (GE).
     *
     * @param playerName of type {@code String} representing the unique name of the winner of the game
     */
    @Override
    public void handleGameEnded(String playerName) {
        getClient().getNcTUI().message("The game has ended. " + playerName + " has won the game!");
    }

    /**
     * This method handles the message being sent by send error code (E***).
     * TODO: Implement the switch case to check what the error received was, and the steps that need to be taken.
     * @param errorCode of type {@code String} containing the error code
     */
    @Override
    public void handleSendErrorCode(String errorCode) {
        ServerProtocol.Errors error = ServerProtocol.Errors.valueOf(errorCode);
        getClient().getNcTUI().message(error.getMessage()); // incomplete as it needs handling.
    }

    /**
     * This method handles the message being sent by the broadcast list of lobbies (LOL).
     * TODO: NOT YET IMPLEMENTED
     * @param lobbiesList of type String, representing the list of existing lobbies.
     */
    @Override
    public void handleBroadcastListOfLobbies(String lobbiesList) {

    }

    /**
     * This method handles the message being sent by the broadcast created lobby (BCL).
     * TODO: NOT YET IMPLEMENTED
     * @param lobbyName of type {@code String} representing the unique name of the lobby
     */
    @Override
    public void handleBroadcastCreatedLobby(String lobbyName) {

    }

    /**
     * This method handles the message being sent by the server about a player joining the lobby (BJL).
     * TODO: NOT YET IMPLEMENTED
     * @param playerName of type {@code String} representing the unique name of the winner of the game
     */
    @Override
    public void handleBroadcastPlayerJoinedLobby(String playerName) {

    }

    /**
     * This method handles the message being sent by the broadcast message (BM).
     * TODO: NOT YET IMPLEMENTED
     * @param message of type String, representing the chat message.
     */
    @Override
    public void handleBroadcastMessage(String message) {

    }

    /**
     * This method handles the message being sent by the server after a player says UNO (BUNO).
     * TODO: NOT YET IMPLEMENTED
     */
    @Override
    public void handleBroadcastSayUNO() {

    }

    // SEND METHODS -------------------------------------------------------

    /**
     * This method is called when the Client wants to retain a card that they picked (not play a picked card).
     * @param card of type String, representing the card.
     */
    public void doRetainCard(String card) {
        String message = dataPackager(ClientCommand.RC.toString(), card);
        sendThroughSocket(message);
    }
    /**
     * This method creates the appropriate tag and message corresponding to the make handshake (MH)..
     * The method initializes the handshake of the client and the server with the parameters provided.
     * Once the data packet is produced, the sender() method is invoked.
     *
     * @param playerName of type {@code String} representing the unique name of the player
     * @param playerType of type {@code String} representing computer_player ot human_player
     */
    @Override
    public void doMakeHandshake(String playerName, String playerType) {
        setClientName(playerName); // it is passed the CLient's name in the run method.
        getClient().getNcTUI().regularMessage("HELLO");
        String message = dataPackager(ClientCommand.MH.toString(), playerName, playerType);
        sendThroughSocket(message);
    }

    /**
     * This method creates the appropriate tag and message corresponding to the add computer player (ACP).
     * The method adds a computer player to the created game with the provided name and strategy
     * Once the data packet is produced, the sender() method is invoked.
     *
     * @param playerName of type {@code String} representing the name of the computer player
     * @param strategy   of type {@code String} representing the strategy for the computer player
     */
    @Override
    public void doAddComputerPlayer(String playerName, String strategy) { // only admin
        String message = dataPackager(ClientCommand.ACP.toString(), playerName, strategy);
        sendThroughSocket(message);
    }

    /**
     * This method creates the appropriate tag and message corresponding to the start game (SG).
     * The method initializes the game
     * Once the data packet is produced, the sender() method is invoked.
     *
     * @param gameMode of type {@code String} representing the type/mode of the game
     */
    @Override
    public void doStartGame(String gameMode) { // admin
        String message = dataPackager(ClientCommand.SG.toString(), gameMode);
        sendThroughSocket(message);
    }

    /**
     * This method creates the appropriate tag and message corresponding to a card being played (PC).
     * The method is being used when it is the client's turn, and he needs to play a card. The chosen card is passed as a parameter to the method.
     * Once the data packet is produced, the sender() method is invoked.
     *
     * @param card of type {@code String} representing the card that the client wants to play
     */
    @Override
    public void doPlayCard(String card) {
        String message = dataPackager(ClientCommand.PC.toString(), card);
        sendThroughSocket(message);
    }

    /**
     * This method creates the appropriate tag and message corresponding to a card being drawn (DC).
     * The method is being used when it is the client's turn, and he wants to draw a card.
     * Once the data packet is produced, the sender() method is invoked.
     */
    @Override
    public void doDrawCard() {
        String message = dataPackager(ClientCommand.DC.toString());
        sendThroughSocket(message);
    }

    /**
     * This method creates the appropriate tag and message corresponding to a client leaving the game (LG).
     * The method is being used when the client wants to leave the game.
     * Once the data packet is produced, the sender() method is invoked.
     */
    @Override
    public void doLeaveGame() {
        String message = dataPackager(ClientCommand.LG.toString());
        sendThroughSocket(message);
        // TODO: terminate connection?
    }

    /**
     * This method creates the appropriate tag and message corresponding to a client creating a lobby (CL).
     * The method is being used when the client wants to create a lobby.
     * Once the data packet is produced, the sender() method is invoked.
     * TODO: NOT YET IMPLEMENTED
     * @param lobbyName of type String, representing the name of the lobby.
     */
    @Override
    public void doCreateLobby(String lobbyName) {

    }

    /**
     * This method creates the appropriate tag and message corresponding to a client joining a lobby (JL).
     * The method is being used when the client wants to join a lobby.
     * Once the data packet is produced, the sender() method is invoked.
     * TODO: NOT YET IMPLEMENTED
     * @param lobbyName of type String, representing the name of the lobby.
     */
    @Override
    public void doJoinLobby(String lobbyName) {

    }

    /**
     * This method creates the appropriate tag and message corresponding to a client sending a message in the chat (SM).
     * The method is being used when the client wants to send a message in the chat.
     * Once the data packet is produced, the sender() method is invoked.
     * TODO: NOT YET IMPLEMENTED
     * @param message of type String, representing the message.
     */
    @Override
    public void doSendMessage(String message) {

    }

    /**
     * This method creates the appropriate tag and message corresponding to a client saying UNO to avoid punishment(UNO).
     * The method is being used when the client wants to say UNO.
     * Once the data packet is produced, the sender() method is invoked.
     * TODO: NOT YET IMPLEMENTED
     */
    @Override
    public void doSayUno() {

    }

}
