package NetworkClient;

import NetworkClient.NetworkCard.NCColor;
import NetworkClient.NetworkCard.NCValue;
import NetworkClient.NetworkCard.NetworkCard;
import NetworkClient.NetworkClientHandler.NetworkClientHandler;
import NetworkClient.NetworkClientTUI.NetworkClientTUI;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.rmi.activation.ActivationGroup_Stub;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class NetworkClient implements Runnable {
    // FIELD VARIABLES ---------------------------------------------------------------------------------------------------------
    private Socket socket;
    private String name;
    private NetworkClientTUI ncTUI;
    private NetworkCard topCard;
    private NCColor topColor;
    private ArrayList<NetworkCard> hand;
    private HashMap<String, NCColor> wildOptions;
    private NetworkClientHandler handler;
    private boolean canTerminate;
    private PlayerStates playerState;
    private String pickedCard;
    private String[] gamePlayers;
    private String gameType;
    private ArrayList<NetworkCard> progressiveHand;
    private int progressiveBuffer;

    // CONSTRUCTOR ---------------------------------------------------------------------------------------------------------

    /**
     * The constructor to create a NetworkClient thread that reads from System.in when asked.
     */
    public NetworkClient() {
        this.name = "";
        ncTUI = new NetworkClientTUI();
        this.topCard = null;
        this.topColor = null;
        this.hand = new ArrayList<>();
        this.canTerminate = false;
        this.wildOptions = new HashMap<>();
        wildOptions.put("B", NCColor.BLUE);
        wildOptions.put("G", NCColor.GREEN);
        wildOptions.put("Y", NCColor.YELLOW);
        wildOptions.put("R", NCColor.RED);
        this.playerState = PlayerStates.SETUP;
        this.gameType = "";
        this.progressiveHand = new ArrayList<>();
        this.progressiveBuffer = 0;
    }

    // RUN() METHOD ---------------------------------------------------------------------------------------------------------

    /**
     * This method is responsible for the execution of the game using the PlayerStates enum where applicable to give the
     * user chances of doing different things when the handler sets the case to that. This method is created base on the
     * server protocol and executes the methods according to the protocol tag attached to each incoming message
     * @ensures the appropriate functionality is executed based on the Protocol tag
     */
    @Override
    public void run() {
        createConnection();
        Scanner scanner = new Scanner(System.in);
        while (!canTerminate && (getPlayerState() != PlayerStates.SETUP)) { // might be worthwhile to put TUI statement here and then enter switches...
            String text = "";
            synchronized(this) {
                while (getPlayerState().equals(PlayerStates.WAITING)) {
                    try {
                        wait();
                    } catch (InterruptedException e) {
                        System.out.println("\nDecision to be made...");
                    }
                }
                switch (getPlayerState()) {
                    case DREW_PLAYABLE_CARD:
                        boolean validDPP = false;
                        getNcTUI().playableCardPicked(this.pickedCard);
                        text = scanner.nextLine();
                        String dpp = decidePlayOrPick(text); // if valid, then the corresponding do-methods are called within decidePlayOrPick().
                        while (!validDPP) {
                            if (dpp.equals("Y")) {
                                validDPP = true;
                                setPlayerState(PlayerStates.WAITING);
                            } else if (dpp.equals("N")) {
                                validDPP = true;
                                setPlayerState(PlayerStates.WAITING);
                            } else if (dpp.equals("MC7_PICKED")) {
                                validDPP = true;
                                setPlayerState(PlayerStates.MAKE_CHOICE_7);
                            } else {
                                getNcTUI().playableCardPicked(pickedCard);
                                text = scanner.nextLine();
                                dpp = decidePlayOrPick(text);
                            }
                        }
                        break;
                    case INFORM_ADMIN:
                        getNcTUI().addingComputerPlayers();
                        text = scanner.nextLine();
                        boolean acp = adminAddComputerPlayers(9, text); // if valid, then the corresponding do-methods are called.
                        while (!acp) {
                            getNcTUI().addingComputerPlayers();
                            text = scanner.nextLine();
                            acp = adminAddComputerPlayers(9, text);
                        }
                        setPlayerState(PlayerStates.AWAITING_START);
                        break;
                    case AWAITING_START:
                        getNcTUI().gameStart();
                        text = scanner.nextLine();
                        boolean as = startGame(text);
                        while (!as) {
                            getNcTUI().gameStart();
                            text = scanner.nextLine();
                            as = startGame(text);
                        }
                        setPlayerState(PlayerStates.WAITING);
                        break;
                    case COLOR_CHOICE:
                        getNcTUI().colorChoice();
                        text = scanner.nextLine();
                        boolean cc = requestColorChoice(text);
                        while (!cc) {
                            getNcTUI().colorChoice();
                            text = scanner.nextLine();
                            cc = requestColorChoice(text);
                        }
                        setPlayerState(PlayerStates.WAITING);
                        break;
                    case TURN:
                        getNcTUI().yourTurn();
                        text = scanner.nextLine();
                        String turn = turnChoice(text);
                        boolean validInput = false;
                        while (!validInput) {
                            if (turn.equals("D")) {
                                handler.doDrawCard();
                                setPlayerState(PlayerStates.WAITING);
                                validInput = true;
                            } else if (turn.equals("Q")) {
                                handler.doLeaveGame();
                                setPlayerState(PlayerStates.WAITING); // a state for leaving?
                                validInput = true;
                            } else if (turn.equals("INVALID")) {
                                getNcTUI().regularMessage("\nInvalid command. Please try again.\n");
                                getNcTUI().yourTurn();
                                text = scanner.nextLine();
                                turn = turnChoice(text);
                            } else if (turn.equals("MC7") && gameType.equals("SEVEN_O")) {
                                System.out.println("You must make a choice of a player with whom to switch hands with.");
                                setPlayerState(PlayerStates.MAKE_CHOICE_7);
                                validInput = true;
                            } else if (turn.isEmpty()){
                                System.out.println("Must type a valid choice.");
                                text = scanner.nextLine();
                                turn = turnChoice(text);
                            } else {
                                handler.doPlayCard(turn);
                                setPlayerState(PlayerStates.WAITING);
                                validInput = true;
                            }
                        }
                        break;
                    case MAKE_CHOICE_7:
                        getNcTUI().displayPlayers(getTopCard().toString(), getGamePlayers());
                        text = scanner.nextLine();
                        String pChoice = requestSwapChoice(getTopCard().toString(), text);
                        boolean validSelection = false;
                        while (!validSelection) {
                            if (pChoice.equals("INVALID")) {
                                System.out.println("Please type a valid name.");
                                text = scanner.nextLine();
                                pChoice = requestSwapChoice(getTopCard().toString(), text);
                            } else {
                                handler.doMakeChoiceSeven(pChoice, getTopCard().toString());
                                validSelection = true;
                            }
                        }
                        setPlayerState(PlayerStates.WAITING);
                        break;
                    case PROGRESSIVE_CHOICE:
                        getNcTUI().displayProgressiveChoice(getProgressiveHand(), getProgressiveBuffer());
                        getNcTUI().yourTurn();
                        text = scanner.nextLine();
                        String progChoice = requestProgressiveChoice(text);
                        boolean validChoice = false;
                        while (!validChoice) {
                            if (progChoice.equals("INVALID")) {
                                System.out.println("\nPlease try again.");
                                text = scanner.nextLine();
                                progChoice = requestProgressiveChoice(text);
                            } else if (progChoice.equals("PROG_DRAW")) {
                                handler.doDrawProgressiveCards();
                                validChoice = true;
                                setPlayerState(PlayerStates.WAITING);
                            } else {
                                handler.doPlayProgressiveCard(progChoice);
                                validChoice = true;
                                setPlayerState(PlayerStates.WAITING);
                            }
                        }
                    case DISCONNECTING:
                        System.out.println();
                        getNcTUI().regularMessage("Shutting down. Thank you for playing.");
                        System.exit(0);
                        break;
                    }
                }
            }
        }

    // GETTERS ---------------------------------------------------------------------------------------------------------

    /**
     * This method returns the socket that will be used for the connection.
     * @return of type Socket, representing the socket of connection.
     */
    public Socket getSocket() {
        return socket;
    }

    /**
     * This method returns the top card (as retrieved from the client handler).
     * @return of type NetworkCard, representing the card.
     */
    public NetworkCard getTopCard() {
        return topCard;
    }

    /**
     * This method returns the top color.
     * @return of type NCColor, representing the top color.
     */
    public NCColor getTopColor() {
        return topColor;
    }

    /**
     * This method returns the hand of the player for the TUI to process.
     * @return of type ArrayList<NetworkCard>, representing the hand.
     */
    public ArrayList<NetworkCard> getHand() {
        return hand;
    }

    /**
     * This method returns the name of the player.
     * @return of type String, representing player name.
     */
    public String getName() {
        return this.name;
    }

    /**
     * This method returns the TUI used by the client.
     * @return of type NetworkClientTUI.
     */
    public NetworkClientTUI getNcTUI() {
        return this.ncTUI;
    }

    /**
     * Returns an ArrayList<String> of possible wild choices.
     * @return of type ArrayList<String>
     */
    public HashMap<String, NCColor> getWildOptions() {
        return this.wildOptions;
    }

    /**
     * Returns the current PlayerState.
     * @return of type <>PlayerStates<>.
     */
    public PlayerStates getPlayerState() {
        return this.playerState;
    }

    /**
     * Returns the current list of players within the game.
     * @return of type String[].
     */
    public String[] getGamePlayers() {
        return this.gamePlayers;
    }

    /**
     * This method is used to retrieve the game type.
     * @return of type String, representing the game type.
     */
    public String getGameType() {
        return this.gameType;
    }

    /**
     * Returns the hand of progressive cards that the player possesses.
     * @return of type NetworkCard.
     */
    public ArrayList<NetworkCard> getProgressiveHand() {
        return this.progressiveHand;
    }

    /**
     * Returns the buffer of progressive cards.
     * @return of type int, representing the number of cards in the progressive buffer.
     */
    public int getProgressiveBuffer() {
        return this.progressiveBuffer;
    }

    // SETTERS ---------------------------------------------------------------------------------------------------------

    /**
     * This method sets the topCard when the ClientHandler receives new information.
     * @param topCard of type NetworkCard.
     */
    public void setTopCard(NetworkCard topCard) {
        this.topCard = topCard;
    }

    /**
     * The method that sets the name of the client once the authentication of the handshake is received.
     * @param name of type String.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * This method sets the top color to the one that is currently applied (added in case of Wild).
     * @param color of type NCColor, representing the color.
     */
    public void setTopColor(NCColor color) {
        this.topColor = color;
    }

    /**
     * This method sets the termination status of the player.
     * @param canTerminate of type boolean, representing the termination status.
     */
    public void setCanTerminate(boolean canTerminate) {
        this.canTerminate = canTerminate;
    }

    /**
     * This method sets the state of the player.
     * @param playerState of type <>PlayerStates<>, representing the state of the player.
     */
    public void setPlayerState(PlayerStates playerState) {
        this.playerState = playerState;
    }

    /**
     * This method is used to set the playable card that was picked.
     * @param card of type String, representing the picked card.
     */
    public void setPickedCard(String card) {
        this.pickedCard = card;
    }

    /**
     * This method is used to set the array of game players.
     * @param gamePlayers of type String, representing the game players.
     */
    public void setGamePlayers(String[] gamePlayers) {
        this.gamePlayers = gamePlayers;
    }

    /**
     * This method sets the game type as started by the server.
     * @param gameType of type String, representing the game-type.
     */
    public void setGameType(String gameType) {
        this.gameType = gameType;
    }

    /**
     * This method sets the number of cards within the buffer.
     * @param number of type int.
     */
    public void setProgressiveBuffer(int number) {
        this.progressiveBuffer = number;
    }

    // METHODS:

    /**
     * This method resets the hand after each turn.
     */
    public void resetHand() {
        this.hand = new ArrayList<>();
    }

    /**
     * This method resets the progressive hand after each turn.
     */
    public void resetProgressiveHand() {
        this.hand = new ArrayList<>();
    }

    /**
     * The method that processes input from the user in terms of whether the user plays or picks.
     * @param input of type String, representing the typed input from the scanner.
     * @return of type String, representing the output to be assessed based on the processing.
     * @ensures a Card is valid in respect to the current top card and all action cards and gamemodes are accounted for
     * in regard to their functionality
     */
    private String turnChoice(String input) {
        // Declare useful variables:
        int number = -1;
        NetworkCard card = null;
        String result = "";
        // Checking for Draw or Quit:
        if (input.equals("D")) {
            return input;
        } else if (input.equals("Q")) {
            return input;
        } else {
            // Try parsing to an integer instead:
            try {
                number = Integer.parseInt(input);
                if (number > 0 && number <= getHand().size()) {
                    card = getHand().get(number - 1);
                    if (validSelection(card)) {
                        setTopCard(card);
                        if (card.getColor().equals(NCColor.SPECIAL)) {//Shouldnt this validation come first?
                            NCColor newColor = wildChoice();
                            setTopColor(newColor);
                        } else {
                            setTopColor(card.getColor());
                        }
                    }else{
                        return "INVALID";
                    }
                } else {
                    return "INVALID";
                }
            } catch (NumberFormatException e) {
                return "INVALID";
            }
        }
        // If card chosen:
        if (card != null) {
            if (card.getColor().equals(NCColor.SPECIAL)) {
                result = getTopColor() + " " + card.getValue().toString();
            } else if (card.getValue().equals(NCValue.SEVEN) && getGameType().equals("SEVEN_O")) { // FIX Seven-0
                result = "MC7";
            } else {
                result = card.toString();
            }
        }
        return result;
    }

    /**
     * This method, in tandem with NetworkClientTUI, will check whether the chosen card is valid.
     * @param card of type <>NetworkCard<>, representing the card.
     * @return If the move is valid, then true is returned. Otherwise, false.
     */
    private boolean validSelection(NetworkCard card) {
        if(getTopColor().equals(NCColor.SPECIAL)){
            return true;
        }else if (!card.getColor().equals(NCColor.SPECIAL)) {
            if (card.getColor().equals(getTopColor())) {
                return true;
            } else {
                return card.getValue().equals(getTopCard().getValue());
            }
        } else if (card.getValue().equals(NCValue.WILD_FOUR)) {
            boolean colorFound = false;
            for (NetworkCard c: getHand()) {
                if (c.getColor().equals(getTopColor())) {
                    colorFound = true;
                    break;
                }
            }
            return !colorFound;
        }
        return true;
    }

    /**
     * This method is used to request the client if they would like to play the card that they picked.
     * @return of type boolean: true if the decision was successfully handled, false if it wasn't.
     * @precondition a playable card was picked
     */
    private String decidePlayOrPick(String input) {
        if (input.equals("Y")) {
            String[] cardPieces = this.pickedCard.split(" ");
            NetworkCard card = new NetworkCard(cardPieces[0], cardPieces[1]);
            if (card.getColor().equals(NCColor.SPECIAL)) {
                NCColor wildColor = wildChoice();
                String cardToSend = wildColor.toString() + " " + cardPieces[1];
                handler.doPlayCard(cardToSend);
            } else if (card.getValue().equals(NCValue.SEVEN)) {
                setTopCard(card);
                return "MC7_PICKED";
            } else {
                handler.doPlayCard(this.pickedCard);
            }
            return "Y";
        } else if (input.equals("N")) {
            handler.doRetainCard(this.pickedCard);
            return "N";
        } else {
            getNcTUI().regularMessage("Please type Y/N!");
            return "INVALID";
        }
    }

    /**
     * This method is called when the player chooses a wild-card.
     * // TODO: Change scanner.
     * @return of type NCColor.
     * @precondition a wild or wild four was played
     * @postcondition color of playing stack is set to the chosen color
     */
    private NCColor wildChoice() {
        boolean validSelection = false;
        String input = "";
        NCColor color = null;
        Scanner scanner = new Scanner(System.in);
        while (!validSelection) {
            getNcTUI().regularMessage("A wild has been played.");
            getNcTUI().messageScanner("Please type: \nB for BLUE\nG for GREEN\nY for YELLOW\nR for RED\n(Note that the input is case sensitive!)\n> ");
            input = scanner.nextLine();
            if (getWildOptions().containsKey(input)) {
                validSelection = true;
                color = getWildOptions().get(input);
            }
        }
        return color;
    }

    /**
     * The method that collects the name of the player from Standard Input. It is then sent to the server, and until the AH protocol code is received,
     * the name is requested again.
     * @return of type String, representing the name of the client.
     * @ensures name does not contain ";", ":" or "|"
     */
    private void createPlayerName() {
        boolean validInput = false;
        String name = "";
        Scanner scanner = new Scanner(System.in);
        while (!validInput) {
            getNcTUI().requestName();
            name = scanner.nextLine();
            if (name.equals("Q")) {
                System.exit(0);
            } else if (name.contains("|") || name.contains(";") || name.contains(":")) {
               ncTUI.message("Invalid name, please remove all instances of \":\"\";\"and\"|\"character.");
               ncTUI.message("\n"); // visually appealing.
            } else {
               validInput = true;
            }
        }
        setName(name);
    }

    /**
     * This method receives the number of spaces that are currently open in the game, and requests the admin if they would
     * like to add computer players. If one wants to run a game with only Computer players, that will have to be requested
     * when starting the server. This method will only be invoked if two people connected to a server successfully and
     * the first connection is ranked as being the admin of the game.
     * @param spaces of type int, representing the number of spaces.
     * @return of type HashMap<String, String>, representing the CPU names and their strategies.
     * @ensures that computer players added is < 9 and players added >=0
     * @precondition one admin has to be connected to the server
     */
    private boolean adminAddComputerPlayers(int spaces, String input) {
        int number = 0;
        try {
            number = Integer.parseInt(input);
            if (number >= 0 && number <= spaces) {
                HashMap<String, String> result = new HashMap<>();
                String strategy = "BASIC";
                for (int i = 0; i < number; i++) {
                    String name = "BOT" + (i+1);
                    result.put(name, strategy);
                }
                for (Map.Entry<String, String> pair: result.entrySet()) {
                    handler.doAddComputerPlayer(pair.getKey(), pair.getValue());
                }
                return true;
            } else {
                getNcTUI().regularMessage("Please make sure you enter a valid number of players.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input entered.");
        }
        return false;
    }

    /**
     * This method is invoked to essentially request the game type and then begin the game.
     * @return of type String, representing the game-type.
     * @postcondition Game with game mode is created according to input
     */
    private boolean startGame(String input) {
        String result = "";
        if (input.equals("P")) {
            handler.doStartGame("PROGRESSIVE");
            return true;
        } else if (input.equals("S")) {
            handler.doStartGame("SEVEN_O");
            return true;
        } else if (input.equals("R")) {
            handler.doStartGame("NORMAL");
            return true;
        } else {
            return false;
        }
    }

    /**
     * This method is used to request the color choice when a WILD card is unveiled from the deck from the outset.
     * @param input of type String, representing the user's decision.
     * @return of type boolean; true if successful, false if validations failed.
     * @postcondition Chosen color is color used to continue play
     */
    private boolean requestColorChoice(String input) {
        if (wildOptions.containsKey(input)) {
            String color = wildOptions.get(input).toString();
            handler.doColorChoice(color);
            return true;
        } else {
            return false;
        }
    }

    /**
     * This method is used to request the hands being swapped in the SEVEN-0 version of a game.
     * @param cardSelected of type String, representing the card that was selected. (A Seven).
     * @param input of type String, representing the user's decision.
     * // TODO: add validation: it cannot be him.
     * @return of type String, representing either the name of the player selected, or INVALID in case it was not a valid command.
     * @ensures player does not swap hands with himself --> illegal according to rules
     * @precondition a seven was played
     * @postcondition the current player and selected player swap their hands
     */
    private String requestSwapChoice(String cardSelected, String input) {
        int number;
        ArrayList<String> playerNames = new ArrayList<> ();
        for(String player : getGamePlayers ()){
            String[] playerName = player.split (":");
            playerNames.add (playerName[0]);
        }
        try {
            number = Integer.parseInt(input);
            if (number > 0 && number <= playerNames.size ()) {
                if (!playerNames.get (number-1).equals(getName())) {
                    return playerNames.get (number-1);
                } else {
                    System.out.println("You may NOT choose yourself!");
                    return "INVALID";
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("INVALID");
        }
        return "INVALID";
    }

    /**
     * This method is used for the decision-making regarding a Progressive Choice card being selected.
     * @param number of type String, representing the typed number.
     * @return of type String, representing either the card or invalid.
     * @precondition a draw two or wild four were played
     */
    private String requestProgressiveChoice(String number) {
        if (number.equals("D")) {
            return "PROG_DRAW";
        } else {
            int numberResult;
            try {
                numberResult = Integer.parseInt(number);
                if (numberResult > 0 && numberResult < getProgressiveHand().size()) {
                    NetworkCard cardToReturn = getProgressiveHand().get(numberResult - 1);
                    if (cardToReturn.getColor().equals(NCColor.SPECIAL)) {
                        NCColor color = wildChoice();
                        String wildCard = color.toString() + " " + cardToReturn.getValue().toString();
                        return wildCard;
                    } else {
                        return cardToReturn.toString();

                    }
                } else {
                    System.out.println("Must be a number as listed before each card.");
                    return "INVALID";
                }
            } catch (NumberFormatException e) {
                System.out.println("MUST BE A NUMBER");
            }
        }
        return "INVALID";
    }

    // NETWORK CREATION METHODS ---------------------------------------------------------------------------------------

    /**
     * This method uses a scanner to create the InetAddress that the server occupies.
     * @return of type InetAddress, representing the InetAddress.
     * @ensures IP address is a valid ip address
     */
    private InetAddress createIPAddress() {
        boolean inetSuccess = false;
        String input = "";
        InetAddress address = null;
        Scanner scanner = new Scanner(System.in);
        while (!inetSuccess) {
            ncTUI.requestIPAddress(); // initializing IP address.
            input = scanner.nextLine();
            System.out.println("Please wait momentarily...");
            if (input.equals("Q")) {
                System.exit(0);
            }
            try {
                address = InetAddress.getByName(input);
                inetSuccess = true;
            } catch (UnknownHostException e) {
                System.out.println("\n");
                ncTUI.message("Could not open connection. Please try again.");
            }
        }
        return address;
    }

    /**
     * This method collects the port number for the connection to take place at.
     * @return of type int, representing the port number.
     * @ensures the port number is 7000 as of this version, a valid port number in general
     */
    private int createPort() {
        boolean portSuccess = false;
        String input = "";
        int port = 0;
        Scanner scanner = new Scanner(System.in);
        while (!portSuccess) {
            ncTUI.requestPortNumber();
            input = scanner.nextLine();
            if (input.equals("Q")) {
                System.exit(0);
            }
            try {
                port = Integer.parseInt(input);
                portSuccess = true;
            } catch (NumberFormatException e) {
                System.out.println("\n");
                ncTUI.message("Invalid input, please try again.\n");
            }
        }
        return port;
    }

    /**
     * This method is called to create the connection to the Uno Server.
     * @ensures a socket connection between client and server is created
     */
    private void createConnection() {
        // declare useful variables.
        createPlayerName();
        InetAddress address = createIPAddress();
        int port = createPort();
        Socket socket = null;
        String input = "";
        try {
            socket = new Socket(address, port);
            this.socket = socket;
            NetworkClientHandler clh = new NetworkClientHandler(getName(), this.socket, this);
            this.handler = clh;
            Thread cHandler = new Thread(clh);
            cHandler.start();
            setPlayerState(PlayerStates.WAITING);
        } catch (IOException e) {
            ncTUI.message("The socket could not be created. Please re-run.");
            System.exit(0);
        }
    }

    /**
     * The main method runs a new thread containing a new instance of a network client.
     * @param args
     */
    public static void main(String[] args) {
        NetworkClient nc = new NetworkClient();
        Thread t1 = new Thread(nc);
        t1.start();
    }
}


