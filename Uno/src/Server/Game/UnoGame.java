package Server.Game;

import Client.Player.Factory.Player;
import Server.Game.Controller.ModelControllers.GameLogic;
import Server.Game.Controller.ModelControllers.TableController;
import Server.Game.Model.Game.Game;
import Server.Game.Model.Table.Table;
import Server.Game.View.GameTUI;
import Server.Game.View.PlayerTUI;

import java.util.ArrayList;

public class UnoGame {

    public static void main(String[] args) {
        GameTUI gameTUI = new GameTUI();
        PlayerTUI playerTUI = new PlayerTUI();
        ArrayList<Player> players = gameTUI.createListOfPlayers();
        Game game = new Game(players);
        game.setup();
        Table table = game.getTable();
        TableController tableController = new TableController(table, playerTUI);
        GameLogic gameLogic = new GameLogic(game, gameTUI, playerTUI, tableController);
        gameLogic.firstTurn();
        playerTUI.message("");
        while (gameLogic.getGame().findWinnerInGame() == null) {
            System.out.println(gameLogic.getGame().getTable().toString());
            gameLogic.giveTurn();
            playerTUI.message("");
        }
    }
}
