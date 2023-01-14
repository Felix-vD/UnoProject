package Server.Game.Controller.ModelControllers;

import Client.Player.Factory.Player;
import Client.Player.Human;
import Server.Game.Model.Game.Game;
import Server.Game.Model.Game.GameType;
import Server.Game.Model.PlayerLists.ForfeitedList;
import Server.Game.Model.PlayerLists.PlayersList;
import Server.Game.View.GameTUI;

import java.util.ArrayList;
import java.util.Scanner;

public class GameController {
    // FIELD VARIABLE(S):
    private Game game;
    private GameTUI gameTUI;

    // CONSTRUCTOR(S):
    public GameController(GameTUI gameTUI) {
        this.gameTUI = gameTUI;
        PlayersList.getInstance(); // instantiates singleton
        ForfeitedList.getInstance(); // instantiates singleton
    }

    public GameTUI getGameTUI() {
        return gameTUI;
    }

    public Game getGame() {
        return this.game;
    }

    // METHOD(S):
    public void createGame() {
        createListOfPlayers();
        this.game = new Game(PlayersList.getInstance().getList(), GameType.NORMAL);
    }

    public void createListOfPlayers(){
        gameTUI.messageWarning("Please enter the name of each player and press enter afterwards,\n" +
                "once finished, press x and enter to confirm the Player List and choose a Gamemode.");
        boolean enteringNames = true;
        int counter = 1;
        while(enteringNames) {
            Scanner scanner = new Scanner(System.in);
            String playerName = scanner.nextLine();
            if (playerName == null || playerName.isEmpty() || playerName.equals("\n")) {
                gameTUI.message("Enter a player name or type 'x' to stop entering players and begin!");
            } else if (playerName.equals("x")) {
                if (!(PlayersList.getInstance().getList().size() >= 2)) {
                    gameTUI.message("Please make sure to have a minimum of two players.");
                } else {
                    enteringNames = false;
                }
            } else {
                if (PlayersList.getInstance().getList().size() != 10) {
                    Player newPlayer = new Human(playerName);
                    System.out.println(playerName + " was added. " + counter + "/10 players in total.");
                    PlayersList.getInstance().addPlayer(newPlayer);
                    counter++;
                } else {
                    gameTUI.message("You have reached the maximum capacity of players. Type 'x' to begin.");
                }
            }
        }
    }
}
