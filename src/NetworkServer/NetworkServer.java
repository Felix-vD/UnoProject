package NetworkServer;

import NetworkServer.Game.Model.Player.ComputerPlayer;
import NetworkServer.Game.Model.Player.Factory.Player;
import NetworkServer.Game.Model.Player.Hand;
import NetworkServer.Game.Model.Player.Human;
import NetworkServer.Contract.PackageActions;
import NetworkServer.Controller.NetworkServerHandler.NetworkServerHandler;
import NetworkServer.Controller.NetworkServerHandler.ServerProtocol;
import NetworkServer.Game.Controller.ModelControllers.GameController;
import NetworkServer.Game.Model.Card.Card;
import NetworkServer.Game.Model.Game.GameType;
import NetworkServer.Game.Model.PlayerLists.ForfeitedList;
import NetworkServer.Game.Model.PlayerLists.PlayersList;
import NetworkServer.Game.View.GameTUI;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Scanner;

public class NetworkServer implements Runnable, PackageActions {
    // CONSTANTS:
    public static final int PORT_NUMBER = 7010;
    public static final int TERMINATION_CODE = 181853;
    private ArrayList<NetworkServerHandler> handlers;
    private GameTUI gameTUI;
    private GameController gameController;
    private ArrayList<Player> players;
    private boolean gameReady;
    private boolean gameOver;
    private boolean compServer;
    private String testingGameMode;

    // CONSTRUCTOR:
    public NetworkServer(GameTUI gameTUI) {
        this.handlers = new ArrayList<>();
        this.gameTUI = gameTUI;
        PlayersList.getInstance();
        this.players = PlayersList.getInstance().getList();
        ForfeitedList.getInstance(); // to initialize.
        this.gameController = new GameController(this.gameTUI);
        ServerMessageManager.setInstance(this);
        this.gameReady = false;
        this.gameOver = false;
        this.compServer = false;
    }

    // Debugging Tools:

    public synchronized void printToMain(String input) {
        System.out.println(input);
    }

    public void setCompServer(boolean compServer) {
        this.compServer = compServer;
    }

    public void setTestingGameMode(String gameMode) {
        this.testingGameMode = gameMode;
    }

    // GETTER:

    /**
     * This method will return the list of handlers.
     * @return of type ArrayList<NetworkServerHandler>, representing all existing NetworkServerHandlers.
     */
    protected ArrayList<NetworkServerHandler> getHandlers() {
        return this.handlers;
    }

    /**
     * Returns the GameTUI managed by the server.
     * @return of type <>GameTUI<>, representing the gameTUI.
     */
    private GameTUI getGameTUI() {
        return this.gameTUI;
    }

    /**
     * Returns the GameController managed by the server.
     * @return of type <>GameController<>.
     */
    public GameController getGameController() {
        return this.gameController;
    }

    /**
     * This method returns the ArrayList<String> containing the names to be used for the computer players.
     * @return of type ArrayList<String>.
     */
    private ArrayList<Player> getPlayers() {
        return this.players;
    }

    /**
     * This method returns whether the game is ready.
     * @return of type boolean, true if it is ready, false if still listening for connections.
     */
    public boolean isGameReady() {
        return this.gameReady;
    }

    /**
     * Returns whether server is being used for testing Computer Players.
     * @return of type boolean: true if testing, false if not.
     */
    public boolean isCompServer() {
        return this.compServer;
    }

    // SETTERS:

    /**
     * This method will make the game ready to terminate listening for connections.
     */
    public void gameIsReady() {
        this.gameReady = true;
    }

    public void gameCompleted() {
        this.gameOver = true;
    }

    /**
     * This method sets the status of the server.
     * @param computerServer of type boolean: true if it is being used for testing, false if otherwise.
     */
    public void setComputerServer(boolean computerServer) {
        this.compServer = computerServer;
    }

    // METHODS:

    /**
     * After a handshake has been completed, or if the admin requests the creation of a new computer player, this method
     * is invoked by the handler.
     * @param name of type String, representing the name.
     * @param playerType of type String, representing the playerName.
     */
    public synchronized boolean createPlayer(String name, String playerType, String strategy) { // TODO: Check for spaces.
        if (playerType.equals("human_player")) {
            Player player = new Human(name);
            PlayersList.getInstance().getList().add(player);
            System.out.println(player.getName() + " was added to the game.");
            return true;
        } else if (playerType.equals("computer_player")) {
            if (PlayersList.getInstance().getList().size() < 10) {
                Player player = new ComputerPlayer(name);
                PlayersList.getInstance().getList().add(player);
                System.out.println(player.getName() + " was added to the game. The size of the list is: " + PlayersList.getInstance().getList().size());
                return true;
            }
        }
        return false;
    }

