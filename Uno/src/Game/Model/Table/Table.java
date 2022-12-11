package Game.Model.Table;

import Game.Model.Card.Card;
import Game.Model.Card.Color;
import Game.Model.Deck.Deck;
import Game.Model.Player.ComputerPlayer;
import Game.Model.Player.Factory.Player;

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
     * Method checks if a card that is potentially being played by a player (not put down yet) is a valid card given the circumstances.
     * @param card The card that is being attempted to be played, by a HUMAN player.
     * @return of type boolean, true if the card can be played, false if it is invalid.
     */
    public boolean validMove(Card card) { // if player.playCard() is valid... , the controller will catch and basically repeat request if not.
        Card topCard = deck.getTopCardPlayingStack();
        if (!card.getColor().equals(Color.SPECIAL)) { // not special, means we go into normal colored.
            if (card.getColor().equals(topCard.getColor())) {
                return true;
            }
            if (card.getValue().equals(topCard.getValue())) {
                return true;
            }
            return false;
        }
        return true;
    }

    /**
     * The computerPlayer needs to know if it can play a card in the given circumstances given the cards that it possesses.
     * This method will return an int representing the index position of the card that it deems to be a valid play.
     * @param player Of type <>ComputerPlayer<> representing the computerPlayer that needs to know if it can play a method.
     * @return of type int, representing the index position of the card in the player's hand that can be played. Returns -1 if no available card, which needs to be processed
     * by the game or the table controller to tell the player to pick up a card.
     */
    public int canPlayMove(ComputerPlayer player) {
        Card topCard = deck.getTopCardPlayingStack();

        for (int i = 0; i < player.getPlayerHand().getCards().size(); i++) {
            Card currentCard = player.getPlayerHand().getCards().get(i);
            if (validMove(currentCard)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Provides a picture of the table (as visually appealing as possible through text).
     * @return A String that represents the table, will include information about the deck, players, and more.
     */
    @Override
    public String toString() {
        return "";
    }

}