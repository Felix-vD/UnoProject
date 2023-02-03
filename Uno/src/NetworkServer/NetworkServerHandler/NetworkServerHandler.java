package NetworkServer.NetworkServerHandler;

import NetworkComputerPlayer.Contract.ClientProtocol;
import NetworkServer.Contract.HandlerActions;
import NetworkServer.Contract.PackageActions;
import NetworkServer.NetworkServer;
import NetworkServer.ServerProtocol.ServerProtocol;

import java.io.*;
import java.net.Socket;

public class NetworkServerHandler implements Runnable, PackageActions, ServerProtocol, HandlerActions {
    // FIELD VARIABLES:
    private Socket socket;
    private String clientName;
    private NetworkServer server;
    private int strikes;
    private BufferedReader in;
    private PrintWriter out;
    private boolean canTerminate;

    // CONSTRUCTOR:
    public NetworkServerHandler(Socket socket, NetworkServer server) {
        this.socket = socket;
        this.server = server;
        this.clientName = "";
        this.strikes = 0;
    }

    // SET UP SOCKET CONNECTION ------------------------------------------------------------------------
    private void setUpConnection() {
        try {
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
        } catch (IOException e) {
            server.printToMain("Exception in creating streams!");
        }
    }

    // RUN METHOD: ------------------------------------------------------------------------
    @Override
    public void run() {
        setUpConnection();
        server.printToMain("Server Handler activated.");
        while (!canTerminate) {
            try {
                readInputFromSocket(in.readLine());
            } catch (IOException e) {
                server.printToMain("Socket Crashed!");
                handleClientDisconnected();
                this.canTerminate = true;
            }
        }
        server.printToMain("\nHandler for " + getClientName() + " has disconnected.");
    }

    // READ METHOD FROM CLIENT -----------------------------------------------------------------

    /**
     * This method reads input provided by the client and handles that input accordingly, based on the server protocol
     * code attached to the input.
     * @param input of type String, representing packaged data coming from the socket.
     */
    @Override
    public void readInputFromSocket(String input) {
        server.printToMain("Preparing to handle input: " + input);
        // Unpack data (split on delimiter):
        String[] args = dataUnpacker(input);
        // args.length == 0 --> invalid.
        if (args.length == 0) {
            doSendErrorCode(Errors.E003);
        } else if (args[0].startsWith("E0")) {
            // handle error code here:
        } else {
            ClientProtocol.ClientCommand command = ClientProtocol.ClientCommand.valueOf(args[0]);
            if (args.length == 1) {
                if (command.equals(ClientProtocol.ClientCommand.DC)) {
                    server.printToMain("\nDrawing Card.");
                    handleDrawCard();

                } else if (command.equals(ClientProtocol.ClientCommand.LG)) {
                    server.printToMain("\nLeaving.");
                    handleLeaveGame();

                } else if (command.equals(ClientProtocol.ClientCommand.UNO)) {
                    server.printToMain("\nSaid Uno.");
                    handleSayUno();
                } else if (command.equals(ClientProtocol.ClientCommand.PDC)) {
                    server.printToMain("\nProgressiveDrawCard.");
                    handleProgressiveDrawCard();
                }
            } else if (args.length == 2) {
                if (command.equals(ClientProtocol.ClientCommand.SG)) {
                    server.printToMain("\n" + command.toString());
                    handleStartGame(args[1]);

                } else if (command.equals(ClientProtocol.ClientCommand.PC)) {
                    server.printToMain("\n" + command.toString());
                    handlePlayCard(args[1]);

                } else if (command.equals(ClientProtocol.ClientCommand.CL)) {
                    server.printToMain("\n" + command.toString());
                    handleCreateLobby(args[1]);

                } else if (command.equals(ClientProtocol.ClientCommand.JL)) {
                    server.printToMain("\n" + command.toString());
                    handleJoinLobby(args[1]);

                } else if (command.equals(ClientProtocol.ClientCommand.SM)) {
                    server.printToMain("\n" + command.toString());
                    handleSendMessage(args[1]);

                } else if (command.equals(ClientProtocol.ClientCommand.RC)) {
                    server.printToMain("\n" + command.toString());
                    handleRetainCard(args[1]);

                } else if (command.equals(ClientProtocol.ClientCommand.CC)) {
                    server.printToMain("\n" + command.toString());
                    handleColorChoice(args[1]);
                } else if (command.equals(ClientProtocol.ClientCommand.PRC)) {
                    server.printToMain("\n" + command);
                    handleProgressivePlayCard(args[1]);
                }
            } else if (args.length == 3) {
                if (command.equals(ClientProtocol.ClientCommand.MH)) {
                    server.printToMain("\n" + command.toString());
                    handleHandshake(args[1], args[2]);

                } else if (command.equals(ClientProtocol.ClientCommand.ACP)) {
                    server.printToMain("\n" + command.toString());
                    handleAddComputerPlayer(args[1], args[2]);

                } else if (command.equals(ClientProtocol.ClientCommand.MC7)) {
                    server.printToMain("\n" + command.toString());
                    handleMakeChoiceSeven(args[1], args[2]);
                }
            } else {
                // Invalid Argument Size:
                doSendErrorCode(Errors.E003);
            }
        }
    }