    /**
     * This method is invoked if a player picked a playable card but chooses to keep it. It will simply move to the next
     * player and update the game information.
     * @precondition a playable card was kept.
     */
    public synchronized void moveToNextPlayer() {
        if(getGameController ().getGameType () == GameType.NORMAL) {
            ServerMessageManager.getInstance ().cardDrawn (gameController.getNetworkedGameLogic ().getCurrentPlayer ());
            getGameController ().getNetworkedGameLogic ().cyclePlayers ();
            getGameController().getNetworkedGameLogic().computerPlayerTurnChecker();
            ServerMessageManager.getInstance ().gameInformation (getGameController ().getNetworkedGameLogic ().getTopCard (), getPlayers ());
        } else if (getGameController ().getGameType () == GameType.PROGRESSIVE) {
            ServerMessageManager.getInstance ().cardDrawn (gameController.getNetworkedProgressiveGameLogic().getCurrentPlayer ());
            getGameController ().getNetworkedProgressiveGameLogic ().cyclePlayers ();
            getGameController().getNetworkedProgressiveGameLogic().computerPlayerTurnChecker();
            ServerMessageManager.getInstance ().gameInformation (getGameController ().getNetworkedProgressiveGameLogic ().getTopCard (),getPlayers ());
        }else{
            ServerMessageManager.getInstance ().cardDrawn (gameController.getNetworkedSeven0GameLogic ().getCurrentPlayer ());
            getGameController ().getNetworkedSeven0GameLogic ().cyclePlayers ();
            getGameController().getNetworkedGameLogic().computerPlayerTurnChecker();
            ServerMessageManager.getInstance ().gameInformation (getGameController ().getNetworkedSeven0GameLogic ().getTopCard (), getPlayers ());
        }
    }

    /**
     * This method is used when the player has disconnected and needs to be removed.
     * @param playerName of type String, representing the name of the player.
     */
    public synchronized void processDisconnect(String playerName) {
        ServerMessageManager.getInstance().playerDisconnected(getGameController().getNetworkedGameLogic().getTopCard());
    }

    /**
     * This method is called to check the integrity of the lists of players that are used. If a player's socket is terminated,
     * or if the name cannot be found, they need to be removed from the game and also from the server.
     * @ensures All sockets in the game are running, and all players that have disconnected are consequently removed from the singleton PlayersList.
     */
    protected void checkPlayers() {
        ArrayList<NetworkServerHandler> invalidHandlers = new ArrayList<>();
        // Initialize list of names that we have:
        ArrayList<String> playerNames = new ArrayList<>();
        // Iterator so that we can remove elements that are null instantly.
        Iterator<NetworkServerHandler> i = getHandlers().iterator();
        while (i.hasNext()) {
            NetworkServerHandler nsh = i.next();
            if (nsh != null) {
                playerNames.add(nsh.getClientName());
            } else {
                i.remove();
            }
        }
        // List of invalid players:
        ArrayList<Player> invalidPlayers = new ArrayList<>();
        for (Player player: getPlayers()) {
            if (!playerNames.contains(player.getName()) && (player instanceof Human)) {
                invalidPlayers.add(player);
            }
        }
        ForfeitedList.getInstance(); // for initialization purposes.
        for (Player player: invalidPlayers) {
            ForfeitedList.getInstance().getList().add(player);
            PlayersList.getInstance().getList().remove(player);
        }
    }

    /**
     * This method removes the handler if the connection is not valid.
     * @param handlerToRemove of type <>NetworkServerHandler<>, representing the handlerToRemove.
     */
    public void removeHandler(NetworkServerHandler handlerToRemove) {
        Iterator<NetworkServerHandler> iterator = getHandlers().iterator();
        while (iterator.hasNext()) {
            if (iterator.next().equals(handlerToRemove)) {
                iterator.remove();
            }
        }
    }

