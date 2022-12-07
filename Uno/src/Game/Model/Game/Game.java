package Game.Model.Game;

import Game.Model.Player.Factory.Player;
import Game.Model.Table.Table;

import java.util.ArrayList;
import java.util.Collections;

public class Game {
    private Table table;
    private Player winner;

    private boolean direction; // true for clockwise, false for counter-clockwise.
    private ArrayList<Player> activePlayers;


    /**
     * Creates an instance of <>Game</>, and instantiates the table upon which the game is played.
     */
    public Game(ArrayList<Player> activePlayers) {
        Collections.shuffle(activePlayers);
        this.activePlayers = activePlayers;
        this.winner = null;
        this.table = new Table(activePlayers);
        this.direction = true;
    }

    /**
     * The start method will instantiate all the initial processes of the game,
     * such as creating the deck (with all the cards), shuffling the deck, creating
     * the players, distributing the cards to all the players, setting the playing/picking
     * stacks, and give the first player the turn.
     * All of the functionality above will be called through the respective methods belonging
     * to objects of the classes.
     */
    public void start() {

    }


    /**
     * While waiting, players can check the rule-book. (Website link...)
     * @return
     */
    public String getRules() {
        return "";
    }
}
