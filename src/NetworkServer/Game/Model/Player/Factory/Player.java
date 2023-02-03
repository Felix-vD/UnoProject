
package NetworkServer.Game.Model.Player.Factory;

import NetworkServer.Game.Model.Player.Hand;
import NetworkServer.Game.Model.Card.Card;

public abstract class Player {

    private Hand hand;
    private int score;

    private String name;

    /**
     * Creates an instance of Player, requiring the parameter of type <>String</>
     * representing the player username.
     * @param name of type String, representing the name of the player.
     */
    public Player(String name) {
        this.hand = new Hand(this);
        this.score = 0;
        this.name = name;
    }

    /**
     * Returns the ArrayList<Card> containing the player's hand.
     * @return of type ArrayList<Card>, representing the player's hand.
     */
    public Hand getPlayerHand() {
        return this.hand;
    }

    /**
     * This method will return the name of the player.
     * @return of type String, representing the player's name.
     */
    public String getName() {
        return this.name;
    }

    /**
     * This method manages the returning of the selected card (with the index position: cardNumber). It will be implemented
     * by the subclasses.
     * @ensures A card is returned based on the input that is provided.
     * @return Of type <>Card<>, the card corresponding to the choice of the user in the GameLogicController.
     */
    public abstract Card playCard(int cardNumber);

    /**
     * Getter for the player's score.
     * @return of type int.
     */
    public int getScore() {
        return this.score;
    }

    /**
     * Setter in effect, but does not replace value, instead adds more score to the value.
     * @param score of type int, representing the score of the player after winning the round.
     */
    public void updateScore(int score) {
        this.score = this.score + score;
    }

    public void setHand(Hand hand) {
        this.hand = hand;
    }
}