    /**
     * This method is called for the server to listen to connections and accept them until either 10 players joined or
     * the game admin decides to start the round.
     * @ensures PlayersList.getInstance().getList().size() <= 10 e.g. stops listening if PlayersList.getInstance().getList().size() is 10 or the game admin starts the game
     */
    private void listenForConnections() {
        ServerSocket servS = null;
        try {
            servS = new ServerSocket(PORT_NUMBER);
        } catch (IOException e) {
            System.out.println("Could not start server.");
            System.exit(0);
        }
        System.out.println("Initializing Server...");
        System.out.println("Preparing game resources...");
        System.out.println("Listening for connections...");
        while (PlayersList.getInstance().getList().size() < 10 && !isGameReady()) { // TODO: Player size. NEED TO CALL THE CHECKPLAYERS() AT SOME POINT TO VALIDATE THAT NOBODY LEFT.
            try {
                Socket cl = servS.accept();
                NetworkServerHandler nsH = new NetworkServerHandler(cl, this);
                Thread handler = new Thread(nsH);
                getHandlers().add(nsH);
                handler.start();
                System.out.println("Client " + getHandlers().size() + " has joined.");
                checkPlayers();
            } catch (IOException e) {
                System.out.println("Could not create connection.");
            }
        }
    }
    /**
     * This method is called by the handlers to deduce whether the name that the player sent is indeed valid.
     * @param playerName of type String, representing the name.
     * @return of type boolean; false if name not unique, true if name is unique.
     */
    public synchronized boolean validName(String playerName, String playerType, NetworkServerHandler testingHandler) {
        if (getHandlers().size() == 1) { // Case for ADMIN:
            createPlayer(playerName, playerType, "BASIC");
            return true;
        } else {
            for (NetworkServerHandler handler: getHandlers()) {
                if (handler == null) {
                    System.out.println("Handler is null"); // TODO: For testing purposes.
                } else { // // TODO: Handler is possibly null.
                    if (!testingHandler.equals(handler) && handler.getClientName().equals(playerName)) {
                        return false;
                    } else {
                        sendToHandler(handler, "BPJ", testingHandler.getClientName());
                    }
                }
            }
        }
        // TODO: at this stage, create the player in the game.
        createPlayer(playerName, playerType, "BASIC");
        System.out.println("The size of the players list is: " + PlayersList.getInstance().getList().size());
        sendToHandlers(getHandlers(),"BIM", PlayersList.getInstance().getList().size() + "/10 players joined.");
        if(PlayersList.getInstance().getList().size() == 2){
            getHandlers().get(0).doInformAdmin();
        }
        return true;
    }

    /**
     * This method is called when the game admin requests to start the game.
     * @param gameMode of type GameType, representing the game mode to be played.
     * @precondition a game mode was selected by the admin, and the size of the PlayersList is sufficient.
     * @postcondition a game is created according to the selected game mode
     * @return of type boolean: false if not sufficient players or invalid type, true if start successful.

     */
    public synchronized boolean startGame(String gameMode) {
        if (!(getGameController().getGame().getActivePlayers().size() >= 2)) {
            return false;
        }
        GameType gameType = null;
        System.out.println("\nGameMode is: " + gameMode);
        try {
            gameType = GameType.valueOf(gameMode);
        } catch (IllegalArgumentException e) {
            System.out.println("False parsing.");
            return false;
        }
        // TODO:
        if(gameType == GameType.NORMAL){
            getGameController().createGame(GameType.NORMAL);
            getGameController().setGameType(GameType.NORMAL);
        } else if (gameType == GameType.PROGRESSIVE) {
            getGameController().createGame(GameType.PROGRESSIVE);
            getGameController().setGameType(GameType.PROGRESSIVE);
        }else {
            getGameController().createGame(GameType.SEVEN_O);
            getGameController().setGameType(GameType.SEVEN_O);
        }
        System.out.println("Creating Game Now\n");
        getGameController().gameStart();
        System.out.println("Game Created Successfully");
        gameIsReady();
        System.out.println ("Game Ready: " + isGameReady ());
        return true;
    }

