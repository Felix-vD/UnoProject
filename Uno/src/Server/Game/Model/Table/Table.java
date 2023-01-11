package Server.Game.Model.Table;

import Server.Game.Model.Card.Card;
import Server.Game.Model.Card.Color;
import Server.Game.Model.ColorSequences;
import Server.Game.Model.Deck.Deck;
import Client.Player.ComputerPlayer;
import Client.Player.Factory.Player;

import java.util.ArrayList;

public class Table {
    private ArrayList<Player> players; // do we need a setter? Dealer will always be the first player in the list.
    private Deck deck;
    private int currentIndex;
    private Color currentColor; // property must be updated after each turn, cannot be SPECIAL!!


    /**
     * Creates an instance of Table, requiring the playerList, Deck, and direction to be instantiated.
     */
    public Table(ArrayList<Player> players) {
        this.players = players;
        this.deck = new Deck();
        this.currentIndex = 0;
        this.currentColor = null;
    }

    /**
     * Returns the field variable deck of type <>Deck</>.
     * @return Returns the field variable deck of type <>Deck</>
     */
    public Deck getDeck() {
        return this.deck;
    }

    /**
     * Returns the field variable currentIndex, refering to the index position of the player in the ArrayList<Player>
     * players whose turn it is CURRENTLY.
     * @return of type int, representing the field variable currentIndex (in the list of players being iterated for turns)
     */
    public int getCurrentIndex() {
        return this.currentIndex;
    }

    /**
     * Sets the field variable currentIndex to an appropriate index in the size of the ArrayList<Player> players.
     * @param index of type int, referring to the index of the player whose turn it is CURRENTLY.
     * @ensure 0 <= index <= players.size() - 1
     */
    public void setCurrentIndex(int index) { // do we update method signature?
        if (index >= 0 && index < players.size()) {
            this.currentIndex = index;
        } else {
            throw new IndexOutOfBoundsException("The index that is desired for the current player is not valid");
        }
    }

    /**
     * Returns the ArrayList<Player> containing the list of players part of the game.
     * @return Returns the ArrayList<Player> containing the list of players part of the game.
     */
    public ArrayList<Player> getPlayers() {
        return this.players;
    }

    /**
     * Returns the dealer in the game (of type <>Player<>).
     * @return of type <>Player<>, representing the dealer.
     */
    public Player getDealer() {
        return getPlayers().get(0);
    }

    /**
     * Returns the current Color.
     * @return of type <>Color<>, which represents the current color of the game.
     */
    public Color getCurrentColor() {
        return this.currentColor;
    }

    /**
     * Sets the currentColor (getting the topCard from the playingStack) parameter.
     * The need for this parameter is for the Wild change color.
     * @param color The current Color of the topCard in the pile.
     * @ensure The field variable currentColor is changed to the parameter passed.
     */
    public void setCurrentColor(Color color) {
        this.currentColor = color;
    }


    /**
     * Sets up the initial hands for all of the players, by calling the method distribute() in the player class on each player.
     * @requires getPlayers() is initialized, and secondly, the getDeck() does not return null.
     * @ensure for every player in the game, player.getHand().size() == 7. The size of the deck.pickingStack() decrements accordingly.
     */
    public void setPlayerHands() {
        for (Player player: getPlayers()) {
            for (Card card: deck.distribute()) {
                player.getPlayerHand().getCards().add(card); // have a print after this method, saying that cards distributed.
            }
        }
    }

    /**
     * Provides a picture of the table (as visually appealing as possible through text).
     * @return A String that represents the table, will include information about the deck, players, and more.
     */
    @Override
    public String toString() {
        String output = "The player order is: ";
        for (int i = 0; i < players.size(); i++) {
            output += (i+1) + ") ";
            if (i == 0) {
                output += "(DEALER) ";
            }
            if (i == getCurrentIndex()) {
                output += ColorSequences.CYAN_UNDERLINED;
            }
            output += players.get(i).getName() + " (" + players.get(i).getPlayerHand().getCards().size() + " cards, " + players.get(i).getScore() + " points)" + ColorSequences.RESET + "     ";
        }
        output += "\n" + ColorSequences.WHITE_UNDERLINED + "TABLE STATUS" + ColorSequences.RESET + " - ";
        output += "The current card of play is: " + this.getDeck().getTopCardPlayingStack().toString();
        output += "\nThe current color is: ";
        String result = "";
        switch(this.getCurrentColor()) {
            case BLUE:
                result += ColorSequences.BLUE_BOLD + "BLUE";
                break;
            case GREEN:
                result += ColorSequences.GREEN_BOLD + "GREEN";
                break;
            case YELLOW:
                result += ColorSequences.YELLOW_BOLD + "YELLOW";
                break;
            case RED:
                result += ColorSequences.RED_BOLD + "RED";
                break;
        }
        output += result + "" + ColorSequences.RESET;
//        }
        return output;
    }

}