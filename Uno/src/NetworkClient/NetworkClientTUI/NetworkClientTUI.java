package NetworkClient.NetworkClientTUI;

import NetworkClient.NetworkCard.NetworkCard;
import Server.Game.Model.Card.Card;
import Server.Game.View.Contract.UI;

import java.util.ArrayList;

public class NetworkClientTUI implements UI {
    // CONSTRUCTOR:

    /**
     * Creates a TUI for the NetworkClient.
     */
    public NetworkClientTUI() {

    }
    // MESSAGE REPRESENTATION STANDARDS:

    /**
     * This method forms the view for requesting the InetAddress.
     */
    public void requestIPAddress() {
        messageScanner("Please type in the IP-Address that you would like to use or Q to exit.\n> ");
    }

    /**
     * This method forms the view for requesting the port number.
     */
    public void requestPortNumber() {
        messageScanner("Please type in the port number that you would like to use.\n> ");
    }

    /**
     * This method forms the view for requesting the name of the player for the purpose of the handshake.
     */
    public void requestName() {
        messageScanner("Please type in the name that you would like to use in the game.\nNote that | is not permitted as a character. Type Q to exit.\n> ");
    }

    /**
     * This method presents the view of the player's hand in an organized manner.
     * @param cards of type ArrayList<NetworkCard>.
     */
    public void displayHand(ArrayList<NetworkCard> cards) {
        int counter = 1;
        String output = "";
        for (int i = 0; i < cards.size(); i++) {
            output += counter + ") " + cards.get(i).toString() + "     ";
            counter++;
        }
        message(output);
        System.out.println();
    }

    /**
     * This method displays an incoming Action Message from the Game.
     * @param message of type String.
     */
    public void regularMessage(String message) {
        System.out.println(message);
    }

    /**
     * This method displays the request for the addition of computer players by the admin.
     */
    public void addingComputerPlayers() {
        messageScanner("Please type how many computer players you would like to add:\n> ");
    }

    /**
     * This method displays the request for the game type, which will then trigger the start for the game.
     */
    public void gameStart() {
        messageScanner("Please type in the GameMode you would like to play: Progressive (P), Seven-0 (S), or Regular (R). This will start the game.\n> ");
    }

    /**
     * This method displays the request to play a picked card.
     * @param card of type String, representing the card that was picked.
     */
    public void playableCardPicked(String card) {
        messageScanner("The card you picked (" + card + ") is playable. Would you like to play it? Type Y/N:\n> ");
    }

    /**
     * This method is used to display the chat field area.
     */
    public void typePrompt() {
        System.out.print("> ");
    }

    /**
     * Method for requesting decision regarding picking a playable card.
     * @param card of type String, representing the card.
     */
    public void pickedCard(String card) {
        messageScanner("You picked the playable card: " + card + ". Would you like to play it? Type Y/N.");
    }

    /**
     * Method for requesting color choice.
     */
    public void colorChoice() {
        messageScanner("A wild is the first card of play. You are asked to choose a color. Please choose between B, G, Y, R:");
    }

    /**
     * Method used to display players for MC7 call.
     * @param cardSelected of type String, representing selected card.
     * @param players of type String[], representing all players.
     */
    public void displayPlayers(String cardSelected, String[] players) {
        String output = "You chose the card: " + cardSelected + "  ";
        for (int i = 0; i < players.length; i++) {
            String[] playerComponents = players[i].split(":"); // 0: name, 1: # cards, 2: score
            output += (i+1) + ") ";
            if (i == 0) {
                output += "(DEALER) ";
            }
            output += playerComponents[0] + " (" + playerComponents[1] + " points, " + playerComponents[2] + " cards)" + "  ";
        }
        output += "\n";
        output += "Please type the number corresponding to the player's position.\n";
        messageScanner(output);
    }

    /**
     * Method to print out text area.
     */
    public void yourTurn() {
        System.out.print("\nEnter Turn (Number of card or D for Draw) > ");
    }

    /**
     * This method displays the progressive options of the player.
     * @param progressiveHand of type ArrayList<NetworkCard>.
     * @param currentBufferOfCards of type int, representing the number of cards.
     */
    public void displayProgressiveChoice(ArrayList<NetworkCard> progressiveHand, int currentBufferOfCards) {
        String output = "";
        output += "As we are in the Progressive Game-Mode, an accumulation of " + currentBufferOfCards + " cards exists right now.";
        output += "\nYou have the following options to choose from in order to avoid picking up " + currentBufferOfCards + " cards.\n";
        int counter = 1;
        for (NetworkCard card: progressiveHand) {
            output += (counter + " " + card.toString() + "    ");
        }
        output += "\nYou may also type D if you wish to pick up all the cards.";
        regularMessage(output);
    }


}