    /**
     * This method is used to check if there is at any point a winner in the game.
     */
    private synchronized void searchForWinner() {
        if (getGameController().getGame().findWinnerInGame() != null) {
            if (getGameController().getGame().getGlobalWinner() != null) {
                ServerMessageManager.getInstance().gameEnded(getGameController().getGame().getGlobalWinner());
                ServerMessageManager.getInstance().sendScoreboard();
                System.out.println(ServerMessageManager.getInstance().scoreboardRepresentation(PlayersList.getInstance().getList()));
                gameCompleted();
                System.exit(0);
            } else if (getGameController().getGame().getRoundWinner() != null) {
                ServerMessageManager.getInstance().roundEnded(getGameController().getGame().getRoundWinner());
                ServerMessageManager.getInstance().sendScoreboard();
                System.out.println(ServerMessageManager.getInstance().scoreboardRepresentation(PlayersList.getInstance().getList()));
                getGameController().getGame().setRoundWinner(null);
                getGameController().getGame().setup();
                ServerMessageManager.getInstance().roundStarted();
                getGameController().getNetworkedGameLogic().firstTurn();
            }
        }
    }

    /**
     * This method collects all the relevant information in order to invoke the applyChoice method in gameLogic.
     * @param card of type String, representing the card that the user played.
     * @param playerName of type String, representing the name of the player.
     * @param playing of type boolean, true if playing, false if picking.
     * @ensures the card played is valid, and is hence applied to the Game state.
     * @return of type boolean, true if all processes successful, false if there was an error.
     */
    public synchronized boolean applyCardPlayed(String card, String playerName, boolean playing) {
        // Find Player from Game:
        Player player = getGameController().findPlayerFromName(playerName);
        // Verify that variable player has the turn:
        if (!isTurn(player) && playing) {
            System.out.println("Not turn!");
            return false;
        }
        // In the event that a player is playing a card:
        if (playing) {
            // Split on whitespace to create card:
            String[] colorValue = card.split(" ");
            Card cardToPlay = new Card(colorValue[0], colorValue[1]);
            // Double-check if the choice is a valid card:
            if(getGameController().getGameType() == GameType.NORMAL){
                if(getGameController().getNetworkedGameLogic().getTableController().validMove(cardToPlay)){
                    getGameController().getNetworkedGameLogic().applyChoice(player, cardToPlay);
                }
            } else if (getGameController().getGameType() == GameType.SEVEN_O) {
                if(getGameController().getNetworkedSeven0GameLogic().getTableController().validMove(cardToPlay)){
                    getGameController().getNetworkedSeven0GameLogic().applyChoice(player, cardToPlay);
                }
            }else{
                if(getGameController().getNetworkedProgressiveGameLogic().getTableController().validMove(cardToPlay)){
                    getGameController().getNetworkedProgressiveGameLogic().applyChoiceProgressive(player, cardToPlay);
                }
            }
            searchForWinner();
        } else {
            if (getGameController().getGameType() == GameType.NORMAL) {
                getGameController().getNetworkedGameLogic().pickNotPlay(player);
            } else if (getGameController().getGameType() == GameType.SEVEN_O) {
                getGameController().getNetworkedSeven0GameLogic().pickNotPlay(player);
            } else {
                getGameController().getNetworkedProgressiveGameLogic().pickNotPlay(player);
            }
        }
        return true;
    }

    /**
     * This method enables the server to remove a player.
     * @param playerName of type String, representing the name.
     * @return of type boolean, true if removal successful, false if player could not be found.
     * @ensures the player entered as a parameter is remove from the list of active players
     */
    public synchronized boolean removePlayer(String playerName) {
        Player playerToRemove = getGameController().findPlayerFromName(playerName); // null represents could not be found.
        if (playerToRemove != null) {
            if(getGameController ().getGameType () == GameType.NORMAL || getGameController ().getGameType () == GameType.SEVEN_O){
                if (getGameController().getNetworkedGameLogic().getCurrentPlayer().equals(playerToRemove)) {
                    moveToNextPlayer();
                    PlayersList.getInstance().removePlayer(playerToRemove);
                    ForfeitedList.getInstance().getList().add(playerToRemove);
                    System.out.println("Players list now contains " + PlayersList.getInstance().getList().size() + " players.");
                } else {
                    PlayersList.getInstance().removePlayer(playerToRemove);
                    ForfeitedList.getInstance().getList().add(playerToRemove);
                    System.out.println("Players list now contains " + PlayersList.getInstance().getList().size() + " players.");
                }
            }else{
                if (getGameController().getNetworkedProgressiveGameLogic().getCurrentPlayer().equals(playerToRemove)) {
                    moveToNextPlayer();
                    PlayersList.getInstance().removePlayer(playerToRemove);
                    ForfeitedList.getInstance().getList().add(playerToRemove);
                    System.out.println("Players list now contains " + PlayersList.getInstance().getList().size() + " players.");
                } else {
                    PlayersList.getInstance().removePlayer(playerToRemove);
                    ForfeitedList.getInstance().getList().add(playerToRemove);
                    System.out.println("Players list now contains " + PlayersList.getInstance().getList().size() + " players.");
                }
            }
            if (PlayersList.getInstance().getList().size() < 2) {
                gameCompleted();
                sendToHandlers(getHandlers(), "GE", "" + TERMINATION_CODE);
                System.out.println("Server is shutting down as not enough players are participating in the game.\n" +
                        "Please restart the server to play another game.");
                System.exit(0);
            }
        } else {
            return false;
        }
        return true;
    }


