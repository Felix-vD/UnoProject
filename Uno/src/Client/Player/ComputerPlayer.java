package Client.Player;

import Server.Game.Model.Card.Card;
import Server.Game.Model.Card.Color;
import Client.Player.Factory.Player;

import java.util.HashMap;
import java.util.Map;

public class ComputerPlayer extends Player {


    /**
     * Creates an instance of ComputerPlayer (plays the best possible move).
     * @param number Represents the player number ID of the computer (player) who interacts with the game.
     */
    public ComputerPlayer(int number, String name) {
        super(number, name);
    }



    // This method will be a bit different, first the method validMove will be called by the gameLogic for a computer player.
    // There will be no need for input detection, instead the controller will need to check instanceof for if it is a computer player.

    /**
     * This method will depend on the circumstance that the GameLogic class calls the method validMove for the computerPlayer.
     * The controller will therefore need to check for the fact that this player is an instanceof ComputerPlayer.
     * The playCard method will not be called directly, instead, we can either have a method in the table called canPlayMove() which requests a parameter of type ComputerPlayer.
     * The output of canPlayMove will be the input of playCard() - if -1, computerPlayer must pick a card, otherwise, they play the card corresponding to the index position passed.
     * @param cardNumber of type int, referring to the potential index position of a card that can be played according to the game rules.
     * @return
     */

    @Override
    public Card playCard(int cardNumber) { // Update the method with the appropriate picking of the card, and also with the randomization to choose a random color if the card is a wild.
        // We can later develop a more advanced decision-making protocol for choosing the color, like choosing the color that the computerPlayer has most cards in.
        return this.getPlayerHand().getCards().get(cardNumber);
    }

    /**
     * This method is responsible for choosing a random color in the event that the computerPlayer plays a wild.
     * @return of type enum Color, for the color that the game is set to.
     */
    public Color wildChoice() {
        HashMap<Color, Integer> colorSelection = new HashMap<>();
        for (Card card: this.getPlayerHand().getCards()) {
            if (!colorSelection.containsKey(card.getColor())) {
                colorSelection.put(card.getColor(), 1);
            } else {
                int previousCount = colorSelection.get(card.getColor());
                colorSelection.put(card.getColor(), previousCount + 1);
            }
        }
        int currentMax = 0;
        Color mostFrequent = null;
        for (Map.Entry<Color, Integer> entryPair: colorSelection.entrySet()) {
            if (!entryPair.getKey().equals(Color.SPECIAL)) {
                if (entryPair.getValue() >= currentMax) {
                    currentMax = entryPair.getValue();
                    mostFrequent = entryPair.getKey();
                }
            }
        }
        return mostFrequent;
    }
}