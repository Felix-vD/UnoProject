package Server.Game.View;

import Client.Player.Factory.Player;
import Client.Player.Human;
import Server.Game.Model.Table.Table;
import Server.Game.View.Contract.UI;

import java.util.ArrayList;
import java.util.Scanner;

public class GameTUI implements UI { // to eliminate the need of system.out (should not be in any other class)

    public ArrayList<Player> createListOfPlayers(){
        messageWarning("Please enter the name of each player and press enter afterwards,\n" +
                "once finished, press x and enter to confirm the Player List and choose a Gamemode.");
        boolean enteringNames = true;
        ArrayList<Player> playerNames = new ArrayList<> ();
        int counter = 1;
        while(enteringNames) {
            Scanner newPlayerNames = new Scanner(System.in);
            String playerName = newPlayerNames.nextLine();
            if (playerName == null || playerName.isEmpty() || playerName.equals("\n")) {
                message("Enter a player name or type 'x' to stop entering players and begin!");
            } else if (playerName.equals("x")) {
                if (!(playerNames.size() >= 2)) {
                    message("Please make sure to have a minimum of two players.");
                } else {
                    enteringNames = false;
                }
            } else {
                if (playerNames.size() != 10) {
                    Player newPlayer = new Human (playerName);
                    System.out.println(playerName + " was added. " + counter + "/10 players in total.");
                    playerNames.add(newPlayer);
                    counter++;
                } else {
                    message("You have reached the maximum capacity of players. Type 'x' to begin.");
                }
            }
        }
        return playerNames;
    }
    /**
     * This Menu will be displayed before the game starts.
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
                "......the Server.Game Modes, please type: \n"+

                "---->       h      <---- for help menu \n"+

                "......and press enter. \n"+
                "=============================================================");
    }

    /**
     * This output is generated when a player picks up cards.
     */
    public void pickedCards(int numberOfCards, Player player){
        messageWarning(player.getName() + " picked up " + numberOfCards + " cards.");
    }

    /**
     * This output is generated when a player is skipped.
     */
    public void playerSkipped(Player player){
        messageWarning(player.getName() + " was skipped.");
    }

    /**
     * Displays the state of table as it stands.
     * todo: show current color
     */
    public void currentTableDisplay(Table table){
        message(table.toString());
    }

    /**
     * Informs the other Players that Player getPlayer left the game.
     */
    public void someoneLeftTheGame(Player player){
        messageWarning("Player " + player.getName() + " left the game.");
    }

    public void showScore(Player player){
        message("Your score after this round is: ");
    }

    public void globalWinnerScreen(Player globalWinner) {
        message("The global winner is: " + globalWinner.getName());
    }
}