    /**
     * This method finds the handler corresponding to the name of a player.
     * @param playerName of type String, representing the name of the player.
     * @return of type <>NetworkServerHandler<>.
     */
    protected synchronized NetworkServerHandler findHandlerFromName(String playerName) {
        checkPlayers();
        NetworkServerHandler sH = null;
        for (NetworkServerHandler handler: getHandlers()) {
            if (handler.getClientName().equals(playerName)) {
                sH = handler;
            }
        }
        return sH;
    }

    /**
     * This method checks if it is indeed the turn of the player that is requesting to play a move.
     * @param player of type <>Player<>.
     * @return of type boolean; true if it is their turn, false if not.
     */
    private synchronized boolean isTurn(Player player) {
        if (getGameController ().getGameType ()==GameType.NORMAL){
            return getGameController().getNetworkedGameLogic().getCurrentPlayer().equals(player);
        } else if (getGameController().getGameType() == GameType.SEVEN_O) {
            return getGameController().getNetworkedSeven0GameLogic().getCurrentPlayer().equals(player);
        } else {
            return getGameController().getNetworkedProgressiveGameLogic().getCurrentPlayer().equals(player);
        }

    }

    /**
     * This method returns the index position of the player.
     * @param player of type Player, representing the player.
     * @return of type int, representing the index position of the player.
     */
    private int getPlayerIndex(Player player) {
        return getGameController().getGame().getActivePlayers().indexOf(player);
    }

    /**
     * This method will terminate the handler thread from the game.
     * @param handler of type NetworkServerHandler.
     */
    public synchronized void terminateHandler(NetworkServerHandler handler) {
        try {
            handler.getSocket().close();
        } catch (IOException e) {
            System.out.println();
        }
    }

