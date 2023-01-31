//package NetworkComputerPlayer;
//
//import NetworkClient.NetworkCard.NCColor;
//import NetworkClient.NetworkCard.NCValue;
//import NetworkClient.NetworkCard.NetworkCard;
//import NetworkClient.NetworkClientTUI.NetworkClientTUI;
//import NetworkComputerPlayer.NetworkCPUHandler.NetworkCPUHandler;
//
//import java.io.IOException;
//import java.net.InetAddress;
//import java.net.Socket;
//import java.net.UnknownHostException;
//import java.util.*;
//
//public class NetworkComputerPlayer implements Runnable {
//    // FIELD VARIABLES:
//    private Socket socket;
//    private boolean turn;
//    private String name;
//    private NetworkCard topCard;
//    private ArrayList<NetworkCard> hand;
//    private HashMap<String, NCColor> wildOptions;
//    private NetworkCPUHandler handler;
//    private boolean canTerminate;
//    private NetworkClientTUI ncTUI;
//
//    // CONSTRUCTOR:
//
//    /**
//     * Constructor creates an instance of the computer player.
//     */
//    public NetworkComputerPlayer() {
//        this.turn = false;
//        this.socket = null;
//        this.name = "";
//        this.topCard = null;
//        this.hand = new ArrayList<>();
//        this.wildOptions = new HashMap<>();
//        wildOptions.put("B", NCColor.BLUE);
//        wildOptions.put("G", NCColor.GREEN);
//        wildOptions.put("Y", NCColor.YELLOW);
//        wildOptions.put("R", NCColor.RED);
//        this.canTerminate = false;
//        this.ncTUI = new NetworkClientTUI();
//    }
//
//    // RUN METHOD AND RELATED COMPONENTS -------------------
//
//    /**
//     * The run method, which requests input.
//     */
//    @Override
//    public void run() {
//        createConnection();
//        while (!canTerminate) {
//            synchronized(this) {
//                while(!turn) {
//                    try {
//                        wait();
//                    } catch (InterruptedException e) {
//                        System.out.println("Exception from waiting!");
//                    }
//                }
//            }
//            getNcTUI().message("\nPREPARING TO MAKE TURN...");
//            String result = playMove();
//            if (result.equals("DRAW")) {
//                handler.doDrawCard();
//            } else {
//                handler.doPlayCard(result);
//            }
//            setTurn(false);
//        }
//    }
//
//    // GETTERS -----------------------------------
//
//    /**
//     * This method returns the socket that will be used for the connection.
//     * @return of type Socket, representing the socket of connection.
//     */
//    public Socket getSocket() {
//        return socket;
//    }
//
//
//    public boolean getTurn() {
//        return this.turn;
//    }
//
//    /**
//     * This method returns the top card (as retrieved from the client handler).
//     * @return of type NetworkCard, representing the card.
//     */
//    public NetworkCard getTopCard() {
//        return topCard;
//    }
//
//    /**
//     * This method returns the hand of the player for the TUI to process.
//     * @return of type ArrayList<NetworkCard>, representing the hand.
//     */
//    public ArrayList<NetworkCard> getHand() {
//        return hand;
//    }
//
//    /**
//     * This method returns the name of the player.
//     * @return of type String, representing player name.
//     */
//    public String getName() {
//        return this.name;
//    }
//
//    /**
//     * This method returns the TUI used by the client.
//     * @return of type NetworkClientTUI.
//     */
//    public NetworkClientTUI getNcTUI() {
//        return this.ncTUI;
//    }
//
//    /**
//     * Returns an ArrayList<String> of possible wild choices.
//     * @return of type ArrayList<String>
//     */
//    public HashMap<String, NCColor> getWildOptions() {
//        return this.wildOptions;
//    }
//
//    // SETTERS ---------------------------------------------
//
//    /**
//     * This method sets the topCard when the ClientHandler receives new information.
//     * @param topCard of type NetworkCard.
//     */
//    public void setTopCard(NetworkCard topCard) {
//        this.topCard = topCard;
//    }
//
//    /**
//     * This method allows the ClientHandler to set whether it is the NetworkClient's turn.
//     */
//    public void setTurn(boolean turn) {
//        this.turn = turn;
//    }
//
//    /**
//     * The method that sets the name of the client once the authentication of the handshake is received.
//     * @param name of type String.
//     */
//    public void setName(String name) {
//        this.name = name;
//    }
//
//    public void setTerminationStatus(boolean status) {
//        this.canTerminate = status;
//    }
//
//    // METHODS ------------------------------------------
//
//    /**
//     * This method resets the hand after each turn.
//     */
//    public void resetHand() {
//        this.hand = new ArrayList<>();
//    }
//
//    /**
//     * Returns card, otherwise null for draw.
//     * @return
//     */
//    public String playMove() {
//        for (NetworkCard card: getHand()) {
//            if (!card.getColor().equals(NCColor.SPECIAL)) {
//                if (card.getColor().equals(getTopCard())) {
//                    return card.toString();
//                } else if (card.getValue().equals(getTopCard().getValue())) {
//                    return card.toString();
//                }
//            } else if (card.getValue().equals(NCValue.WILD_FOUR)) {
//                boolean colorFound = false;
//                for (NetworkCard nc: getHand()) {
//                    if (nc.getColor().equals(getTopCard().getColor())) {
//                        colorFound = true;
//                        break;
//                    }
//                }
//                if (!colorFound) {
//                    return wildChoice().toString() + " " + card.getValue();
//                }
//            } else {
//                return wildChoice().toString() + " " + card.getValue();
//            }
//        }
//        return "DRAW";
//    }
//
//    /**
//     * This method is responsible for choosing a random color in the event that the computerPlayer plays a wild.
//     * @return of type enum Color, for the color that the game is set to.
//     */
//    public NCColor wildChoice() {
//        HashMap<NCColor, Integer> colorSelection = new HashMap<>();
//        for (NetworkCard card: getHand()) {
//            if (!colorSelection.containsKey(card.getColor())) {
//                colorSelection.put(card.getColor(), 1);
//            } else {
//                int previousCount = colorSelection.get(card.getColor());
//                colorSelection.put(card.getColor(), previousCount + 1);
//            }
//        }
//        int currentMax = 0;
//        NCColor mostFrequent = null;
//        for (Map.Entry<NCColor, Integer> entryPair: colorSelection.entrySet()) {
//            if (!entryPair.getKey().equals(NCColor.SPECIAL)) {
//                if (entryPair.getValue() >= currentMax) {
//                    currentMax = entryPair.getValue();
//                    mostFrequent = entryPair.getKey();
//                }
//            }
//        }
//        return mostFrequent;
//    }
//
//
//    /**
//     * This method requests the name and sets it.
//     * @return of type String, representing the name.
//     */
//    public String requestName() {
//        Scanner scanner = new Scanner(System.in);
//        getNcTUI().requestName();
//        boolean validInput = false;
//        String input = "";
//        while (!validInput) {
//            input = scanner.nextLine();
//            if (input.contains("|")) {
//                getNcTUI().regularMessage("Invalid name.\n");
//            } else {
//                validInput = true;
//            }
//        }
//        return input;
//    }
//
//    /**
//     * This method receives the number of spaces that are currently open in the game, and requests the admin if they would like to add computer players.
//     * @param spaces of type int, representing the number of spaces.
//     * @return of type HashMap<String, String>, representing the CPU names and their strategies. // TODO: change method after adding more strategies.
//     */
//    public HashMap<String, String> adminAddComputerPlayers(int spaces) {
//        Random random = new Random();
//        int number = random.nextInt(spaces);
//        HashMap<String, String> result = new HashMap<>();
//        String strategy = "BASIC";
//        for (int i = 0; i < number; i++) {
//            String name = "BOT" + (i+1);
//            result.put(name, strategy);
//        }
//        return result;
//    }
//
//    // NETWORK CREATION --------------------------------
//
//    /**
//     * This method uses a scanner to create the InetAddress that the server occupies.
//     * @return of type InetAddress, representing the InetAddress.
//     */
//    public InetAddress createIPAddress() {
//        boolean inetSuccess = false;
//        String input = "";
//        InetAddress address = null;
//        Scanner scanner = new Scanner(System.in);
//        while (!inetSuccess) {
//            ncTUI.requestIPAddress(); // initializing IP address.
//            input = scanner.nextLine();
//            if (input.equals("Q")) {
//                System.exit(0);
//            }
//            try {
//                address = InetAddress.getByName(input);
//                inetSuccess = true;
//            } catch (UnknownHostException e) {
//                ncTUI.message("Could not open connection. Please try again.\n");
//            }
//        }
//        return address;
//    }
//
//    /**
//     * This method collects the port number for the connection to take place at.
//     * @return of type int, representing the port number.
//     */
//    public int createPort() {
//        boolean portSuccess = false;
//        String input = "";
//        int port = 0;
//        Scanner scanner = new Scanner(System.in);
//        while (!portSuccess) {
//            ncTUI.requestPortNumber();
//            input = scanner.nextLine();
//            if (input.equals("Q")) {
//                System.exit(0);
//            }
//            try {
//                port = Integer.parseInt(input);
//                portSuccess = true;
//            } catch (NumberFormatException e) {
//                ncTUI.message("Invalid input, please try again.\n");
//            }
//        }
//        return port;
//    }
//
//    /**
//     * This method is called to create the connection to the Uno Server.
//     */
//    public void createConnection() {
//        // declare useful variables.
//        String name = requestName();
//        setName(name);
//        InetAddress address = createIPAddress();
//        int port = createPort();
//        Socket socket = null;
//        try {
//            socket = new Socket(address, port);
//            this.socket = socket;
//            NetworkCPUHandler clh = new NetworkCPUHandler(getName(), getSocket(), this);
//            this.handler = clh;
//            Thread cHandler = new Thread(clh);
//            cHandler.start();
//        } catch (IOException e) {
//            ncTUI.message("The socket could not be created. Please re-run.");
//            System.exit(0);
//        }
//    }
//
//    public static void main(String[] args) {
//        NetworkComputerPlayer NCPU = new NetworkComputerPlayer();
//        Thread thread = new Thread(NCPU);
//        thread.start();
//    }
//
//
//}