    // SEND METHOD TO CLIENT -----------------------------------------
    @Override
    public void sendThroughSocket(String message) {
        System.out.println("Server Handler for " + getClientName() + " sent: " + message);
        synchronized (out) {
            out.println(message);
        }
    }

    // GETTERS ---------------------------------------------------

    /**
     * Returns the socket used for the connection with the client.
     * @return of type Socket, representing the socket.
     */
    public Socket getSocket() {
        return this.socket;
    }

    /**
     * This method returns the name of the player that the ServerHandler is managing.
     * @return of type String, representing the name of the player.
     */
    public String getClientName() {
        return this.clientName;
    }

    // SETTERS ---------------------------------------------------

    /**
     * This method sets the player name according to what is passed.
     */
    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    // HANDLE METHODS --------------------------------------------------

    @Override
    public void handleHandshake(String playerName, String playerType) {
        setClientName(playerName);
        System.out.println("\nReceived Player Name: " + playerName);
        if (!server.validName(playerName, playerType, this)) {
            doSendErrorCode(Errors.E002);
            System.out.println("Invalid name: " + playerName);
            setClientName("");
        } else {
            doAcceptHandshake();
        }
    }

    @Override
    public void handleAddComputerPlayer(String playerName, String strategy) {
        if (!server.createPlayer(playerName, "computer_player", strategy)) {
            doSendErrorCode(Errors.E011);
        }
    }

    @Override
    public void handleStartGame(String gameMode) {
        if (!server.startGame(gameMode)) {
            doSendErrorCode(Errors.E006);
        }
    }

    @Override
    public void handlePlayCard(String card) {
        System.out.println("\nCard to be played by " + getClientName() + " is: " + card);
        if (!server.applyCardPlayed(card, getClientName(), true)) {
            doSendErrorCode(Errors.E010);
        }
    }

    @Override
    public void handleDrawCard() {
        if (!server.applyCardPlayed("", getClientName(), false)) {
            doSendErrorCode(Errors.E010);
        }
    }

    @Override
    public void handleLeaveGame() {
        if (!server.removePlayer(getClientName())) {
            doSendErrorCode(Errors.E008);
        }
    }

    @Override
    public void handleCreateLobby(String lobbyName) {

    }

    @Override
    public void handleJoinLobby(String lobbyName) {

    }

    @Override
    public void handleSendMessage(String message) {
        String[] args = dataUnpacker(message);
        server.sendToOtherHandlers(this, args);
    }

    @Override
    public void handleSayUno() {

    }

    @Override
    public void handleRetainCard(String choice) {

        server.moveToNextPlayer();
    }

    @Override
    public void handleColorChoice(String color) {
        server.colorDecisionFW(color);
    }

    @Override
    public void handleMakeChoiceSeven(String playerName, String card) {
        server.makeChoiceSeven(playerName, card);
    }

    @Override
    public void handleProgressiveDrawCard() {
        server.getGameController().getNetworkedProgressiveGameLogic().pickUpCardsVoluntarily();
    }

    @Override
    public void handleProgressivePlayCard(String card) {
        if (!server.applyCardPlayed(card, getClientName(), true)) {
            doSendErrorCode(Errors.E010);
        }
    }


    //DO METHODS -------------------------------------------------------------------------------------------------------

    @Override
    public void doAcceptHandshake() {
        String message = dataPackager(ServerCommands.AH.toString());
        sendThroughSocket(message);
    }