    /**
     * This method receives the relevant arguments from where it calls the appropriate do-methods on each handler as specified
     * by the protocol codes. It will send appropriate error codes if invalid commands are entered as arguments.
     */
    protected void sendToHandlers(ArrayList<NetworkServerHandler> handlers, String... args) {
        ServerProtocol.ServerCommands command = null;
        try {
            command = ServerProtocol.ServerCommands.valueOf(args[0]);
        } catch (IllegalArgumentException e) {
            System.out.println("Command to be sent could not be parsed.");
        }
        // TODO: Refactor to shorten where possible.
        if (command == null) {
            System.out.println("Error in parsing.");
            for (String argument: args) { // TODO: Remove, after testing completed.
                System.out.println(argument);
            }
        } else {
            for (NetworkServerHandler handler: handlers) {
                if (handler == null) {
                    getHandlers().remove(handler); // TODO: How to remove a null object?
                    System.out.println("Handler was null.");
                } else if (!handler.getSocket().isConnected()) {
                    getHandlers().remove(handler);
                    System.out.println(handler.getClientName() + " handler was disconnected");
                } else {
                    switch(command) {
                        case AC:
                            handler.doAskColour();
                            break;
                        case IAD:
                            handler.doInformAdmin();
                            break;
                        case BPJ:
                            if (args.length == 2) {
                                handler.doBroadcastPlayerJoined(args[1]);
                            } else {
                                System.out.println("Error arguments BPJ");
                            }
                            break;
                        case GST:
                            if (args.length == 2) {
                                handler.doBroadcastGameStarted(args[1]);
                            } else {
                                System.out.println("Error arguments GST");
                            }
                            break;
                        case RST:
                            if (args.length == 1) {
                                handler.doBroadcastRoundStarted();
                            } else {
                                System.out.println("Error arguments RST");
                            }
                            break;
                        case BGI:
                            if (args.length == 5) {
                                handler.doBroadcastGameInformation(args[1], args[2], args[3], args[4]);
                            } else {
                                System.out.println("Error arguments BGI");
                            }
                            break;
                        case BCP:
                            if (args.length == 3) {
                                handler.doBroadcastCardPlayed(args[1], args[2]);
                            } else {
                                System.out.println("Error arguments BCP");
                            }
                            break;
                        case BDC:
                            if (args.length == 2) {
                                handler.doBroadcastDrewCard(args[1]);
                            } else {
                                System.out.println("Error arguments BDC");
                            }
                            break;
                        case BTS:
                            if (args.length == 2) {
                                handler.doBroadcastTurnSkipped(args[1]);
                            } else {
                                System.out.println("Error arguments BTS");
                            }
                            break;
                        case BRS:
                            if (args.length == 2) {
                                handler.doBroadcastReverse(args[1]);
                            } else {
                                System.out.println("Error arguments BRS");
                            }
                            break;
                        case BLG:
                            if (args.length == 2) {
                                handler.doBroadcastLeftGame(args[1]);
                            } else {
                                System.out.println("Error arguments BLG");
                            }
                            break;
                        case RP:
                            if (args.length == 2) {
                                handler.doRemindPlay(args[1]);
                            } else {
                                System.out.println("Error arguments RP");
                            }
                            break;
                        case RE:
                            if (args.length == 2) {
                                handler.doRoundEnded(args[1]);
                            } else {
                                System.out.println("Error arguments RE");
                            }
                            break;
                        case GE:
                            if (args.length == 2) {
                                handler.doGameEnded(args[1]);
                            } else {
                                System.out.println("Error arguments GE");
                            }
                            break;
                        case ERR:
                            if (args.length == 2) {
                                ServerProtocol.Errors error = null;
                                try {
                                    error = ServerProtocol.Errors.valueOf(args[1]);
                                    handler.doSendErrorCode(error);
                                } catch (IllegalArgumentException e) {

                                }
                            } else {
                                System.out.println("Error arguments GST");
                            }
                            break;
                        case BCC:
                            if (args.length == 2) {
                                handler.doBroadcastColourChange(args[1]);
                            } else {
                                System.out.println("Error arguments BCC");
                            }
                            break;
                        case BGM:
                            if(args.length == 2){
                                handler.doBroadcastGameMessage(args[1]);
                            }else{
                                System.out.println("Error arguments BGM");
                            }

                            break;
                        case BM:
                            if (args.length == 2) {
                                handler.doBroadcastMessage(args[1]);
                            } else {
                                System.out.println("Error arguments BM");
                            }
                            break;
                        case DPC:
                            if(args.length == 2){
                                handler.doDrewPlayableCard(args[1]);
                            }else{
                                System.out.println("Error arguments DPC");
                            }
                            break;
                        case PH:
                            if(args.length == 3){
                                handler.doSendProgressiveHand(args[1], args[2]);
                            }else{
                                System.out.println("Error arguments PH");
                            }
                            break;
                        case BIM:
                            if (args.length == 2) {
                                handler.doBroadcastImportantMessage(args[1]);
                            } else {
                                System.out.println("Error arguments BIM");
                            }
                            break;
                    }
                }
            }
        }
    }

    /**
     * This method is for sending specially requested data to a particular handler.
     * @param handler of type NetworkServerHandler, representing the receiving handler.
     */
    protected void sendToHandler(NetworkServerHandler handler, String... args) {
        ArrayList<NetworkServerHandler> handlerInList = new ArrayList<>();
        if (handler != null) {
            handlerInList.add(handler);
            sendToHandlers(handlerInList, args);
        } else {
            System.out.println("Handler is invalid.");
        }
    }

    /**
     * For the purpose of the chat, this method will send the message to all other handlers.
     * @param handler of type NetworkServerHandler, representing the handler that we do not want the message to be sent to.
     * @param args of type String, representing the message.
     */
    public synchronized void sendToOtherHandlers(NetworkServerHandler handler, String... args) {
        ArrayList<NetworkServerHandler> handlersList = new ArrayList<>();
        if (handler != null) {
            for (NetworkServerHandler nsh: getHandlers()) {
                if (!nsh.equals(handler)) {
                    handlersList.add(handler);
                }
            }
            sendToHandlers(handlersList, args);
        } else {
            printToMain("Received invalid chat command from a handler that is potentially null.");
        }
    }

