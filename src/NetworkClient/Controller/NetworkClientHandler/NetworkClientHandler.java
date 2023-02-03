package NetworkClient.Controller.NetworkClientHandler;
import NetworkClient.Model.NetworkCard.NCValue;
import NetworkClient.Model.NetworkCard.NetworkCard;
import NetworkClient.NetworkClient;
import NetworkClient.Contract.ClientProtocol;
import NetworkServer.Contract.HandlerActions;
import NetworkServer.Contract.PackageActions;
import NetworkServer.NetworkServer;
import NetworkServer.Contract.ServerProtocol;
import NetworkClient.PlayerStates;
import NetworkServer.Game.View.Contract.StateRepresentation;

import java.io.*;
import java.net.Socket;

public class NetworkClientHandler implements ClientProtocol, PackageActions, HandlerActions, Runnable {
    // FIELD VARIABLES --------------------------------------------------------------------------
    private String clientName;
    private Socket socket;
    private NetworkClient client;
    private BufferedReader in;
    private PrintWriter out;
    private boolean terminated;

    // CONSTRUCTOR -----------------------------------------------------------------------------------------------------

    /**
     * The socket created after the handshake between NetworkClient and NetworkServer is used to create a thread NetworkClientHandler.
     * @param socket of type Socket, representing the socket that the client and server communicate over.
     * @param client of type NetworkClient, representing the NetworkClient handled by this NetworkClientHandler.
     */
    public NetworkClientHandler(String clientName, Socket socket, NetworkClient client) {
        this.clientName = clientName;
        this.socket = socket;
        this.client = client;
        this.clientName = "";
        this.terminated = false;
        // Initialize streams:
        try {
            this.in = new BufferedReader(new InputStreamReader(getSocket().getInputStream()));
            this.out = new PrintWriter(new OutputStreamWriter(getSocket().getOutputStream()), true);
        } catch (IOException e) {
            getClient().getNcTUI().regularMessage("Error in connecting to Server.");
            getClient().setCanTerminate(true);
        }
    }

    // RUN() METHOD: -----------------------------------------------------------------------------------------------------
    @Override
    public void run() {
        doMakeHandshake(getClient().getName(), "human_player");
        while ((getSocket() != null && getSocket().isConnected()) && !isTerminated()) {
            try {
                readInputFromSocket(in.readLine());
            } catch (IOException e) {
                System.out.println("\nCommunication with the server has been compromised.");
                setTerminated(true);
                getClient().setCanTerminate(true);
                setDisconnecting();
            }
        }
        System.out.println("\nTerminated connection.");
    }

    // GETTER -----------------------------------------------------------------------------------------------------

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

    /**
     * This method returns the termination status of this Client Handler.
     * @return of type boolean, true if it can terminate, false if it must stay alive.
     */
    public boolean isTerminated() {
        return terminated;
    }

    // SETTER -----------------------------------------------------------------------------------------------------

    /**
     * This method sets the client name.
     * @param clientName of type String.
     */
    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    /**
     * This method is used to set the termination status of the client.
     * @param terminated of type boolean, representing the termination status.
     */
    public void setTerminated(boolean terminated) {
        this.terminated = terminated;
    }

    // READING INPUT FROM SOCKET ----------------------------------------------------------------------------

