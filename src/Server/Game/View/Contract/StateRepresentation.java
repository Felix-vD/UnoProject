package Server.Game.View.Contract;

import Client.Player.Factory.Player;
import Client.Player.Hand;
import Server.Game.Model.Card.Card;
import Server.Game.Model.ColorSequences;
import Server.Game.Model.Table.Table;

import java.io.DataInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;

public interface StateRepresentation {

    public static final String BORDER = ColorSequences.RED_BOLD + " ================================================================================== " + ColorSequences.RESET;
    public static final String NEWLINE_REPLACEMENT = "<>";
    /**
     * This method creates the String representation (with colors) for the state of a card.
     * @param card of type <>Card<>
     * @return of type String, representing the state of the card.
     */
    default String cardRepresentation(Card card) {
        String output = "";
        String writing = card.getColor() + " " + card.getValue();
//        switch(card.getColor()) {
//            case BLUE:
//                output += ColorSequences.BLUE_BOLD + writing;
//                break;
//            case RED:
//                output += ColorSequences.RED_BOLD + writing;
//                break;
//            case GREEN:
//                output += ColorSequences.GREEN_BOLD + writing;
//                break;
//            case YELLOW:
//                output += ColorSequences.YELLOW_BOLD + writing;
//                break;
//            case SPECIAL:
//                output += ColorSequences.PURPLE_BOLD + writing;
//                break;
//        } // TODO: COMMENTED OUT BECAUSE COLOR RUINS IT.
        return writing; // // TODO: ADD RESET  + "" + ColorSequences.RESET
    }

    /**
     * This method creates the String representation (with colors) for the state of a table.
     * @param table of type <>Table<>, representing the table.
     * @return of type String, representing the state of the table.
     */
    default String tableRepresentation(Table table) {
        String output = "The player order is: ";
        ArrayList<Player> players = table.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            output += (i+1) + ") ";
            if (i == 0) {
                output += "(DEALER) ";
            }
            if (i == table.getCurrentIndex()) {
                output += ColorSequences.CYAN_UNDERLINED;
            }
            output += playerRepresentation(players.get(i)) + ColorSequences.RESET + "     ";
//        players.get(i).getName() + " (" + players.get(i).getPlayerHand().getCards().size() + " cards, " + players.get(i).getScore() + " points)"
        }
        output += "\n" + ColorSequences.WHITE_UNDERLINED + "TABLE STATUS" + ColorSequences.RESET + " - ";
        output += "The current card of play is: " + cardRepresentation(table.getDeck().getTopCardPlayingStack());
        output += "\nThe current color is: ";
        String result = "";
        switch(table.getCurrentColor()) {
            case BLUE:
                result += ColorSequences.BLUE_BOLD + "BLUE";
                break;
            case GREEN:
                result += ColorSequences.GREEN_BOLD + "GREEN";
                break;
            case YELLOW:
                result += ColorSequences.YELLOW_BOLD + "YELLOW";
                break;
            case RED:
                result += ColorSequences.RED_BOLD + "RED";
                break;
        }
        output += result + "" + ColorSequences.RESET;
        return output;
    }

    /**
     * This method returns the String representation of the player, containing their name and the amount of points accumulated.
     * @param player of type <>Player<>
     * @return of type String.
     */
    default String playerRepresentation(Player player) {
        String output = "";
        output += player.getName() + " (" + player.getPlayerHand().getCards().size() + " cards, " + player.getScore() + " points)";
        return output;
    }

    /**
     * This method returns the String representation of a player's hand.
     * @param player of type <>Player<>.
     * @return of type String, representing the String representation.
     */
    default String handRepresentation(Player player) {
        int counter = 1;
        String output = "\n" + player.getName() + "'s Cards are shown below:\n";
        for (int i = 0; i < player.getPlayerHand().getCards().size(); i++) {
            output += counter + ") " + cardRepresentation(player.getPlayerHand().getCards().get(i)) + "     ";
            counter++;
        }
        return output;
    }

    /**
     * This method returns the String representation of the player and their cards.
     * @param playersList of type ArrayList<Player>, representing the list of players.
     * @return of type String.
     */
    default String playersWithCardsRepresentation(ArrayList<Player> playersList) {
        String output = "\n";
        int counter = 1;
        for (Player player: playersList) {
            output += player.getName() + " (" + player.getPlayerHand().getCards().size() + " cards)";
        }
        return output;
    }

    /**
     * This method creates the ScoreBoard of the list of players.
     * @param playersList of type ArrayList<>Player<>.
     * @return of type String, representing the scoreboard.
     */
    default String scoreboardRepresentation(ArrayList<Player> playersList) {
        String output = "";
        ArrayList<Player> playersInOrder = new ArrayList<>();
        playersInOrder.addAll(playersList);
        for (int i = 0; i < playersInOrder.size() - 1; i++) {
            for (int k = i + 1; k < playersInOrder.size(); k++) {
                if (playersInOrder.get(i).getScore() < playersInOrder.get(k).getScore()) {
                    Collections.swap(playersInOrder, i, k);
                }
            }
        }
        // List Is In Order:
        output += BORDER + NEWLINE_REPLACEMENT;
        for (int i = 0; i < playersInOrder.size(); i++) {
            output += ColorSequences.CYAN_UNDERLINED + (i+1) + ") " + playersInOrder.get(i).getName() + " with " + playersInOrder.get(i).getScore() + " points." + ColorSequences.RESET + NEWLINE_REPLACEMENT;
        }
        output += BORDER + NEWLINE_REPLACEMENT;
        return output;
    }
}