    public void colorDecisionFW(String choice) {

    }

    /**
     * This is used in the Seven 0 game mode. When a player plays a seven he has to choose one other player to switch
     * hands with, this method will switch their hands.
     * @param playerName other player who has been chosen to switch hands with
     * @precondition a seven was played and a player to switch hands with was chosen
     * @postcondition the current player and the player who was chosen switch their hands
     */
    public void makeChoiceSeven(String playerName, String card) {
        Player otherPlayer = getGameController().findPlayerFromName(playerName);
        ServerMessageManager.getInstance().handsSwapped(playerName, getGameController().getNetworkedSeven0GameLogic().getCurrentPlayer().getName());
        getGameController().getNetworkedSeven0GameLogic().removeCardString(card); // removes
        Hand temp = getGameController().getNetworkedSeven0GameLogic().getCurrentPlayer().getPlayerHand();
        getGameController().getNetworkedSeven0GameLogic().switchHandsSeven0(otherPlayer, temp);
        applyCardPlayed(card, getGameController().getNetworkedSeven0GameLogic().getCurrentPlayer().getName(), true);
    }

    /**
     * The run method of the server is first of all responsible for waiting for connections. Once at least two and at most
     * ten players have connected and a game mode was selected, it will keep listening for input until there is either a
     * game winner or too many players disconnect, making a game of uno unplayable.
     */
    @Override
    public void run() {
        if (isCompServer()) {
            startGame(testingGameMode);
        } else {
            listenForConnections();
        }
        // check for winner and round winner!
        while (!gameOver) {
            if (gameReady) {
                getGameController().getGame().findWinnerInGame();
                searchForWinner();
            }
        }
    }

    public static void main(String[] args) {;
        Scanner scanner = new Scanner(System.in);
        boolean validInput = false;
        GameTUI gameTUI1 = new GameTUI();
        NetworkServer server = new NetworkServer(gameTUI1);
        String resultText = "";
        while (!validInput) {
            System.out.print("You have launched the Server for the Uno Game. Would you like to conduct a Computer Player Test? Please type Y/N (case sensitive):\n> ");
            String text = scanner.nextLine();
            if (text.equals("Y")) {
                resultText = text;
                validInput = true;
            } else if (text.equals("N")) {
                resultText = text;
                validInput = true;
            } else {
                System.out.println("VALID INPUT ONLY!");
            }
        }
        validInput = false;
        // Collect Game-Mode for Testing and Number of Computer Players:
        String gameMode = "";
        int computerCount = 0;
        if (resultText.equals("Y")) {
            while (!validInput) {
                System.out.print("Wonderful. Please type 1, 2, or 3 corresponding to the GameModes:  1) Regular  2) Seven-O  3) Progressive\n> ");
                resultText = scanner.nextLine();
                if (resultText.equals("1")) {
                    gameMode = GameType.NORMAL.toString();
                    validInput = true;
                } else if (resultText.equals("2")) {
                    gameMode = GameType.SEVEN_O.toString();
                    validInput = true;
                } else if (resultText.equals("3")) {
                    gameMode = GameType.PROGRESSIVE.toString();
                    validInput = true;
                } else {
                    System.out.println("Enter valid input please.");
                }
            }
            validInput = false;
            while (!validInput) {
                System.out.print("Please type how many Computer Players you would like to test with, between 2 and 10.\n> ");
                resultText = scanner.nextLine();
                try {
                    computerCount = Integer.parseInt(resultText);
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a number.");
                }
                if (computerCount >= 2 && computerCount <= 10) {
                    validInput = true;
                } else {
                    System.out.println("Number must be in range 2-10 (inclusive).");
                }
            }
            server.setCompServer(true);
            server.setTestingGameMode(gameMode);
            for (int i = 0; i < computerCount; i++) {
                String name = "BOT" + (i+1);
                server.createPlayer(name, "computer_player", "BASIC");
            }
        }
        Thread serverThread = new Thread(server);
        serverThread.start();
    }


}
