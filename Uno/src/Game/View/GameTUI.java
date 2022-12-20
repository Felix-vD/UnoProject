package Game.View;

import Game.Model.Player.Factory.Player;
import Game.Model.Player.Human;

import java.util.ArrayList;
import java.util.Scanner;

public class GameTUI implements UI { // to eliminate the need of system.out (should not be in any other class)
    @Override
    public void message(String message) {
        System.out.println(message);
    }

    @Override
    public void messageWarning(String message) {
        System.out.println(message);
    }

    @Override
    public void messageError(String message) {
        System.out.println(message);
    }

    @Override
    public void printObjectState(Object object) {
        System.out.println(object.toString());
    }
    public ArrayList<Player> createListOfPlayers(){
        System.out.println("========================================================================");
        System.out.println("Please enter the name of each player and press enter afterwards,\n" +
                " once finished, press x and enter to confirm the Player List and choose a Gamemode.");
        System.out.println("========================================================================");
        boolean enteringNames = true;
        ArrayList<Player> playerNames = new ArrayList<> ();
        int playerNumber = 1;
        while(enteringNames) {

            Scanner newPlayerNames = new Scanner(System.in);
            String playerName = newPlayerNames.nextLine();

            if (playerName == null || playerName.isEmpty()) {
                System.out.println("Enter a Player name");
                throw new IllegalArgumentException("Please enter a player name!");
            }

            if (playerName.equals("x")) {
                enteringNames = false;
            } else {
                Player newPlayer = new Human (playerNumber, playerName);
                playerNumber ++;
                playerNames.add(newPlayer);
            }
        }

        return playerNames;
    }

    /**
     * This Menu will be displayed beofore the game starts.
     * It represents the options the player setting up the game,
     * including a normal mode, a Seven-0 Uno mode and a help menu,
     * that provides explanations for the different game modes.
     */
    public void chooseGameMode(){
        message("=============================================================\n"+
                "......Welcome to UNO!!! While you are here please\n"+
                "......choose a gamemode of your liking by typing: \n"+

                "---->       n      <---- for normal game\n"+
                "---->       7      <---- for seven to 0\n"+

                "......in the console and pressing enter \n"+
                "......If you wish to learn more about the rules of\n"+
                "......the Game Modes, please type: \n"+

                "---->       h      <---- for help menu \n"+

                "......and press enter. \n"+
                "=============================================================");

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
     * This method asks the player to either play a valid card or pick up a card from the pickup stack.
     * Displayed everytime it is someone's turn.
     */
    public void yourTurn(){
        message("Its your turn! Select a valid card by typing ((CARDNAMES))and pressing enter\n" +
                " or p and enter to pick up a card.");
    }

    /**
     * This method displays a players card.
     */
    public void displayCards(){
        message("----------------------------------------------------");
        message("Here are your cards: ");
        message("Get Players cards from Arraylist<Cards> playerHand"); //are the getters for the cards in here(loop through the arraylist)?
        message("----------------------------------------------------");
    }

    /**
     * Displays the current top card of the playing stack.
     */
    public void currentTable(){
        message(" -------------");
        message("|"+"GET CURRENT CARD"+"|");//are getters for the current card in here?
        message(" -------------");
    }

    /**
     * Informs the other Players that Player getPlayer left the game.
     */
    public void someoneLeftTheGame(){
        messageError("Player " + "GET PLAYER THAT LEFT" + " left the game.");
    }

    public void showScore(){
        message("Your score after this round is: ");
    }
}