package Server.Game;

import Client.Player.Factory.Player;
import Server.Game.Controller.ModelControllers.GameController;
import Server.Game.Controller.ModelControllers.GameLogic;
import Server.Game.Controller.ModelControllers.TableController;
import Server.Game.Model.Game.Game;
import Server.Game.Model.Game.GameType;
import Server.Game.Model.Table.Table;
import Server.Game.View.GameTUI;
import Server.Game.View.PlayerTUI;

import java.util.ArrayList;

public class UnoGame {

    public static void main(String[] args) {
        GameTUI gameTUI = new GameTUI();
        GameController gameController = new GameController(gameTUI);
        gameController.gameStart();


//        GameTUI gameTUI = new GameTUI();
//        PlayerTUI playerTUI = new PlayerTUI();
//        GameController gameController = new GameController(gameTUI);
//        gameController.createGame(GameType.NORMAL);
//        Game game = gameController.getGame();
//        game.setup();
//        Table table = game.getTable();
//        TableController tableController = new TableController(table, playerTUI, gameTUI);
//        GameLogic gameLogic = new GameLogic(game, gameTUI, playerTUI, tableController);
//        gameLogic.firstTurn();
//        while (gameLogic.getGame().findWinnerInGame() == null) {
//            gameLogic.giveTurn();
//        }
    }
}
