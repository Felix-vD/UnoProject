package Game.Model.Player;

import Game.Model.Card.Card;
import Game.Model.Player.Factory.Player;

public class ComputerPlayer extends Player {


    /**
     * Creates an instance of ComputerPlayer (plays the best possible move).
     * @param number Represents the player number ID of the computer (player) who interacts with the game.
     */
    public ComputerPlayer(int number) {
        super(number);
    }

    /**
     * The method follows the following procedure:
     * Reads input from the player, specific switch-case menu.
     * 1) "p" for pick card (from playingStack), the method will return null.(Validation and action in giveTurn in Table)
     * 2) "(any valid number)" parsed to integer, subtract 1 and compare to indices of getPlayerHand().
     * ---- If it is valid, then it is removed from the player's hand, and added to the playingStack. (Validation and action in giveTurn in Table)
     */

    // This method will be a bit different, first the method validMove will be called by the gameLogic for a computer player.
    // There will be no need for input detection, instead the controller will need to check instanceof for if it is a computer player.
    // The playCard method will not be called directly, instead, we can either have a method in the table called validMove.

    // Give computerPlayer access to deck, or move the playmove method to the table itself.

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
     *
     * @param cardNumber
     * @return Of type <>Card<>, the card corresponding to the choice of the user in the GameLogicController.
     * @requires The input is valid within the range of cards that is available for the user. 1 <= input <= player.getPlayerHand().size();
     * @ensures A card is returned based on the input that is provided.
     */
    @Override
    public Card playCard(int cardNumber) { // if wild
        return this.getPlayerHand().getCards().get(cardNumber);
    }
}
