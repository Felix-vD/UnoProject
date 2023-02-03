package NetworkComputerPlayer;

import NetworkClient.Model.NetworkCard.NCColor;
import NetworkClient.Model.NetworkCard.NCValue;
import NetworkClient.Model.NetworkCard.NetworkCard;
import NetworkClient.View.NetworkClientTUI;
//import NetworkComputerPlayer.NetworkCPUHandler.NetworkCPUHandler;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.*;

public class NetworkComputerPlayer implements Runnable {
    // FIELD VARIABLES:
    private Socket socket;
    private boolean turn;
    private String name;
    private NetworkCard topCard;
    private ArrayList<NetworkCard> hand;
    private HashMap<String, NCColor> wildOptions;
//    private NetworkCPUHandler handler;
    private boolean canTerminate;
    private NetworkClientTUI ncTUI;
    private HashMap<NCColor, HashMap<Integer, Integer>> recordedCards;
    private ArrayList<NetworkCard> possibleChoices;
    private HashMap<String, Integer> playersAndCards;
    private String nextPlayer;
    private ArrayList<NetworkCard> stackable;
    private ArrayList<NCValue> stackableValues;

    // CONSTRUCTOR:

    /**
     * Constructor creates an instance of the computer player.
     */
    public NetworkComputerPlayer() {
        this.turn = false;
        this.socket = null;
        this.name = "";
        this.topCard = null;
        this.hand = new ArrayList<>();
        this.wildOptions = new HashMap<>();
        wildOptions.put("B", NCColor.BLUE);
        wildOptions.put("G", NCColor.GREEN);
        wildOptions.put("Y", NCColor.YELLOW);
        wildOptions.put("R", NCColor.RED);
        this.canTerminate = false;
        this.ncTUI = new NetworkClientTUI();
        this.recordedCards = new HashMap<>();
        for (NCColor color: NCColor.values()) {
            HashMap<Integer, Integer> priority_amount = new HashMap<>();
            priority_amount.put(0,0);
            priority_amount.put(1,0);
            priority_amount.put(2,0);
            priority_amount.put(3,0);
            priority_amount.put(4,0);
            recordedCards.put(color, priority_amount);
        }
        this.possibleChoices = new ArrayList<>();
        this.playersAndCards = new HashMap<>();
        this.nextPlayer = "";
        this.stackable = new ArrayList<>();
        this.stackableValues = new ArrayList<>();
        stackableValues.add(NCValue.SKIP);
        stackableValues.add(NCValue.REVERSE);
        stackableValues.add(NCValue.DRAW_TWO);
        stackableValues.add(NCValue.WILD_FOUR);
    }

    // GETTERS -----------------------------------

    /**
     * This method returns the socket that will be used for the connection.
     * @return of type Socket, representing the socket of connection.
     */
    public Socket getSocket() {
        return socket;
    }


    public boolean getTurn() {
        return this.turn;
    }

    /**
     * This method returns the top card (as retrieved from the client handler).
     * @return of type NetworkCard, representing the card.
     */
    public NetworkCard getTopCard() {
        return topCard;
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
     * This method returns the map containing all recorded cards.
     * @return
     */
    public HashMap<NCColor, HashMap<Integer, Integer>> getRecordedCards() {
        return recordedCards;
    }

    public ArrayList<NetworkCard> getPossibleChoices() {
        return possibleChoices;
    }

    public HashMap<String, Integer> getPlayersAndCards() {
        return playersAndCards;
    }

    public String getNextPlayer() {
        return this.nextPlayer;
    }

    public ArrayList<NetworkCard> getStackable() {
        return this.stackable;
    }

    public ArrayList<NCValue> getStackableValues() {
        return stackableValues;
    }

    // SETTERS ---------------------------------------------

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
        this.turn = turn;
    }

    /**
     * The method that sets the name of the client once the authentication of the handshake is received.
     * @param name of type String.
     */
    public void setName(String name) {
        this.name = name;
    }

    public void setTerminationStatus(boolean status) {
        this.canTerminate = status;
    }

    public void setNextPlayer(String player) {
        this.nextPlayer = player;
    }

