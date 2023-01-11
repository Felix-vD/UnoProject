package Server.Game.View.Contract;

import Client.Player.Factory.Player;
import Server.Game.Model.Card.Card;
import Server.Game.Model.ColorSequences;
import Server.Game.Model.Table.Table;

import java.util.ArrayList;

public interface StateRepresentation {

    default String cardRepresentation(Card card) {
        String output = "";
        String writing = card.getColor() + " " + card.getValue();
        switch(card.getColor()) {
            case BLUE:
                output += ColorSequences.BLUE_BOLD + writing;
                break;
            case RED:
                output += ColorSequences.RED_BOLD + writing;
                break;
            case GREEN:
                output += ColorSequences.GREEN_BOLD + writing;
                break;
            case YELLOW:
                output += ColorSequences.YELLOW_BOLD + writing;
                break;
            case SPECIAL:
                output += ColorSequences.PURPLE_BOLD + writing;
                break;
        }
        return output + "" + ColorSequences.RESET;
    }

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
            output += players.get(i).getName() + " (" + players.get(i).getPlayerHand().getCards().size() + " cards, " + players.get(i).getScore() + " points)" + ColorSequences.RESET + "     ";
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
}