    @Override
    public void doInformAdmin() {
        String message = dataPackager(ServerCommands.IAD.toString());
        sendThroughSocket(message);
    }

    @Override
    public void doBroadcastPlayerJoined(String playerName) {
        String message = dataPackager(ServerCommands.BPJ.toString(), playerName);
        sendThroughSocket(message);
    }

    @Override
    public void doBroadcastGameStarted(String gameMode) {
        String message = dataPackager(ServerCommands.GST.toString(), gameMode);
        sendThroughSocket(message);
    }

    @Override
    public void doBroadcastRoundStarted() {
        String message = dataPackager(ServerCommands.RST.toString());
        sendThroughSocket(message);
    }

    @Override
    public void doBroadcastGameInformation(String topCard, String playerHand, String playersList,String yourTurn) {
        String message = dataPackager(ServerCommands.BGI.toString(), topCard, playerHand, playersList, yourTurn);
        sendThroughSocket(message);
    }

    @Override
    public void doBroadcastCardPlayed(String playerName, String playedCard) {
        String message = dataPackager(ServerCommands.BCP.toString(), playerName, playedCard);
        sendThroughSocket(message);
    }

    @Override
    public void doBroadcastDrewCard(String playerName) {
        String message = dataPackager(ServerCommands.BDC.toString(), playerName);
        sendThroughSocket(message);
    }

    @Override
    public void doBroadcastTurnSkipped(String playerName) {
        String message = dataPackager(ServerCommands.BTS.toString(), playerName);
        sendThroughSocket(message);
    }

    @Override
    public void doBroadcastReverse(String direction) {
        String message = dataPackager(ServerCommands.BRS.toString(), direction);
        sendThroughSocket(message);
    }

    @Override
    public void doBroadcastLeftGame(String playerName) {
        String message = dataPackager(ServerCommands.BLG.toString(), playerName);
        sendThroughSocket(message);
    }

    @Override
    public void doRemindPlay(String timeLeft) {
        String message = dataPackager(ServerCommands.RP.toString(), timeLeft);
        sendThroughSocket(message);
    }

    @Override
    public void doRoundEnded(String winnerName) {
        String message = dataPackager(ServerCommands.RE.toString(), winnerName);
        sendThroughSocket(message);
    }

    @Override
    public void doGameEnded(String winnerName) {
        String message = dataPackager(ServerCommands.GE.toString(), winnerName);
        sendThroughSocket(message);
    }

    @Override
    public void doSendErrorCode(Errors errorCode) {
        String message = dataPackager(errorCode.toString());
        sendThroughSocket(message);
    }

    @Override
    public void doDrewPlayableCard(String card) {
        String message = dataPackager(ServerCommands.DPC.toString(), card);
        sendThroughSocket(message);
    }

    @Override
    public void doAskColour() {
        String message = dataPackager(ServerCommands.AC.toString());
        sendThroughSocket(message);
    }

    @Override
    public void doBroadcastColourChange(String colour) {
        String message = dataPackager(ServerCommands.BCC.toString());
        sendThroughSocket(message);
    }

    @Override
    public void doBroadcastGameMessage(String... message) {
        String output = "";
        for (String m: message) {
            output += message;
        }
        sendThroughSocket(output);
    }

    @Override
    public void handleClientDisconnected() {
        server.printToMain("\n" + getClientName() + " disconnected.");
        if (server.isGameReady()) {
            server.removePlayer(getClientName());
            server.processDisconnect(getClientName());
        }
        server.terminateHandler(this);
    }

    @Override
    public void doBroadcastListOfLobbies(String lobbiesList) {

    }

    @Override
    public void doBroadcastCreatedLobby(String lobbyName) {

    }

    @Override
    public void doBroadcastPlayerJoinedLobby(String playerName) {

    }

    @Override
    public void doBroadcastMessage(String message) {
        String output = dataPackager(ServerCommands.BM.toString(), message);
        sendThroughSocket(output);
    }

    @Override
    public void doBroadcastSayUNO(String playerName) {

    }

    public void doBroadcastImportantMessage(String message) {
        String output = dataPackager(ServerCommands.BIM.toString(), message);
        sendThroughSocket(output);
    }

    @Override
    public void doSendProgressiveHand(String cardsList, String amountOfCards) {
        String output = dataPackager(ServerCommands.PH.toString(), cardsList, amountOfCards);
        sendThroughSocket(output);
    }


}