    // METHODS ------------------------------------------

    /**
     * This method resets the hand after each turn.
     */
    public void resetHand() {
        this.hand = new ArrayList<>();
    }

    public void resetPossibleChoices() {
        this.possibleChoices = new ArrayList<>();
    }

    public void resetStackable() {
        this.stackable = new ArrayList<>();
    }

    /**
     * This method initializes all possible choices that the CPU has when a new turn is instantiated.
     */
    public void initializePossibleChoices() {
        resetPossibleChoices();
        for (NetworkCard card: getHand()) {
            if (!card.getColor().equals(NCColor.SPECIAL)) {
                if (card.getColor().equals(getTopCard().getColor())) {
                    getPossibleChoices().add(card);
                } else if (card.getValue().equals(getTopCard().getValue())) {
                    getPossibleChoices().add(card);
                }
            } else if (card.getValue().equals(NCValue.WILD_FOUR)) {
                boolean colorFound = false;
                for (NetworkCard nc: getHand()) {
                    if (nc.getColor().equals(getTopCard().getColor())) {
                        colorFound = true;
                        break;
                    }
                }
                if (!colorFound) {
                    getPossibleChoices().add(card);
                }
            } else {
                getPossibleChoices().add(card);
            }
        }
    }

    /**
     * This method returns the highest priority card from the potential choices available, in case
     * the CPU wishes to exhaust all resources.
     * @return of type NetworkCard.
     */
    public NetworkCard getHighestPriorityCard() {
        int currentMax = -1;
        NetworkCard card = null;
        for (NetworkCard networkCard: getPossibleChoices()) {
            if (networkCard.getValue().getPowerIndex() > currentMax) {
                currentMax = networkCard.getValue().getPowerIndex();
                card = networkCard;
            }
        }
        return card;
    }

    /**
     * This method returns the lowest priority card from the potential choices available.
     * @return of type NetworkCard, representing the Card.
     */
    public NetworkCard getLowestPriorityCard() {
        int currentMin = 100;
        NetworkCard card = null;
        for (NetworkCard networkCard: getPossibleChoices()) {
            if (networkCard.getValue().getPowerIndex() < currentMin) {
                currentMin = networkCard.getValue().getPowerIndex();
                card = networkCard;
            }
        }
        return card;
    }

    /**
     * Lets the Computer Player make the appropriate selection for an attacking card to be played.
     * @return of type NetworkCard, representing the card.
     */
    public NetworkCard strategicAttacking() {
        NetworkCard card = null;
        for (NetworkCard networkCard: getPossibleChoices()) {
            if (networkCard.getValue().getPowerIndex() >= 1 && networkCard.getValue().getPowerIndex() != 3) {
                if (networkCard.getColor().equals(getTopCard().getColor())) {
                    card = networkCard;
                }
            }
        }
        if (card == null) {
            for (NetworkCard networkCard: getPossibleChoices()) {
                if (networkCard.getColor().equals(NCColor.SPECIAL)) {
                    card = networkCard;
                }
            }
        }
        return card;
    }

    /**
     * This method provides options of cards that can be applied to block the turn of a player in case the
     * size of the players list is two, or the next player is close to winning.
     * @return of type ArrayList<NetworkCard>.
     */
    public ArrayList<NetworkCard> turnBlocker() {
        ArrayList<NetworkCard> turnBlockers = new ArrayList<>();
        for (NetworkCard card: getPossibleChoices()) {
            if (card.getValue().getPowerIndex() >= 1 && card.getValue().getPowerIndex() != 3) {
                turnBlockers.add(card);
            }
        }
        return turnBlockers;
    }

    /**
     * This method is used to return a wild card if contained.
     * @return
     */
    public NetworkCard findWild() {
        NetworkCard result = null;
        for (NetworkCard card: getPossibleChoices()) {
            if (card.getColor().equals(NCColor.SPECIAL)) {
                result = card;
            }
        }
        return result;
    }

