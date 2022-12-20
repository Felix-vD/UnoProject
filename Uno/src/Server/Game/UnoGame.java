package Server.Game;

import Client.Player.Factory.Player;
import Server.Game.Controller.ModelControllers.GameLogic;
import Server.Game.Model.Game.Game;
import Server.Game.View.GameTUI;

import java.util.ArrayList;

public class UnoGame {

    public static void main(String[] args) {
        GameTUI gameTUI = new GameTUI();
        ArrayList<Player> players = gameTUI.createListOfPlayers();
        Game game = new Game(players);
        game.setup();
        GameLogic gameLogic = new GameLogic(game, gameTUI);
        gameLogic.firstTurn();
        while (gameLogic.getGame().findWinnerInGame() == null) {
            System.out.println(gameLogic.getGame().getTable().toString());
            gameLogic.giveTurn();
        }
    }
}
