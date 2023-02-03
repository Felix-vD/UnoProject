package NetworkServer.Game.Model.Player;

import NetworkServer.Game.Model.Card.Card;
import NetworkServer.Game.Model.Player.Factory.Player;

public class Human extends Player {

    /**
     * Creates an instance of Human (meaning user-controlled player).
     * @param name Represents the player name of the human (player) who interacts with the game.
     */
    public Human(String name) {
        super(name);
    }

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
        return this.getPlayerHand().getCards().get(cardNumber);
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