    /**
     * This method reads input from the socket connection to determine what information needs to be broadcasted or provided.
     * The method is tailored to the Server Protocol created by the mentoring group, with some minor additions.
     */
    @Override
    public void readInputFromSocket(String input) {
        try {
            String[] args = dataUnpacker(input);
            if (args.length == 0) {
                System.out.println(ServerProtocol.Errors.E003.getMessage()); //
            }
            if (args[0].startsWith("E0")) {
                handleSendErrorCode(args[0]);
            } else {
                ServerProtocol.ServerCommands command = ServerProtocol.ServerCommands.valueOf(args[0]);
                if (args.length == 1) {
                    if (command.equals(ServerProtocol.ServerCommands.AH)) {
                        handleAcceptHandshake();
                    } else if (command.equals(ServerProtocol.ServerCommands.IAD)) {
                        handleInformAdmin();
                    } else if (command.equals(ServerProtocol.ServerCommands.RST)) {
                        handleBroadcastRoundStarted();
                    } else if (command.equals(ServerProtocol.ServerCommands.AC)) {
                        handleAskColor();
                    } else {
                        handleSendErrorCode("E006");
                    }
                } else if (args.length == 2) {
                    if (command.equals(ServerProtocol.ServerCommands.BPJ)) {
                        handleBroadcastPlayerJoined(args[1]);
                    } else if (command.equals(ServerProtocol.ServerCommands.GST)) {
                        handleBroadcastGameStarted(args[1]);
                    } else if (command.equals(ServerProtocol.ServerCommands.BDC)) {
                        handleBroadcastDrewCard(args[1]);
                    } else if (command.equals(ServerProtocol.ServerCommands.BTS)) {
                        handleBroadcastTurnSkipped(args[1]);
                    } else if (command.equals(ServerProtocol.ServerCommands.BRS)) {
                        handleBroadcastReverse(args[1]);
                    } else if (command.equals(ServerProtocol.ServerCommands.BLG)) {
                        handleBroadcastLeftGame(args[1]);
                    } else if (command.equals(ServerProtocol.ServerCommands.RP)) {
                        handleRemindPlay(args[1]);
                    } else if (command.equals(ServerProtocol.ServerCommands.RE)) {
                        handleRoundEnded(args[1]);
                    } else if (command.equals(ServerProtocol.ServerCommands.GE)) {
                        handleGameEnded(args[1]);
                    } else if (command.equals(ServerProtocol.ServerCommands.ERR)) {
                        handleSendErrorCode(args[1]);
                    } else if (command.equals(ServerProtocol.ServerCommands.DPC)) {
                        handleDrewPlayableCard(args[1]);
                    } else if (command.equals(ServerProtocol.ServerCommands.BCC)) {
                        handleBroadcastColorChange(args[1]);
                    } else if (command.equals(ServerProtocol.ServerCommands.LOL)) {
                        handleBroadcastListOfLobbies(args[1]);
                    } else if (command.equals(ServerProtocol.ServerCommands.BJL)) {
                        handleBroadcastPlayerJoinedLobby(args[1]);
                    } else if (command.equals(ServerProtocol.ServerCommands.BM)) {
                        handleBroadcastMessage(args[1]);
                    } else if (command.equals(ServerProtocol.ServerCommands.BUNO)) {
                        handleBroadcastSayUNO();
                    } else if (command.equals(ServerProtocol.ServerCommands.BIM)) {
                        handleBroadcastImportantMessage(args[1]);
                    } else {
                        handleSendErrorCode("E006");
                    }
                } else if (args.length == 3) {
                    if (command.equals(ServerProtocol.ServerCommands.BCP)) {
                        handleBroadcastCardPlayed(args[1], args[2]);
                    } else if (command.equals(ServerProtocol.ServerCommands.PH)) {
                        handleProgressiveHand(args[1], args[2]);
                    }
                } else if (args.length == 5) {
                    if (command.equals(ServerProtocol.ServerCommands.BGI)) {
                        handleBroadcastGameInformation(args[1], args[2], args[3], args[4]);
                    }
                } else if (command.equals(ServerProtocol.ServerCommands.BGM)) {
                    handleBroadcastGameMessage(args);
                }
            }
        } catch (IllegalArgumentException e) {
            getClient().getNcTUI().regularMessage(getClientName() + "'s Client Handler: Invalid argument detected.");
        }
    }

    // SENDING OUTPUT TO SOCKET  -----------------------------------------------------------------------------------------------------

    /**
     * This method sends the valid data packet through the socket so that it can be used by the NetworkServer to update the state of the game.
     * Assumes that delimiters and all are added as needed.
     * @param input of type String, representing the data packet to be sent.
     */
    @Override
    public void sendThroughSocket(String input) {
        out.println(input);
        if (out.checkError()) {
            getClient().getNcTUI().regularMessage("Request could not be sent.");
        }
    }

    // SYNCHRONIZED UPDATE-STATE METHODS:

    /**
     * This method is used to set the PlayerState to INFORM_ADMIN and notify the client.
     */
    private void setAdmin() {
        getClient().setPlayerState(PlayerStates.INFORM_ADMIN);
        synchronized(getClient()) {
            getClient().notifyAll();
        }
    }

    /**
     * This method is used to set the PlayerState to DISCONNECTING and notify the client.
     */
    private void setDisconnecting() {
        getClient().setPlayerState(PlayerStates.DISCONNECTING);
        synchronized(getClient()) {
            getClient().notifyAll();
        }
    }

    /**
     * This method is used to set the PlayerState to TURN and notify the client.
     */
    private void setTurn() {
        getClient().setPlayerState(PlayerStates.TURN);
        synchronized(getClient()) {
            getClient().notifyAll();
        }
    }

