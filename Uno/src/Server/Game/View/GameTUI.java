package Server.Game.View;

import Client.Player.Factory.Player;
import Client.Player.Human;
import Server.Game.Model.Table.Table;
import Server.Game.View.Contract.StateRepresentation;
import Server.Game.View.Contract.UI;

import java.util.ArrayList;
import java.util.Scanner;

public class GameTUI implements UI, StateRepresentation { // to eliminate the need of system.out (should not be in any other class)

    /**
     * This Menu will be displayed before the game starts.
     * It represents the options the player setting up the game,
     * including a normal mode, a Seven-0 Uno mode and a help menu,
     * that provides explanations for the different game modes.
     */
    public void displayGameMode(){
        messageScanner(
                "......Welcome to UNO!!! While you are here please\n"+
                "......choose a gamemode of your liking by typing: \n"+
                "---->       N      <---- for Normal Game\n"+
                "---->       S      <---- for Seven-0\n"+
                "---->       P      <---- for Progressive\n"+
                "......in the console and pressing enter \n"+
                "......If you wish to learn more about the rules of\n"+
                "......the Server.Game Modes, please type: \n"+
                "---->       H      <---- for help menu \n"+
                "......and press enter. \n"+
                "=============================================================\n> ");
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
        message(tableRepresentation(table));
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