package NetworkClient;

import NetworkClient.NetworkCard.NCColor;
import NetworkClient.NetworkCard.NCValue;
import NetworkClient.NetworkCard.NetworkCard;
import NetworkClient.NetworkClientHandler.NetworkClientHandler;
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

    ArrayList<NetworkCard> hand;
    private HashMap<String, NCColor> wildOptions;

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
    public String readTurnInput() {
        boolean validInput = false;
        Scanner scanner = new Scanner(System.in);
        int number = 0;
        NetworkCard card = null;
        while (!validInput) {
            String input = scanner.nextLine();
            if (input.equals("D")) {
                return "D";
            } else if (input.equals("Q")) {
                return "Q";
            }
            try {
                number = Integer.parseInt(input);
            } catch (NumberFormatException e) {
            }
            if (number > 0 && number <= getHand().size()) {
                card = getHand().get(number - 1);
                if (validSelection(card.toString())) {
                    if (card.getColor().equals(NCColor.SPECIAL)) {
                        NCColor newColor = wildChoice();
                        setTopColor(newColor);
                        validInput = true;
                    }
                }
            }
        }
        return getHand().get(number - 1).toString(); // for index.
    }

    /**
     * This method, in tandem with NetworkClientTUI, will check whether the chosen card is valid.
     * @return If the move is valid, then true is returned. Otherwise, false.
     * TODO: GAME INFORMATION NEEDS TO PASS THE WILD COLOR!
     */
    public boolean validSelection(String cardString) {
        String[] args = cardString.split(" ");
        NetworkCard card = new NetworkCard(args[0], args[1]);
        if (!card.getColor().equals(NCColor.SPECIAL)) {
            // TODO: NEED TO CHECK TOP COLOR!
            if (card.getColor().equals(getTopColor())) {
                return true;
            } else {
                return card.getValue().equals(getTopCard().getValue());
            }
        } else if (card.getValue().equals(NCValue.WILD_FOUR)) {
            boolean colorFound = false;
            for (NetworkCard c: getHand()) {
                if (c.getColor().equals(getTopColor())) { // TODO: Need to call the wild scanner here in case card is wild!
                    colorFound = true;
                    break;
                }
            }
            return !colorFound;
        }
        return true;
    }

    /**
     * This method is called when the player plays a wild.
     * @return of type NCColor.
     */
    public NCColor wildChoice() {
        Scanner scanner = new Scanner(System.in);
        boolean validSelection = false;
        String input = "";
        NCColor color = null;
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
            ncTUI.requestName();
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
        return name;
    }

    /**
     * This method uses a scanner to create the InetAddress that the server occupies.
     * @return of type InetAddress, representing the InetAddress.
     */
    public InetAddress createIPAddress() {
        boolean inetSuccess = false;
        Scanner scanner = new Scanner(System.in);
        String input = "";
        InetAddress address = null;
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
        Scanner scanner = new Scanner(System.in);
        boolean portSuccess = false;
        String input = "";
        int port = 0;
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
        Scanner scanner = new Scanner(System.in);
        // declare useful variables.
        String name = createPlayerName();
        InetAddress address = createIPAddress();
        int port = createPort();
        Socket socket = null;
        String input = "";
        try {
            socket = new Socket(address, port);
            this.socket = socket;
            NetworkClientHandler clh = new NetworkClientHandler(getName(), getSocket(), this);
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
    }

    public static void main(String[] args) {
        NetworkClient nc = new NetworkClient();
        Thread t1 = new Thread(nc);
        t1.start();
    }



}
