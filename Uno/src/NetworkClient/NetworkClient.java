package NetworkClient;


import NetworkClient.NetworkCard.NCColor;
import NetworkClient.NetworkCard.NCValue;
import NetworkClient.NetworkCard.NetworkCard;
import NetworkClient.NetworkClientHandler.NetworkClientHandler;
import NetworkClient.NetworkClientTUI.NetworkClientTUI;
import NetworkClient.NetworkClientTUI.NetworkClientTUI;
import NetworkServer.ServerProtocol.ServerProtocol;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class NetworkClient implements Runnable {
    // FIELD VARIABLES:
    private boolean isTurn;
    private String latestGameInformation;

    private Socket socket;

    private String name;

    private NetworkClientTUI ncTUI;

    private NetworkCard topCard;

    private NCColor topColor;

    private ArrayList<NetworkCard> hand;
    private HashMap<String, NCColor> wildOptions;
    private NetworkClientHandler handler;

    private boolean canTerminate;

    // CONSTRUCTOR:

    /**
     * The constructor to create a NetworkClient thread that reads from System.in when asked.
     */
    public NetworkClient() {
        this.isTurn = false;
        this.latestGameInformation = "";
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
    }

    // GETTER:

    /**
     * This method will return the latest game information.
     * @return of type String, representing the latest game information.
     */
    public String getLatestGameInformation() {
        return this.latestGameInformation;
    }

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

    // SETTERS:

    /**
     * This method sets the topCard when the ClientHandler receives new information.
     * @param topCard of type NetworkCard.
     */
    public void setTopCard(NetworkCard topCard) {
        this.topCard = topCard;
    }

    /**
     * This method allows the ClientHandler to set whether it is the NetworkClient's turn.
     */
    public void setTurn(boolean turn) {
        this.isTurn = turn;
    }

    /**
     * The method takes the latest game information from the NetworkClientHandler and then sets it to the field variable.
     * @param latestGameInformation of type String, representing the unprocessed data packet from the NetworkClientHandler.
     */
    public void setLatestGameInformation(String latestGameInformation) {
        this.latestGameInformation = latestGameInformation;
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

    public void setCanTerminate(boolean canTerminate) {
        this.canTerminate = canTerminate;
    }

    // METHODS:

    /**
     * This method resets the hand after each turn.
     */
    public void resetHand() {
        this.hand = new ArrayList<>();
    }

    /**
     * The method that determines whether the client is allowed to use the System.in to any good effect (only when it is their turn).
     * @return True if the can type, and if so, readInput() can be called. Else, returns false.
     */
    public boolean canType() {
        return isTurn;
    }

    /**
     * The method that enables the ClientHandler to pass the necessary broadcasting information to the
     * @param protocolCode represents the ProtocolCode so that the NetworkClientTUI can format the messages accordingly.
     * @param message represents the information that was passed to be displayed to the NetworkClient.
     */
    public void display(ServerProtocol.ServerCommands protocolCode, String message) {

    }

    /**
     * The method that reads input from the user in terms of whether the user plays, picks, or sends information to the server.
     * @return of type String, representing the valid input.
     */
    public String handleTerminalInputFromClient(String input) {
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
                        if (card.getColor().equals(NCColor.SPECIAL)) {
                            NCColor newColor = wildChoice();
                            setTopColor(newColor);
                        }
                    }
                }
            } catch (NumberFormatException e) {
                getNcTUI().regularMessage("Invalid command.");
                return "INVALID";
            }
        }
        // If card chosen:
        if (card != null) {
            if (card.getColor().equals(NCColor.SPECIAL)) {
                result = getTopColor() + " " + card.getValue().toString();
            } else {
                result = card.toString();
            }
        }
        return result;
    }

    /**
     * This method, in tandem with NetworkClientTUI, will check whether the chosen card is valid.
     * @return If the move is valid, then true is returned. Otherwise, false.
     * TODO: GAME INFORMATION NEEDS TO PASS THE WILD COLOR!
     */
    public boolean validSelection(NetworkCard card) {
        if (!card.getColor().equals(NCColor.SPECIAL)) {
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
     * @param card of type String, representing the card.
     * @return of type boolean: true if they are playing the card, false if not. In the event of false, the server needs to be informed to cycle. // TODO
     */
    public boolean decidePlayOrPick(String card) {
        boolean validInput = false;
        String input = "";
        boolean result = false;
        Scanner scanner = new Scanner(System.in);
        while (!validInput) {
            getNcTUI().playableCardPicked(card);
            input = scanner.nextLine();
            if (input.equals("Y")) {
                result = true;
                validInput = true;
            } else if (input.equals("N")) {
                validInput = true;
            } else {
                getNcTUI().regularMessage("Please type Y/N!");
            }
        }
        return result;
    }

    /**
     * This method is called when the player plays a wild.
     * @return of type NCColor.
     */
    public NCColor wildChoice() {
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
     */
    public String createPlayerName() {
        boolean validInput = false;
        String name = "";
        Scanner scanner = new Scanner(System.in);
        while (!validInput) {
            getNcTUI().requestName();
            name = scanner.nextLine();
            if (name.equals("Q")) {
                System.exit(0);
            } else if (name.contains("|")) {
               ncTUI.message("Invalid name, please remove | character.");
               ncTUI.message("\n"); // visually appealing.
            } else {
               validInput = true;
            }
        }
        setName(name);
        return name;
    }

    /**
     * This method receives the number of spaces that are currently open in the game, and requests the admin if they would like to add computer players.
     * @param spaces of type int, representing the number of spaces.
     * @return of type HashMap<String, String>, representing the CPU names and their strategies. // TODO: change method after adding more strategies.
     */
    public HashMap<String, String> adminAddComputerPlayers(int spaces) {
        boolean validInput = false;
        String input = "";
        int number = 0;
        Scanner scanner = new Scanner(System.in);
        while (!validInput) {
            getNcTUI().addingComputerPlayers();
            input = scanner.nextLine();
            try {
                number = Integer.parseInt(input);
            } catch (NumberFormatException e) {

            }
            if (number <= spaces) {
                validInput = true;
            } else {
                getNcTUI().regularMessage("Please make sure you enter a valid number of players.");
            }
        }
        HashMap<String, String> result = new HashMap<>();
        String strategy = "BASIC";
        for (int i = 0; i < number; i++) {
            String name = "BOT" + (i+1);
            result.put(name, strategy);
        }
        return result;
    }

    /**
     * This method is invoked to essentially request the game type and then begin the game.
     * @return of type String, representing the game-type.
     */
    public String startGame() {
        getNcTUI().gameStart();
        String input = "";
        String result = "";
        boolean validInput = false;
        Scanner scanner = new Scanner(System.in);
        while (!validInput) {
            input = scanner.nextLine();
            if (input.equals("P")) {
                validInput = true;
                result = "PROGRESSIVE";
            } else if (input.equals("S")) {
                validInput = true;
                result = "SEVEN-0";
            } else if (input.equals("R")) {
                validInput = true;
                result = "NORMAL";
            } else {
                getNcTUI().regularMessage("Please enter either P, S, or R.");
            }
        }
        return result;
    }

    /**
     * This method uses a scanner to create the InetAddress that the server occupies.
     * @return of type InetAddress, representing the InetAddress.
     */
    public InetAddress createIPAddress() {
        boolean inetSuccess = false;
        String input = "";
        InetAddress address = null;
        Scanner scanner = new Scanner(System.in);
        while (!inetSuccess) {
            ncTUI.requestIPAddress(); // initializing IP address.
            input = scanner.nextLine();
            if (input.equals("Q")) {
                System.exit(0);
            }
            try {
                address = InetAddress.getByName(input);
                inetSuccess = true;
            } catch (UnknownHostException e) {
                ncTUI.message("Could not open connection. Please try again.\n");
            }
        }
        return address;
    }

    /**
     * This method collects the port number for the connection to take place at.
     * @return of type int, representing the port number.
     */
    public int createPort() {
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
                ncTUI.message("Invalid input, please try again.\n");
            }
        }
        return port;
    }

    /**
     * This method is called to create the connection to the Uno Server.
     */
    public void createConnection() {
        // declare useful variables.
        createPlayerName();
        System.out.println(getName());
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
        } catch (IOException e) {
            ncTUI.message("The socket could not be created. Please re-run.");
            System.exit(0);
        }
    }

    @Override
    public void run() {
        createConnection();
        Scanner scanner = new Scanner(System.in);
        while (!canTerminate) {
            // Need to read if their turn:
            String input1 = scanner.nextLine();
            if (!isTurn) { // If not turn, then send chat messages:
                handler.doSendMessage(input1);
            } else { // Otherwise, process the turn:
                String decision = handleTerminalInputFromClient(input1);
                while (decision.equals("INVALID")) {
                    input1 = scanner.nextLine();
                    decision = handleTerminalInputFromClient(input1);
                }
                switch(decision) {
                    case "D":
                        System.out.println("Drawing Card");
                        handler.doDrawCard();
                        break;
                    case "Q":
                        System.out.println("Quitting Game");
                        handler.doLeaveGame();
                        break;
                    default:
                        System.out.println("Playing card " + decision);
                        handler.doPlayCard(decision);
                }
            }
        }
        getNcTUI().regularMessage("Shutting down.");
    }

    public static void main(String[] args) {
        NetworkClient nc = new NetworkClient();
        Thread t1 = new Thread(nc);
        t1.start();
    }
}
