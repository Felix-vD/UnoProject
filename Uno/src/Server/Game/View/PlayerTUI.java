package Server.Game.View;

import Client.Player.Factory.Player;
import Server.Game.View.Contract.UI;

public class PlayerTUI implements UI {

    /**
     * Accepts a parameter (String message) and prints it to Standard Output.
     * @param message of type String.
     */
    @Override
    public void message(String message) {
        System.out.println(message);
    }

    /**
     * Accepts a parameter (String message) and prints it to Standard Output.
     * @param message of type String.
     */
    @Override
    public void messageWarning(String message) {
        System.out.println(message);
    }

    /**
     * Accepts a parameter (String message) and prints it to Standard Output.
     *
     * @param message of type String.
     */
    @Override
    public void messageError(String message) {
        System.out.println(message);
    }

    /**
     * Accepts a parameter (Object object) and prints the state to Standard Output.
     *
     * @param object of type String.
     */
    @Override
    public void printObjectState(Object object) {
        System.out.println(object.toString());
    }

    /**
     * This method asks the player to either play a valid card or pick up a card from the pickup stack.
     * Displayed everytime it is someone's turn.
     */
    public void yourTurn(){
        System.out.print("Its your turn! Select a valid card by typing (CARD_NUMBER) and pressing enter\n" +
                "or (p) and enter to pick up a card. \n> ");
    }

    /**
     * This method displays a players card collection in a formatted manner.
     */
    public void displayCards(Player player){
        message("----------------------------------------------------");
        String output = "";
        output += "Hey, " + player.getName() + ", your cards are:\n";
        int counter = 1;
        for (int i = 0; i < player.getPlayerHand().getCards().size(); i++) {
            output += counter + ") " + player.getPlayerHand().getCards().get(i).toString() + "     ";
            counter++;
        }
        message(output);
        message("----------------------------------------------------");
    }

    /**
     * This output is generated when a player attempts to play an invalid card.
     */
    public void invalidCard(){
        messageWarning("===========================================================================\n "
                + "Please choose a valid card to place on the pile, else pick up another card\n"+
                "===========================================================================");
    }

    /**
     * This output is generated when a player's input is invalid.
     */
    public void invalidInput(){
        messageWarning("===========================================================================\n "
                + "Please make sure that you have a valid input\n"+
                "===========================================================================");
    }

    /**
     * This output is generated when a player's selected number is out of bounds.
     */
    public void inputOutOfBounds(){
        messageWarning("===========================================================================\n "
                + "Please make sure that you are typing a valid number in your list of cards.\n"+
                "===========================================================================");
    }

}
