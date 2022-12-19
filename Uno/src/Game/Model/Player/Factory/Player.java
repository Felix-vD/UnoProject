
package Game.Model.Player.Factory;

import Game.Model.Card.Card;

import java.util.ArrayList;

public abstract class Player {

    public class Hand {
        private ArrayList<Card> playerCards;
        private Player player;

        /**
         * Creates an instance of Hand, requiring the parameter of a player.
         * @param player The player who is related to this hand.
         */
        public Hand(Player player) {
            this.player = player;
            this.playerCards = new ArrayList<>();
        }

        /**
         * Returns the player associated with this hand.
         */
        public Player getPlayer() {
            return this.player;
        }

        /**
         * Changes the player of this hand to a player passed as a parameter.
         * @param player of type <>Player<>, representing the new owner (player) that has this hand.
         */
        public void setPlayer(Player player) {
            this.player = player;
        }

        /**
         * Returns the cards inside this hands.
         * @return of type ArrayList<Card>, representing the cards that the player (associated to this hand) currently possesses.
         */
        public ArrayList<Card> getCards() {
            return this.playerCards;
        }

        /**
         * This method is required so that upon the first distribution, we can immediately set the player's hand to this ArrayList<Card>.
         * @param distributedCards is the ArrayList<Card> that is returned by the distribute() method in the Table class.
         */
        public void setCards(ArrayList<Card> distributedCards) {
            this.playerCards = distributedCards;
        }
    }

    private Hand hand;
    private int number;

    private int score;

    private String name;

    /**
     * Creates an instance of Player, requiring the parameter of type <>int</>
     * representing the player number ID.
     * @param number of type <>int</\>, refers to the player number ID.
     * @param name of type String, representing the name of the player.
     */
    public Player(int number, String name) {
        this.number = number;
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
     * Returns the number of this player (player has a name but for storage purposes, a number is also provided).
     * @return of type int, representing the number corresponding to this player.
     */
    public int getNumber() {
        return this.number;
    }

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
}