    /**
     * This method yields the color to choose when the computer player wants to sabotage a potential winner
     * by changing the color to the least frequent one.
     * Should be invoked when there is a large margin of cards between us and the winner.
     * @return of type NCColor, representing the least frequent color.
     */
    public NCColor sabotageWild() {
        NCColor leastFrequent = null;
        int count = -1;
        for (NCColor color: getRecordedCards().keySet()) {
            HashMap<Integer, Integer> priority_count = getRecordedCards().get(color);
            int sum = 0;
            for (Integer value: priority_count.values()) {
                sum += value;
            }
            if (sum > count) {
                count = sum;
                leastFrequent = color;
            }
        }
        return leastFrequent;
    }

    /**
     * This method is responsible for choosing a beneficial color (color with most cards) in the event that the computerPlayer plays a wild.
     * @return of type enum Color, for the color that the game is set to.
     */
    public NCColor reservedWildChoice() {
        HashMap<NCColor, Integer> colorSelection = new HashMap<>();
        for (NetworkCard card: getHand()) {
            if (!colorSelection.containsKey(card.getColor())) {
                colorSelection.put(card.getColor(), 1);
            } else {
                int previousCount = colorSelection.get(card.getColor());
                colorSelection.put(card.getColor(), previousCount + 1);
            }
        }
        int currentMax = 0;
        NCColor mostFrequent = null;
        for (Map.Entry<NCColor, Integer> entryPair: colorSelection.entrySet()) {
            if (!entryPair.getKey().equals(NCColor.SPECIAL)) {
                if (entryPair.getValue() >= currentMax) {
                    currentMax = entryPair.getValue();
                    mostFrequent = entryPair.getKey();
                }
            }
        }
        return mostFrequent;
    }

    /**
     * This method is responsible for selecting a Wild Choice that is the most dangerous for opponents.
     * It chooses a wild card color which has the greatest quantity of aggressive cards (with priority index above 1).
     * @return of type NCColor, representing the color choice.
     */
    public NCColor brutalWildChoice() {
        NCColor mostBrutal = null;
        int quantity = -1;
        HashMap<NCColor, Integer> color_brutalQuantity = new HashMap<>();
        color_brutalQuantity.put(NCColor.BLUE, 0);
        color_brutalQuantity.put(NCColor.GREEN, 0);
        color_brutalQuantity.put(NCColor.YELLOW, 0);
        color_brutalQuantity.put(NCColor.RED, 0);
        for (NetworkCard card: getPossibleChoices()) {
            if (color_brutalQuantity.containsKey(card.getColor())) {
                int oldVal = color_brutalQuantity.get(card.getColor());
                if (card.getValue().getPowerIndex() >= 1) {
                    color_brutalQuantity.put(card.getColor(), oldVal + card.getValue().getPowerIndex());
                }
            }
        }
        for (Map.Entry<NCColor, Integer> pair: color_brutalQuantity.entrySet()) {
            if (pair.getValue() > quantity) {
                quantity = pair.getValue();
                mostBrutal = pair.getKey();
            }
        }
        return mostBrutal;
    }

    /**
     * This method returns an ArrayList of all cards that can change the color.
     * @return of type ArrayList<NetworkCard>.
     */
    public ArrayList<NetworkCard> changeColorChoices() {
        ArrayList<NetworkCard> changers = new ArrayList<>();
        for (NetworkCard card: getPossibleChoices()) {
            if (!card.getColor().equals(getTopCard().getColor()) && card.getValue().equals(getTopCard().getValue())) {
                changers.add(card);
            }
        }
        return changers;
    }

    public NetworkCard bestChanger() {
        ArrayList<NetworkCard> cards = changeColorChoices();
        HashMap<NCColor, Integer> color_amount = new HashMap<>();
        NetworkCard result = null;
        color_amount.put(NCColor.BLUE, 0);
        color_amount.put(NCColor.GREEN, 0);
        color_amount.put(NCColor.YELLOW, 0);
        color_amount.put(NCColor.RED, 0);
        for (NetworkCard card: cards) {
            if (color_amount.containsKey(card.getColor())) {
                int oldAmount = color_amount.get(card.getColor());
                color_amount.put(card.getColor(), oldAmount + 1);
            }
        }
        int most = 0;
        NCColor colorChanger = null;
        for (Map.Entry<NCColor, Integer> pair: color_amount.entrySet()) {
            if (pair.getValue() > most) {
                most = pair.getValue();
                colorChanger = pair.getKey();
            }
        }
        for (NetworkCard card: cards) {
            if (card.getColor().equals(colorChanger)) {
                result = card;
            }
        }
        return result;
    }

