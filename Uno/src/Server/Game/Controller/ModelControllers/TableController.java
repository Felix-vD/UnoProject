package Server.Game.Controller.ModelControllers;

import Client.Player.ComputerPlayer;
import Client.Player.Factory.Player;
import Client.Player.Human;
import Server.Game.Model.Card.Card;
import Server.Game.Model.Card.Color;
import Server.Game.Model.Card.Value;
import Server.Game.Model.Table.Table;
import Server.Game.View.GameTUI;
import Server.Game.View.PlayerTUI;
import java.util.ArrayList;
import java.util.Scanner;

public class TableController {
    private Table table;
    private PlayerTUI playerTUI;
    private GameTUI gameTUI;
    private ArrayList<String> wildPossibilities;

    private final static int EXIT_NUMBER = -10;

    public TableController(Table table, PlayerTUI playerTUI, GameTUI gameTUI) {
        this.table = table;
        this.playerTUI = playerTUI;
        this.gameTUI = gameTUI;
        this.wildPossibilities = new ArrayList<>();
        this.wildPossibilities.add("B");
        this.wildPossibilities.add("G");
        this.wildPossibilities.add("Y");
        this.wildPossibilities.add("R");
    }

    public Table getTable() {
        return this.table;
    }

    public PlayerTUI getPlayerTUI() {
        return this.playerTUI;
    }

    public GameTUI getGameTUI() {
        return this.gameTUI;
    }

    /**
     * Method checks if a card that is potentially being played by a player (not put down yet) is a valid card given the circumstances.
     * @param card The card that is being attempted to be played, by a player.
     * @return of type boolean, true if the card can be played, false if it is invalid.
     */
    public boolean validMove(Card card) { // if player.playCard() is valid... , the controller will catch and basically repeat request if not.
        Card topCard = getTable().getDeck().getTopCardPlayingStack();
        if (!card.getColor().equals(Color.SPECIAL)) { // not special, means we go into normal colored.
            if (card.getColor().equals(getTable().getCurrentColor())) {
                return true;
            } else return card.getValue().equals(topCard.getValue());
        } else if (card.getValue().equals(Value.WILD_FOUR)) {
            int index = getTable().getCurrentIndex();
            Player currentPlayer = getTable().getPlayers().get(index);
            ArrayList<Card> hand = currentPlayer.getPlayerHand().getCards();
            boolean colorFound = false;
            for (Card c: hand) {
                if (c.getColor().equals(getTable().getCurrentColor())) {
                    colorFound = true;
                    break;
                }
            }
            return !colorFound;
        }
        return true;
    }

    /**
     * The computerPlayer needs to know if it can play a card in the given circumstances given the cards that it possesses.
     * This method will return an int representing the index position of the card that it deems to be a valid play.
     * @param player Of type <>ComputerPlayer<> representing the computerPlayer that needs to know if it can play a method.
     * @return of type int, representing the index position of the card in the player's hand that can be played. Returns -1 if no available card, which needs to be processed
     * by the game or the table controller to tell the player to pick up a card.
     */
    public int canPlayMove(ComputerPlayer player) {
        for (int i = 0; i < player.getPlayerHand().getCards().size(); i++) {
            Card currentCard = player.getPlayerHand().getCards().get(i);
            if (validMove(currentCard)) {
                return i;
            }
        }
        return -1;
    }

//    /**
//     * This method takes the decision of the human player. If -1, it represents picking, else it is a valid index of a card in the player's Hand.
//     * @param player The player making the selection.
//     * @return of type int, representing either picking or valid index of card that can be played.
//     */
//    public int humanPlayerSelection(Player player) {
//        Card cardChoice = null;
//        Scanner scanner = new Scanner(System.in);
//        int input = 0;
//        boolean validInput = false;
//        int choice = -1;
//        while (!validInput) {
//            getGameTUI().currentTableDisplay(getTable());
//            getPlayerTUI().displayCards(player);
//            getPlayerTUI().yourTurn();
//            String userChoice = scanner.nextLine();
//            if (userChoice.equals("P")) {
//                validInput = true;
//            } else {
//                try {
//                    choice = Integer.parseInt(userChoice) - 1;
//                } catch(NumberFormatException e) {
//                    getPlayerTUI().invalidInput();
//                }
//                if ((0 <= choice) && (choice < player.getPlayerHand().getCards().size())) {
//                    cardChoice = ((Human) player).playCard(choice); ////
//                    if (validMove(cardChoice)) {
//                        validInput = true;
//                    } else {
//                        getPlayerTUI().invalidCard();
//                    }
//                } else {
//                    getPlayerTUI().inputOutOfBounds();
//                }
//            }
//        }
//        return choice;
//    }

    /**
     * This method will apply the properties of the WILD card ot the game. This means changing the color to the choice by the player
     * whose index position is passed to the method.
     * TODO: WILD COLOR PROPERTY SHOULD BE COMPARISON BASIS, NOT TOP-CARD
     * @param playerIndex The playerIndex represents the index of the player that will make the decision for the color.
     * @ensure (Write method)
     */
    public void applyWild(int playerIndex) { // no need for applyWildFour(), it will just call the applyWild and add the 4 cards before/after the decision to the next player,
        // and also apply the skip.
        getPlayerTUI().message("A wild has been played. What color would you like to set?");
        getPlayerTUI().wildSelection();
        Scanner scanner = new Scanner(System.in);
        String input = scanner.nextLine();
        while (!this.wildPossibilities.contains(input)) {
            playerTUI.invalidInput();
            getPlayerTUI().wildSelection();
            input = scanner.nextLine();
        }
        String output = "The color is now: ";
        switch (input) {
            case "B":
                getTable().setCurrentColor(Color.BLUE);
                output += "BLUE";
                break;
            case "G":
                getTable().setCurrentColor(Color.GREEN);
                output += "GREEN";
                break;
            case "Y":
                getTable().setCurrentColor(Color.YELLOW);
                output += "YELLOW";
                break;
            case "R":
                getTable().setCurrentColor(Color.RED);
                output += "RED";
                break;
        }
        getPlayerTUI().message(output);
    }

    /**
     * When the user picks up a card that is playable, the corresponding
     * menu and scanner are displayed to accept input regarding whether or not
     * this card should be played.
     * @param card Represents the card that was picked.
     * @return Of type boolean, true if they are going to play it, false
     * if they decide against.
     */
    public boolean playPickedCard(Card card) {
        getPlayerTUI().pickedPlayableCard(card);
        ArrayList<String> possibilities = new ArrayList<>();
        possibilities.add("Y");
        possibilities.add("N");
        Scanner scanner = new Scanner(System.in);
        String input = scanner.nextLine();
        boolean result = false;
        while (!possibilities.contains(input)) {
            getPlayerTUI().invalidInput();
            getPlayerTUI().pickedPlayableCard(card);
            input = scanner.nextLine();
        }
        return input.equals("Y");
    }
}