package NetworkClient.NetworkClientTUI;

import NetworkClient.NetworkCard.NetworkCard;
import Server.Game.Model.ColorSequences;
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


}
