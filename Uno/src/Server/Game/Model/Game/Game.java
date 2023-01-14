package Server.Game.Model.Game;

import Client.Player.Factory.Player;
import Server.Game.Model.Table.Table;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;

public class Game {
    private Table table;
    private Player roundWinner;
    private Player globalWinner;

    private boolean direction; // true for clockwise, false for counter-clockwise. LEFT to the dealer means iterate forwards in an ArrayList<> - [ - , 0 , -]
    private ArrayList<Player> activePlayers;

    public static final String NORMAL = "n";
    public static final String SEVEN_0_UNO = "7";
    public static final String PROGRESSIVE = "p";

    /**
     * Creates an instance of <>Server.Game</>, and instantiates the table upon which the game is played.
     * TODO: For the sake of the unit tests, the shuffling was temporarily disabled. This is because each time a test is run, players are assigned arbitrary positions.
     */
    public Game(ArrayList<Player> activePlayers, GameType gameType) {
        Collections.shuffle(activePlayers);
        this.activePlayers = activePlayers;
        this.roundWinner = null;
        this.globalWinner = null;
        this.table = new Table(activePlayers);
        this.direction = true;
    }

    /**
     * Returns the list of active players in the game.
     * @return of type ArrayList<Player> which returns the list of active players.
     */
    public ArrayList<Player> getActivePlayers() {
        return this.activePlayers;
    }

    /**
     * Returns the table which is within the game.
     * @return of type <>Table<>, representing the table that is part of the game.
     */
    public Table getTable() {
        return this.table;
    }

    /**
     * Returns the direction of the game (true: clockwise, false: counterclockwise).
     * @return of type boolean, representing the direction of the game.
     */
    public boolean getDirection() {
        return this.direction;
    }

    /**
     * To prepare for the functionality of the reverse card, this method simply inverts the current direction of the game.
     */
    public void flipDirection() {
        this.direction = !getDirection();
    }

    /**
     * The start method will instantiate all the initial processes of the game,
     * such as creating the deck (with all the cards), shuffling the deck, creating
     * the players, distributing the cards to all the players, setting the playing/picking
     * stacks, and give the first player the turn.
     * All of the functionality above will be called through the respective methods belonging
     * to objects of the classes.
     */
    public void setup() {
        getTable().getDeck().initialize(); // create cards
        getTable().getDeck().shuffle(); // shuffle
        for (Player player: getActivePlayers()) {
            player.getPlayerHand().setCards(getTable().getDeck().distribute()); // give all players their cards.
        }
        getTable().getDeck().setUpPlayingStack(); // now need to check the playingStack first card, and apply the rules for the first player turn. Wild_Four is already dealt with.
        getTable().setCurrentIndex(0); // currentPlayer is set to the player to the left of the dealer. (was 0 before)
    }

    /**
     * Returns the current winner of the game, if there is one.
     * @return of type <>Player<>, returns the winner of the game, if there is one.
     */
    public Player getRoundWinner() {
        return this.roundWinner;
    }

    /**
     * The only time this method is invoked is when it is time to set a winner.
     * This means that it requires findWinnerInGame() to have been called, to first assure that there is a winner.
     * @param roundWinner
     */
    public void setRoundWinner(Player roundWinner) {
        this.roundWinner = roundWinner;
    }

    /**
     * The globalWinner is the one who wins the entire game, once they have accumulated 500 or more points.
     * @return of type <>Player<> representing the globalWinner.
     */
    public Player getGlobalWinner() {
        return this.globalWinner;
    }

    /** Enables us to set the GlobalWinner and then end the execution of the game.
     *
     * @param globalWinner
     */
     public void setGlobalWinner(Player globalWinner) {
        this.globalWinner = globalWinner;
    }

    /**
     * This method will iterate through the players and their hands in the game to see if there is a player who has no cards.
     * This player will be the winner, and should be returned so that the method setWinner() can be used at a later stage by the GameLogic class.
     * @return of type <>Player<>, representing the winner of the game. If there is no winner, the method returns null, which will need to be caught by the GameLogic class.
     */
    public Player findWinnerInGame() {
        boolean winnerFound = false;
        for(Player player: getActivePlayers()) {
            int playerHandSize = player.getPlayerHand().getCards().size();
            if (playerHandSize == 0) {
                return player;
            }
        }
        return null;
    }

    /**
     * While waiting, players can check the rule-book. (Website link...)
     * @return
     */
    public String getRules() {
        return "";
    }
    /**
     * The masterStart method is the first method that is called to initialize a new game.
     * It asks the User for a simple input to determine which game mode he wants to play.
     * After choosing a Server.Game Mode and entering the expected input, this method will call the corresponding
     * start() method that sets up the game in the desired Server.Game Mode.
     */

    public void masterStart() {
        //chooseGameMode();
        boolean waitingForInput = true;

        while(waitingForInput){
            Scanner chosenGameMode = new Scanner(System.in);
            String gameMode = chosenGameMode.nextLine();
            switch(gameMode){
                case "n":
                    System.out.println("You chose a normal game of Uno.");
                    start();
                    waitingForInput = false;
                    break;

                case "7":
                    System.out.println("You chose Seven-0 Server.Game Mode");
                    startSevenTo0();
                    waitingForInput = false;
                    break;

                case "h":
                    System.out.println("Below are the rules");
                    System.out.println("INSERT HELP MENU HERE OR CALL HELP MENU METHOD");
                    break;
            }
        }
    }
    /**
     * The start method will instantiate all the initial processes of the game,
     * such as creating the deck (with all the cards), shuffling the deck, creating
     * the players, distributing the cards to all the players, setting the playing/picking
     * stacks, and give the first player the turn.
     * All of the functionality above will be called through the respective methods belonging
     * to objects of the classes.
     */
    public void start(){

    }

    /**
     * This mehtod will start the Server.Game mode Seven to 0 which is the same a normal Uno, with the only twist being,
     * that
     */
    public void startSevenTo0(){

    }

    /**
     * While waiting, players can check the rule-book. (Website link...)
     * @return
     */


//    @Override
//    public ArrayList<Player> createListOfPlayers() {
//        return super.createListOfPlayers();
//    }

    // for preliminary testing purposes
    public static void main(String[] args) {

        ArrayList<Player> playerNames = new ArrayList<> ();
        Game firstGame = new Game (playerNames, GameType.NORMAL);
        firstGame.masterStart ();
    }
}