    /**
     * This method is used to validate the list of stackable cards.
     */
    public void verifyStackable() {
        boolean reset = false;
        if (getStackable().size() == 0) {
            reset = true;
        } else {
            int incrementer = 0;
            for (NetworkCard card : getStackable()) {
                if (card.getColor().equals(getTopCard().getColor())) {
                    incrementer++;
                }
            }
            if (incrementer == 0) {
                reset = true;
            }
        }
        if (reset) {
            resetStackable();
        }
    }

    /**
     * This method is used to create the list of stackable cards.
     */
    public void createStackable() {
        for (NetworkCard card: getPossibleChoices()) {
            if (card.getColor().equals(getTopCard().getColor()) && (card.getValue().getPowerIndex() >= 1 && card.getValue().getPowerIndex() != 3)) {
                // Same color, SKIP/REVERSE/DRAW_TWO/WILD_4
                getStackable().add(card);
            }
        }
        if (getStackable().size() != 0) {
            for (NetworkCard card: getPossibleChoices()) {
                if (!getStackable().contains(card)) {
                    for (NetworkCard stackCard: getStackable()) {
                        if (card.getValue().equals(stackCard.getValue()) || (card.getColor().equals(stackCard.getColor()) && getStackableValues().contains(card.getValue()))) {
                            // SAME VALUE OR SAME COLOR AND STACKABLE VALUE
                            getStackable().add(card);
                        }
                    }
                }
            }
        } else {
            System.out.println("Could not make stackable!");
        }
    }

    /**
     * Creates strategy based on game-state.
     * @return of type Strategy.
     */
    public Strategy analyzePlayerState() {
        Strategy strategy = Strategy.RESERVED;
        for (Map.Entry<String, Integer> pair: playersAndCards.entrySet()) {
            if (!pair.getKey().equals(getName())) {
                if (pair.getValue() >= 7) {
                    strategy = Strategy.RESERVED;
                } else if (pair.getValue() >= 5) {
                    strategy = Strategy.PREPARING;
                } else if (pair.getValue() == 3) {
                    strategy = Strategy.ATTACKING;
                } else if (pair.getValue() == 2) {
                    strategy = Strategy.BRUTAL;
                }
            }
        }
        return strategy;
    }

    /**
     * Method used to select the best choice.
     * @return of type String, representing the card.
     */
    public String makeBestChoice() {
        initializePossibleChoices();
        createStackable();
        Strategy strategy = analyzePlayerState();
        switch(strategy) {
            case RESERVED:
                if (getLowestPriorityCard() != null) {
                    return getLowestPriorityCard().toString();
                } else {
                    return "DRAW";
                }
            case PREPARING:
                NetworkCard bestChange = bestChanger();
                if (bestChange != null) {
                    return bestChange.toString();
                }
                if (findWild() != null){
                    NetworkCard wild = findWild();
                    if (reservedWildChoice() != null) {
                        return reservedWildChoice().toString() + " " + wild.getValue().toString();
                    }
                } else if (getLowestPriorityCard() != null) {
                    return getLowestPriorityCard().toString();
                } else {
                    return "DRAW";
                }
            case ATTACKING:
                NetworkCard wild = findWild();
                if (wild != null) {
                    NCColor sabotageWild = sabotageWild();
                    if (sabotageWild != null) {
                        return sabotageWild.toString() + " " + wild.getValue().toString();
                    }
                } else {
                    resetStackable();
                    ArrayList<NetworkCard> turnBlocker = turnBlocker();
                    if (turnBlocker.size() != 0) {
                        return turnBlocker.get(0).toString();
                    }
                }
                NetworkCard strategicAttack = strategicAttacking();
                if (strategicAttack != null) {
                    return strategicAttack.toString();
                }
                createStackable();
                verifyStackable();
                if (getStackable().size() != 0) {
                    return getStackable().get(0).toString();
                } else {
                    return "DRAW";
                }
            case BRUTAL:
                NetworkCard brutal = getHighestPriorityCard();
                if (brutal.getColor().equals(NCColor.SPECIAL)) {
                    NCColor brutalColor = brutalWildChoice();
                    if (brutalColor != null) {
                        return brutalColor.toString() + " " + brutal.getValue().getProtocolValue();
                    }
                }
                break;
        }
        return "DRAW";
    }

