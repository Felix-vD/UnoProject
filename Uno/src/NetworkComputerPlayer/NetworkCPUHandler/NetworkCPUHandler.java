////package NetworkComputerPlayer.NetworkCPUHandler;
////
////import NetworkClient.NetworkCard.NetworkCard;
////import NetworkClient.PlayerStates;
////import NetworkComputerPlayer.Contract.ClientProtocol;
////import NetworkComputerPlayer.NetworkComputerPlayer;
////import NetworkServer.Contract.PackageActions;
////import NetworkServer.ServerProtocol.ServerProtocol;
////
////import java.io.*;
////import java.net.Socket;
////import java.util.concurrent.TimeUnit;
////
////public class NetworkCPUHandler implements ClientProtocol, PackageActions, Runnable {
////    // FIELD VARIABLES:
////    private String playerName;
////    private Socket socket;
////    private NetworkComputerPlayer CPU;
////    private BufferedReader inStream;
////    private PrintWriter outStream;
////
////    // CONSTRUCTOR:
////
////    /**
////     * Constructor creates an instance of NetworkCPU handler.
////     * @param socket of type Socket, representing connection socket.
////     * @param CPU of type NetworkComputerPlayer, representing the external Computer Player to manage.
////     */
////    public NetworkCPUHandler(String playerName, Socket socket, NetworkComputerPlayer CPU) {
////        this.socket = socket;
////        this.CPU = CPU;
////        this.playerName = playerName;
////        try {
////            inStream = new BufferedReader(new InputStreamReader(socket.getInputStream()));
////            outStream = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
////        } catch (IOException e) {
////
////        }
////
////    }
////
////    // SENDER: -------------------
////    public void sendThroughSocket(String message) {
//////        try {
//////            outStream = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
////            if (socket != null && socket.isConnected() && !outStream.checkError()) {
////                outStream.println(message);
////                outStream.flush();
////                getCPU().getNcTUI().regularMessage("Client Handler sent: " + message);
////            }
//////        } catch (IOException e) {
//////        }
////    }
////
////    // RUN METHOD ----------------
////
////    @Override
////    public void run() {
////        doMakeHandshake(playerName, "Human");
////        try {
////            inStream = new BufferedReader(new InputStreamReader(socket.getInputStream()));
////        } catch (IOException e) {
////            throw new RuntimeException(e);
////        }
////        while (socket != null && socket.isConnected()) {
////            try {
////                handleInputFromSocket(inStream.readLine());
////            } catch (IOException e) {
////                System.out.println("Exception from reading!");
////            }
////        }
////        getCPU().setTerminationStatus(true);
////    }
////
////    // GETTER:
////
////    public NetworkComputerPlayer getCPU() {
////        return CPU;
////    }
////
////    /**
////     * Method assesses whether input is valid; if so, it handles the appropriate requests.
////     * @param input of type String, representing the input received over the server.
////     */
////    public void handleInputFromSocket(String input) {
////        String[] args = dataUnpacker(input);
////        if (args.length == 0) {
////            handleSendErrorCode(ServerProtocol.Errors.E003.getMessage());
////        }
////        if (args[0].equals("EO06")) {
////            handleSendErrorCode(args[0]);
////        } else {
////            ServerProtocol.ServerCommands command = ServerProtocol.ServerCommands.valueOf(args[0]);
////            if (args.length == 1) {
////                if (command.equals(ServerProtocol.ServerCommands.AH)) {
////                    handleAcceptHandshake(); // Will simply print to SOUT for testing: CPU Connected.
////                } else if (command.equals(ServerProtocol.ServerCommands.IAD)) {
////                    handleInformAdmin(); // Need to add Administrative Procedures on NetworkCPU.
////                } else if (command.equals(ServerProtocol.ServerCommands.RST)) {
////                    handleBroadcastRoundStarted(); // Will simply print to SOUT that it is participating in the round.
////                }
////            } else if (args.length == 2) {
////                if (command.equals(ServerProtocol.ServerCommands.BPJ)) {
////                    handleBroadcastPlayerJoined(args[1]); // Print player joined.
////                } else if (command.equals(ServerProtocol.ServerCommands.GST)) {
////                    handleBroadcastGameStarted(args[1]); // Print
////                } else if (command.equals(ServerProtocol.ServerCommands.BDC)) {
////                    handleBroadcastDrewCard(args[1]); // Print
////                } else if (command.equals(ServerProtocol.ServerCommands.BTS)) {
////                    handleBroadcastTurnSkipped(args[1]);
////                } else if (command.equals(ServerProtocol.ServerCommands.BRS)) {
////                    handleBroadcastReverse(args[1]);
////                } else if (command.equals(ServerProtocol.ServerCommands.BLG)) {
////                    handleBroadcastLeftGame(args[1]);
////                } else if (command.equals(ServerProtocol.ServerCommands.RP)) {
////                    handleRemindPlay("15"); // Print player joined.
////                } else if (command.equals(ServerProtocol.ServerCommands.RE)) {
////                    handleRoundEnded(args[1]); // Print
////                } else if (command.equals(ServerProtocol.ServerCommands.GE)) {
////                    handleGameEnded(args[1]); // Print
////                } else if (command.equals(ServerProtocol.ServerCommands.LOL)) {
////                    handleBroadcastListOfLobbies(args[1]);
////                } else if (command.equals(ServerProtocol.ServerCommands.BCL)) {
////                    handleBroadcastCreatedLobby(args[1]);
////                } else if (command.equals(ServerProtocol.ServerCommands.BJL)) {
////                    handleBroadcastPlayerJoinedLobby(args[1]);
////                } else if (command.equals(ServerProtocol.ServerCommands.BM)) {
////                    handleBroadcastMessage(args[1]); // Print
////                } else if (command.equals(ServerProtocol.ServerCommands.BUNO)) {
////                    handleBroadcastSayUNO(); // why is this here?
////                }
////            } else if (args.length == 3) {
////                if (command.equals(ServerProtocol.ServerCommands.BCP)) {
////                    handleBroadcastCardPlayed(args[1], args[2]);
////                }
////            } else if (args.length == 4) {
////                if (command.equals(ServerProtocol.ServerCommands.BGI)) {
////                    handleBroadcastGameInformation(args[1], args[2], args[3]);
////                }
////            } else {
////                System.out.println("I received an invalid, unknown command from what I know. Reporting error to host...");
////                handleSendErrorCode(ServerProtocol.Errors.E001.toString());
////            }
////        }
////    }
////
////    @Override
////    public void handleAcceptHandshake() {
////        getCPU().getNcTUI().message("Handshake Successful. Preparing to dominate...");
////    }
////
////    @Override
////    public void handleInformAdmin() {
////        getCPU().getNcTUI().message("I am the admin.");
////        try {
////            TimeUnit.SECONDS.sleep(30);
////        } catch (InterruptedException e) {
////
////        }
////        doStartGame("NORMAL");
//////        HashMap<String, String> map = getCPU().adminAddComputerPlayers(0); // Change later.
//////        for(Map.Entry<String, String> pair: map.entrySet()) {
//////            doAddComputerPlayer(pair.getKey(), pair.getValue());
//////        }
////    }
////
////    @Override
////    public void handleBroadcastPlayerJoined(String playerName) {
////        getCPU().getNcTUI().regularMessage(playerName + " joined.");
////    }
////
////    @Override
////    public void handleBroadcastGameStarted(String gameMode) {
////        getCPU().getNcTUI().regularMessage("Starting " + gameMode + ".");
////    }
////
////    @Override
////    public void handleBroadcastRoundStarted() {
////        getCPU().getNcTUI().regularMessage("Starting the round.");
////    }
////
////    @Override
////    public void handleBroadcastGameInformation(String topCard, String playerHand, String playersList) {
////        // RESET HAND:
////        getCPU().resetHand();
////        String output = "";
////        // TOP CARD:
////        output += "The current top card is: " + topCard + "\nThe player order is: ";
////        String[] tcParts = topCard.split(" ");
////        NetworkCard tc = new NetworkCard(tcParts[0], tcParts[1]);
////        getCPU().setTopCard(tc);
////        // PLAYER-ORDER:
////        String[] players = playersList.split(";");
////        for (int i = 0; i < players.length; i++) {
////            String[] playerComponents = players[i].split(":"); // 0: name, 1: # cards, 2: score
////            output += (i+1) + ") ";
////            if (i == 0) {
////                output += "(DEALER) ";
////            }
////            output += playerComponents[0] + " (" + playerComponents[1] + " cards, " + playerComponents[2] + " points)" + "  ";
////        }
////        output += "\n";
////        // HAND:
////        String[] cards = playerHand.split(":");
////        int counter = 1;
////        for (int i = 0; i < cards.length; i++) {
////            String[] cardParts = cards[i].split(" ");
////            NetworkCard c = new NetworkCard(cardParts[0], cardParts[1]);
////            // ADDING CARD:
////            getCPU().getHand().add(c);
////            output += counter + ") " + cards[i] + "     ";
////            counter++;
////        }
////        output += "\n";
////        boolean toSet = false;
////        if (isYourTurn.equals("true")) {
////            getCPU().getNcTUI().regularMessage("Info: " + isYourTurn);
////            toSet = true;
////            output += "It is your turn! You have 30 seconds.\n";
////            getCPU().getNcTUI().messageScanner(output);
////        } else {
////            toSet = false;
////            output += "Waiting for player to make move...";
////            getCPU().getNcTUI().message(output);
////        }
////        handleSetTurn(toSet);
////        getCPU().getNcTUI().message("Turn set to: " + toSet);
////    }
////    /**
////     *
////     *
////     */
////    public void handleBroadcastGameMessage(String yourTurn){
////        String output = "\n";
////        switch (yourTurn){
////            case "ASKC":
////                getCPU().setPlayerState(PlayerStates.COLOR_CHOICE);
////                //handleAskColor();
////                break;
////            case"DPC":
////                getCPU().setPlayerState(PlayerStates.DREW_PLAYABLE_CARD);
////                break;
////            case "TURN":
////                getCPU().setPlayerState(PlayerStates.TURN);
////                setTurn();
////                output += "It is your turn! You have 30 seconds.\n";
////                getClient().getNcTUI().messageScanner(output);
////                break;
////            case "MC7":
////                getClient().setPlayerState(PlayerStates.MAKE_CHOICE_7);
////                break;
////            case "false":
////                getClient().setPlayerState(PlayerStates.WAITING);
////                output += "Waiting for player to make move...";
////                getClient().getNcTUI().message(output);
////                break;
////
////
////        }
////
////    }
////
////    public void handleSetTurn(boolean turn) {
////        getCPU().setTurn(turn);
////        synchronized(getCPU()) {
////            getCPU().notifyAll();
////        }
////    }
////
////    @Override
////    public void handleBroadcastCardPlayed(String playerName, String playedCard) {
////        getCPU().getNcTUI().message(playerName + " played a " + playedCard + ".");
////    }
////
////    @Override
////    public void handleBroadcastDrewCard(String playerName) {
////        getCPU().getNcTUI().message(playerName + " drew a card.");
////    }
////
////    @Override
////    public void handleBroadcastTurnSkipped(String playerName) {
////        String message = "";
////        if (playerName.equals(getCPU().getName())) {
////            message += "Your turn was skipped!";
////        } else {
////            message += playerName + "'s turn was skipped!";
////        }
//    }
//
//    @Override
//    public void handleBroadcastPlayerJoined(String playerName) {
//        getCPU().getNcTUI().regularMessage(playerName + " joined.");
//    }
//
//    @Override
//    public void handleBroadcastGameStarted(String gameMode) {
//        getCPU().getNcTUI().regularMessage("Starting " + gameMode + ".");
//    }
//
//    @Override
//    public void handleBroadcastRoundStarted() {
//        getCPU().getNcTUI().regularMessage("Starting the round.");
//    }
//
//    @Override
//    public void handleBroadcastGameInformation(String topCard, String playerHand, String playersList, String isYourTurn) {
//        // RESET HAND:
//        getCPU().resetHand();
//        String output = "";
//        // TOP CARD:
//        output += "The current top card is: " + topCard + "\nThe player order is: ";
//        String[] tcParts = topCard.split(" ");
//        NetworkCard tc = new NetworkCard(tcParts[0], tcParts[1]);
//        getCPU().setTopCard(tc);
//        // PLAYER-ORDER:
//        String[] players = playersList.split(";");
//        for (int i = 0; i < players.length; i++) {
//            String[] playerComponents = players[i].split(":"); // 0: name, 1: # cards, 2: score
//            output += (i+1) + ") ";
//            if (i == 0) {
//                output += "(DEALER) ";
//            }
//            output += playerComponents[0] + " (" + playerComponents[1] + " cards, " + playerComponents[2] + " points)" + "  ";
//        }
//        output += "\n";
//        // HAND:
//        String[] cards = playerHand.split(":");
//        int counter = 1;
//        for (int i = 0; i < cards.length; i++) {
//            String[] cardParts = cards[i].split(" ");
//            NetworkCard c = new NetworkCard(cardParts[0], cardParts[1]);
//            // ADDING CARD:
//            getCPU().getHand().add(c);
//            output += counter + ") " + cards[i] + "     ";
//            counter++;
//        }
//        output += "\n";
//        boolean toSet = false;
//        if (isYourTurn.equals("true")) {
//            getCPU().getNcTUI().regularMessage("Info: " + isYourTurn);
//            toSet = true;
//            output += "It is your turn! You have 30 seconds.\n";
//            getCPU().getNcTUI().messageScanner(output);
//        } else {
//            toSet = false;
//            output += "Waiting for player to make move...";
//            getCPU().getNcTUI().message(output);
//        }
//        handleSetTurn(toSet);
//        getCPU().getNcTUI().message("Turn set to: " + toSet);
//    }
//
//    public void handleSetTurn(boolean turn) {
//        getCPU().setTurn(turn);
//        synchronized(getCPU()) {
//            getCPU().notifyAll();
//        }
//    }
//
//    @Override
//    public void handleBroadcastCardPlayed(String playerName, String playedCard) {
//        getCPU().getNcTUI().message(playerName + " played a " + playedCard + ".");
//    }
//
//    @Override
//    public void handleBroadcastDrewCard(String playerName) {
//        getCPU().getNcTUI().message(playerName + " drew a card.");
//    }
//
//    @Override
//    public void handleBroadcastTurnSkipped(String playerName) {
//        String message = "";
//        if (playerName.equals(getCPU().getName())) {
//            message += "Your turn was skipped!";
//        } else {
//            message += playerName + "'s turn was skipped!";
//        }
//        getCPU().getNcTUI().message(message);
//    }
//
//    @Override
//    public void handleBroadcastReverse(String direction) {
//        getCPU().getNcTUI().message("A reverse was played and the direction was changed to " + direction + ".");
//    }
//
//    @Override
//    public void handleBroadcastLeftGame(String playerName) {
//        getCPU().getNcTUI().message(playerName + " left the game.");
//    }
//
//    @Override
//    public void handleRemindPlay(String timeLeft) {
//        getCPU().getNcTUI().message("You have " + timeLeft + " seconds left.");
//    }
//
//    @Override
//    public void handleRoundEnded(String playerName) {
//        getCPU().getNcTUI().message("The round is completed. " + playerName + " won the round!");
//    }
//
//    @Override
//    public void handleGameEnded(String playerName) {
//        getCPU().getNcTUI().message("The game has ended. " + playerName + " has won the game!");
//    }
//
//    @Override
//    public void handleSendErrorCode(String errorCode) {
//        ServerProtocol.Errors error = ServerProtocol.Errors.valueOf(errorCode);
//        getCPU().getNcTUI().message(error.getMessage());
//    }
//
//    @Override
//    public void handleBroadcastListOfLobbies(String lobbiesList) {
//        getCPU().getNcTUI().regularMessage(lobbiesList);
//    }
//
//    @Override
//    public void handleBroadcastCreatedLobby(String lobbyName) {
//        getCPU().getNcTUI().regularMessage(lobbyName);
//    }
//
//    @Override
//    public void handleBroadcastPlayerJoinedLobby(String playerName) {
//        getCPU().getNcTUI().regularMessage(playerName + " joined the lobby.");
//    }
//
//    @Override
//    public void handleBroadcastMessage(String message) {
//        getCPU().getNcTUI().regularMessage(message);
//    }
//
//    @Override
//    public void handleBroadcastSayUNO() {
//        getCPU().getNcTUI().regularMessage("Someone said UNO. I have been defeated...");
//    }
//
//    @Override
//    public void handleDrewPlayableCard(String playableCard) {
//
//    }
//
//    @Override
//    public void handleAskColor() {
//
//    }
//
//    @Override
//    public void handleBroadcastColorChange(String color) {
//
//    }
//
//    @Override
//    public void handleBroadcastGameMessage(String... args) {
//
//    }
//
//    @Override
//    public void handleProgressiveHand(String cardsList, String cardQuantity) {
//
//    }
//
//    @Override
//    public void doMakeHandshake(String playerName, String playerType) {
//        String output = dataPackager(ClientCommand.MH.toString(), playerName, playerType);
//        sendThroughSocket(output);
//    }
//
//    @Override
//    public void doAddComputerPlayer(String playerName, String strategy) {
//        String output = dataPackager(ClientCommand.ACP.toString(), playerName, strategy);
//        sendThroughSocket(output);
//    }
//
//    @Override
//    public void doStartGame(String gameMode) {
//        String output = dataPackager(ClientCommand.SG.toString(), gameMode);
//        sendThroughSocket(output);
//    }
//
//    @Override
//    public void doPlayCard(String card) {
//        String output = dataPackager(ClientCommand.PC.toString(), card);
//        sendThroughSocket(output);
//    }
//
//    @Override
//    public void doDrawCard() {
//        String output = dataPackager(ClientCommand.DC.toString());
//        sendThroughSocket(output);
//    }
//
//    @Override
//    public void doLeaveGame() {
//        String output = dataPackager(ClientCommand.LG.toString());
//    }
//
//    @Override
//    public void doCreateLobby(String lobbyName) {
//        String output = dataPackager(ClientCommand.CL.toString(), lobbyName);
//        sendThroughSocket(output);
//    }
//
//    @Override
//    public void doJoinLobby(String lobbyName) {
//        String output = dataPackager(ClientCommand.JL.toString(), lobbyName);
//        sendThroughSocket(output);
//    }
//
//    @Override
//    public void doSendMessage(String message) {
//        String output = dataPackager(ClientCommand.SM.toString(), message);
//        sendThroughSocket(output);
//    }
//
//    @Override
//    public void doSayUno() {
//        String output = dataPackager(ClientCommand.UNO.toString());
//        sendThroughSocket(output);
//    }
//
//    @Override
//    public void doRetainCard(String choice) {
//
//    }
//
//    @Override
//    public void doColorChoice(String color) {
//
//    }
//
//    @Override
//    public void doMakeChoiceSeven(String playerName, String card) {
//
//    }
//
//    @Override
//    public void doPlayProgressiveCard(String card) {
//
//    }
//
//    @Override
//    public void doDrawProgressiveCards() {
//
//    }
//}
