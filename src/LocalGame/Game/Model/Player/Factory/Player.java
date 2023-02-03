
package LocalGame.Game.Model.Player.Factory;

import LocalGame.Game.Model.Player.Hand;
import LocalGame.Game.Model.Card.Card;

public abstract class Player {

    private Hand hand;
    private int number;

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
     * This method should request a parameter of type int, representing the number for the card. This number will need to be reduced by 1 to match with the index.
     * The validation for this method will belong in the view, where the input is made. This method is called by the giveTurn() method within gameLogic.
     * Thus, the validation for this method belongs BEFORE calling giveTurn(), assuring that the user's inputted preferences match with what can be done.
     * The method takes a parameter int and then searches the user's card collection for the card, takes it, and returns the card (it does NOT take the card out of the hand yet).
     * The card is removed from the hand when the gameLogic checks if the card is indeed valid/playable.
     * This is why we need the method isValidMove in the Table class, which will then enable us to directly call the method within the gameLogic.
     * AFTER the card is played, the functionality is tested and applied to the remaining users.
     * Maybe the following methods: applyWild(), applyWildFour() (calls applyWild()), applySkip(), applyDrawTwo(), applyReverse().
     * These methods will apply on the next player, so that the giveTurn() method is spared from applying these functions, then gameLogic class should probably be complete.
     * @requires The input is valid within the range of cards that is available for the user. 1 <= input <= player.getPlayerHand().size();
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