    /**
     * Returns card, otherwise null for draw.
     * @return
     */
    public String playMove() {
        for (NetworkCard card: getHand()) {
            if (!card.getColor().equals(NCColor.SPECIAL)) {
                if (card.getColor().equals(getTopCard().getColor())) {
                    return card.toString();
                } else if (card.getValue().equals(getTopCard().getValue())) {
                    return card.toString();
                }
            } else if (card.getValue().equals(NCValue.WILD_FOUR)) {
                boolean colorFound = false;
                for (NetworkCard nc: getHand()) {
                    if (nc.getColor().equals(getTopCard().getColor())) {
                        colorFound = true;
                        break;
                    }
                }
                if (!colorFound) {
                    return reservedWildChoice().toString() + " " + card.getValue();
                }
            } else {
                return reservedWildChoice().toString() + " " + card.getValue();
            }
        }
        return "DRAW";
    }


    /**
     * This method requests the name and sets it.
     * @return of type String, representing the name.
     */
    public String requestName() {
        Scanner scanner = new Scanner(System.in);
        getNcTUI().requestName();
        boolean validInput = false;
        String input = "";
        while (!validInput) {
            input = scanner.nextLine();
            if (input.contains("|")) {
                getNcTUI().regularMessage("Invalid name.\n");
            } else {
                validInput = true;
            }
        }
        return input;
    }

    /**
     * This method receives the number of spaces that are currently open in the game, and requests the admin if they would like to add computer players.
     * @param spaces of type int, representing the number of spaces.
     * @return of type HashMap<String, String>, representing the CPU names and their strategies. // TODO: change method after adding more strategies.
     */
    public HashMap<String, String> adminAddComputerPlayers(int spaces) {
        Random random = new Random();
        int number = random.nextInt(spaces);
        HashMap<String, String> result = new HashMap<>();
        String strategy = "BASIC";
        for (int i = 0; i < number; i++) {
            String name = "BOT" + (i+1);
            result.put(name, strategy);
        }
        return result;
    }

    // NETWORK CREATION --------------------------------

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
        String name = requestName();
        setName(name.toLowerCase());
        InetAddress address = createIPAddress();
        int port = createPort();
        Socket socket = null;
        try {
            socket = new Socket(address, port);
            this.socket = socket;
//            NetworkCPUHandler clh = new NetworkCPUHandler(getName(), getSocket(), this);
//            this.handler = clh;
//            Thread cHandler = new Thread(clh);
//            cHandler.start();
        } catch (IOException e) {
            ncTUI.message("The socket could not be created. Please re-run.");
            System.exit(0);
        }
    }

    // RUN METHOD AND RELATED COMPONENTS -------------------

    /**
     * The run method, which requests input.
     */
    @Override
    public void run() {
        createConnection();
        while (!canTerminate) {
            synchronized(this) {
                while(!turn) {
                    try {
                        wait();
                    } catch (InterruptedException e) {
                        System.out.println("Exception from waiting!");
                    }
                }
            }
            getNcTUI().message("\nPREPARING TO MAKE TURN...");
            String result = makeBestChoice();
//            String result = playMove();
            if (result.equals("DRAW")) {
//                handler.doDrawCard();
            } else {
//                handler.doPlayCard(result);
            }
            setTurn(false);
        }
    }

    public static void main(String[] args) {
        NetworkComputerPlayer NCPU = new NetworkComputerPlayer();
        Thread thread = new Thread(NCPU);
        thread.start();
    }


}
