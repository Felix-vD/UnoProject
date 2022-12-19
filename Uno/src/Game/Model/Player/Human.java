package Game.Model.Player;

import Game.Model.Card.Card;
import Game.Model.Player.Factory.Player;
import Game.Model.Table.Table;

public class Human extends Player {

    /**
     * Creates an instance of Human (meaning user-controlled player).
     * @param number Represents the player number ID of the human (player) who interacts with the game.
     */
    public Human(int number, String name) {
        super(number, name);
    }

    // Concerns:
    //     * The method follows the following procedure:
    //     * Reads input from the player, specific switch-case menu.
    //     * 1) "p" for pick card (from playingStack), the method will return null.(Validation and action in giveTurn in Table)
    //     * 2) "(any valid number)" parsed to integer, subtract 1 and compare to indices of getPlayerHand().
    //     * ---- If it is valid, then it is removed from the player's hand, and added to the playingStack. (Validation and action in giveTurn in Table)
    //     */
    // How can this method be implemented into the controller? For computer player, it should have no parameters.
    // PlayTurn depends on user input, but for the computer player, this will not be the case. How do we account for this difference?
    // How does the computerPlayer see the top card in the deck...?
    // The user will use the Controller, so it will handle their inputs.
    // This method should RESPOND to the user input, and make a change accordingly to the model.

    // OLD DESCRIPTION:
    //         * This method should request a parameter of type int, representing the number for the card. This number will need to be reduced by 1 to match with the index.
    //     * The validation for this method will belong in the view, where the input is made. This method is called by the giveTurn() method within gameLogic.
    //            * Thus, the validation for this method belongs BEFORE calling giveTurn(), assuring that the user's inputted preferences match with what can be done.
    //            * The method takes a parameter int and then searches the user's card collection for the card, takes it, and returns the card (it does NOT take the card out of the hand yet).
    //            * The card is removed from the hand when the gameLogic checks if the card is indeed valid/playable.
    //     * This is why we need the method isValidMove in the Table class, which will then enable us to directly call the method within the gameLogic.
    //     * AFTER the card is played, the functionality is tested and applied to the remaining users.
    //            * Maybe the following methods: applyWild(), applyWildFour() (calls applyWild()), applySkip(), applyDrawTwo(), applyReverse().
    //            * These methods will apply on the next player, so that the giveTurn() method is spared from applying these functions, then gameLogic class should probably be complete.

    /**
     * This method will take the already validated input from the user regarding their selection of the card that is to be played.
     * This method simply returns the card that corresponds to that number which was passed through.
     * The reason that it does not remove the card is because the table validates whether or not it is a valid card.
     * @param cardNumber of type int, represents the card number (from the view list of the user) that the user wishes to play.
     * @return Of type <>Card<>, the card corresponding to the choice of the user in the GameLogicController.
     * @requires The input is valid within the range of cards that is available for the user. 1 <= input <= player.getPlayerHand().size();
     * @ensures A card is returned based on the input that is provided, corresponding to the appropriate Card in the ArrayList<Card> inside this player's Hand.
     */
    @Override
    public Card playCard(int cardNumber) {
        int newIndex = cardNumber - 1;
        return this.getPlayerHand().getCards().get(newIndex);
    }

    /**
     * Returns a String containing the player's hand, in a visually appealing manner.
     * @return A String with the player's hand.
     */
    @Override
    public String toString() {
        return "";
    }


}