    /**
     * This method is used to set the PlayerState to DREW_PLAYABLE_CARD and notify the client.
     */
    private void setDecisionPlayableCard() {
        getClient().setPlayerState(PlayerStates.DREW_PLAYABLE_CARD);
        synchronized(getClient()) {
            getClient().notifyAll();
        }
    }

    /**
     * This method is used to set the PlayerState to COLOR_CHOICE and notify the client.
     */
    private void setDecisionColor() {
        getClient().setPlayerState(PlayerStates.COLOR_CHOICE);
        synchronized(getClient()) {
            getClient().notifyAll();
        }
    }

    /**
     * This method is used to set the PlayerState to PROGRESSIVE_CHOICE and notify the client.
     */
    private void setProgressiveChoice() {
        getClient().setPlayerState(PlayerStates.PROGRESSIVE_CHOICE);
            synchronized (getClient()) {
                getClient().notifyAll();
            }
    }

    // HANDLE METHODS -----------------------------------------------------------------

    /**
     * This method informs the client that the handshake was accepted (AH).
     */
    @Override
    public void handleAcceptHandshake() {
        getClient().getNcTUI().message("The connection was made successfully. Awaiting other players...");
        getClient().getNcTUI().typePrompt();
    }

    /**
     * This method handles the message being sent by the server regarding informing the client that they are the admin (IAD).
     * TODO: Manage what information to give the admin, waiting for your input to start, add computer players.
     */
    @Override
    public void handleInformAdmin() {
        getClient().getNcTUI().message("You are the admin for this game.");
        setAdmin();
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
    public void handleBroadcastGameStarted(String gameMode) {
        getClient().setGameType(gameMode);
        getClient().getNcTUI().message(gameMode + " Uno is the selected game mode. Preparing game...");
    }

    /**
     * This method handles the message being sent by the round started (RST).
     */
    @Override
    public void handleBroadcastRoundStarted() {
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
        System.out.println (tcParts[0]);
        System.out.println (tcParts[1]);
        NetworkCard tc = new NetworkCard(tcParts[0], tcParts[1]);
        getClient().setTopCard(tc);
        getClient().setTopColor(tc.getColor());
        // PLAYER-ORDER:
        String[] players = playersList.split(";");
        getClient().setGamePlayers(players);
        for (int i = 0; i < players.length; i++) {
            String[] playerComponents = players[i].split(":"); // 0: name, 1: # cards, 2: score
            output += (i+1) + ") ";
            if (i == 0) {
                output += "(DEALER) ";
            }
            output += playerComponents[0] + " (" + playerComponents[1] + " points, " + playerComponents[2] + " cards)" + "  ";
        }
        output += "\n";
        // HAND:
        String[] cards = playerHand.split(";");
        int counter = 1;
        for (int i = 0; i < cards.length; i++) {
            String[] cardParts = cards[i].split(" ");
            if (cardParts.length == 2) {
                NetworkCard c = new NetworkCard(cardParts[0], cardParts[1]);
                // ADDING CARD:
                getClient().getHand().add(c);
                output += counter + ") " + cards[i] + "     ";
                counter++;
            } else {
                getClient().getNcTUI().regularMessage("You have won the round.");
            }
        }
        output += "\n";
        if (isYourTurn.equals("true")) {
            output += "It is your turn! You have 30 seconds.\n";
            getClient().getNcTUI().messageScanner(output);
            setTurn();
        } else {
            getClient().setPlayerState(PlayerStates.WAITING);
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
        if (playerName.equals("" + NetworkServer.TERMINATION_CODE)) {
            getClient().getNcTUI().message("The game has ended due to a lack of players participating. We apologize for the inconvenience. Please try again later.");
            setDisconnecting();
            setTerminated(true);
        } else {
            getClient().getNcTUI().message("The game has ended. The winner of the game is: " + playerName);
        }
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
        getClient().getNcTUI().regularMessage(message);
    }

    /**
     * This method handles the message being sent by the server after a player says UNO (BUNO).
     * TODO: NOT YET IMPLEMENTED
     */
    @Override
    public void handleBroadcastSayUNO() {

    }

    @Override
    public void handleDrewPlayableCard(String playableCard) {
        getClient().setPickedCard(playableCard);
        setDecisionPlayableCard();
    }

    @Override
    public void handleAskColor() {
        setDecisionColor();
    }

    @Override
    public void handleBroadcastColorChange(String color) {
        getClient().getNcTUI().regularMessage(color + " is the new color!");
    }

    /**
     * This method is broadcast if a player disconnects and subsequently not enough players are connected to continue play.
     * @param args of type String, representing multiple arguments of your choice.
     */

    @Override
    public void handleBroadcastGameMessage(String... args) {
        if (args[0].equals(NetworkServer.TERMINATION_CODE + "")) {
            getClient().getNcTUI().regularMessage("\nThere are not enough players to continue, please try again later.");
            setDisconnecting();
        }
        String output = "";
        for (String mesg: args) {
            output += mesg;
        }
        getClient().getNcTUI().regularMessage("Game Update: " + output);
    }

    /**
     * This method is invoked in Progressive Uno if a +2/+4 is played and the next player also has a +2/+4. It shows the
     * player all instance of a +2/+4 in his hand and asks him to choose one of them to continue play or draw all the cards
     * that accumulated according to Progressive Uno rules up to this point
     * @param cardsList of type String, with the list of cards separated by ;.
     * @param cardBuffer of type String, representing the number of cards that are going to be picked based on previously played +2/+4 cards.
     */

    @Override
    public void handleProgressiveHand(String cardsList, String cardBuffer) {
        String[] cards = cardsList.split(";");
        getClient().resetProgressiveHand();
        for (String card: cards) {
            String[] cardPieces = card.split(" ");
            String color = cardPieces[0];
            String value = cardPieces[1];
            NetworkCard ncCard = new NetworkCard(color, value);
            if (ncCard.getValue().equals(NCValue.WILD_FOUR) || ncCard.getValue().equals(NCValue.DRAW_TWO)) {
                getClient().getProgressiveHand().add(ncCard);
            }
        }
        int number = 0;
        try {
            number = Integer.parseInt(cardBuffer);
        } catch (NumberFormatException e) {
            System.out.println("Could not process request.");
        }
        getClient().setProgressiveBuffer(number);
        setProgressiveChoice();
    }

    /**
     * Method used to handle important game messages. (NOT PART OF ORIGINAL PROTOCOL).
     * @param message of type String.
     */
    private void handleBroadcastImportantMessage(String message) {
        String formattedMessage = message;
        if (message.contains(StateRepresentation.NEWLINE_REPLACEMENT)) {
            formattedMessage = message.replaceAll(StateRepresentation.NEWLINE_REPLACEMENT, "\n");
        }
        getClient().getNcTUI().message("\n" + formattedMessage);
        getClient().getNcTUI().regularMessage("");
    }

    /**
     * This method is invoked in Progressive Uno if a +2/+4 is played and the next player also has a +2/+4. It shows the
     * player all instance of a +2/+4 in his hand and asks him to choose one of them to continue play or draw all the cards
     * that accumulated according to Progressive Uno rules up to this point
     * @param hand representation of the playable cards
     */
    public void handleProgressiveHand(String hand){
        //Unpack cards
        String[] cards = hand.split(";");
        int counter = 1;
        String output = "";
        for (int i = 0; i < cards.length; i++) {
            String[] cardParts = cards[i].split(" ");
            NetworkCard c = new NetworkCard(cardParts[0], cardParts[1]);

            output += counter + ") " + cards[i] + "     ";
            counter++;
        }
        getClient().getNcTUI().regularMessage("Please choose one of the following cards to continue play by entering their number or press P to pick up ");
    }

    // SEND METHODS -------------------------------------------------------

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
        this.setTerminated(true);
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
        String output = dataPackager("SM", getClientName() + " said: " + message);
        sendThroughSocket(output);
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

    /**
     * This method is called when the Client wants to retain a card that they picked (not play a picked card).
     * @param card of type String, representing the card.
     */
    @Override
    public void doRetainCard(String card) {
        String message = dataPackager(ClientCommand.RC.toString(), card);
        sendThroughSocket(message);
    }

    @Override
    public void doColorChoice(String color) {
        String message = dataPackager(ClientCommand.CC.toString(), color);
        sendThroughSocket(message);
    }

    @Override
    public void doMakeChoiceSeven(String playerName, String card) {
        String message = dataPackager(ClientCommand.MC7.toString(), playerName, card);
        sendThroughSocket(message);
    }

    @Override
    public void doPlayProgressiveCard(String card) {
        String message = dataPackager(ClientCommand.PRC.toString(), card);
        sendThroughSocket(message);
    }

    @Override
    public void doDrawProgressiveCards() {
        String message = dataPackager(ClientCommand.PDC.toString());
        sendThroughSocket(message);
    }

}
