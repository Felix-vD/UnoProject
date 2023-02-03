package NetworkServer.Game.View;

import NetworkServer.Game.Model.Player.Factory.Player;
import NetworkServer.Game.Model.Card.Card;
import NetworkServer.Game.View.Contract.StateRepresentation;
import NetworkServer.Game.View.Contract.UI;

public class PlayerTUI implements UI, StateRepresentation {
    /**
     * The message for a playable card picked from the deck, requesting yes or no if they would like to play it.
     */
    public void pickedPlayableCard(Card card) {
        messageScanner("The card you picked (" + cardRepresentation(card) + ") is playable. Would you like to play it? Type (Y) for yes, (N) for no.\n(Note that the input is case sensitive!)\n> ");
    }

    /**
     * This method asks the player to either play a valid card or pick up a card from the pickup stack.
     * Displayed everytime it is someone's turn.
     */
    public void yourTurn(){
        messageScanner("Its your turn! Select a valid card by typing (CARD_NUMBER) and pressing enter\n" +
                "or (P) and enter to pick up a card. \n> ");
    }

    /**
     * The message that a wild has been played.
     */
    public void wildSelection() {
        messageScanner("Please type: \nB for BLUE\nG for GREEN\nY for YELLOW\nR for RED\n(Note that the input is case sensitive!)\n> ");
    }

    /**
     * This method displays a players card collection in a formatted manner.
     */
    public void displayCards(Player player){
        String output = "";
        output += "Hey, " + playerRepresentation(player) + ", your cards are:\n";
        output += handRepresentation(player);
//        int counter = 1;
//        for (int i = 0; i < player.getPlayerHand().getCards().size(); i++) {
//            output += counter + ") " + cardRepresentation(player.getPlayerHand().getCards().get(i)) + "     ";
//            counter++;
//        }
        message(output);
    }

    /**
     * This output is generated when a player attempts to play an invalid card.
     */
    public void invalidCard(){
        messageWarning("Please choose a valid card to place on the pile, else pick up another card.");
    }

    /**
     * This output is generated when a player's input is invalid.
     */
    public void invalidInput(){
        messageWarning("Please make sure that you have a valid input.");
    }

    /**
     * This output is generated when a player's selected number is out of bounds.
     */
    public void inputOutOfBounds(){
        messageWarning("Please make sure that you are typing a valid number in your list of cards.");
    }
    public void progressiveDrawTwoChoice(int cardsToPickUp){
        System.out.println("\nYou have a draw two card, which you can use to pass on the cards that need to be drawn to the next player, \n " +
                "otherwise you can choose to pick up  " + cardsToPickUp + " cards and loose your turn. \n" +
                "Enter the number for your draw two card and enter to play it or press 0 and enter to pick up the cards.");
    }
    public void playWildFourHumanChoice(){
        System.out.println("You have a wild four, if you want to play it, press Y and enter, else N and enter.");
    }
    public void choosePlayerToSwitchHandsWith(){
        System.out.println("You can now choose a player you want to swap your cards with by entering that players " +
                "number/position at the table and pressing enter");
    }

}
