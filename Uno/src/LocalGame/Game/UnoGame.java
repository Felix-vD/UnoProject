package LocalGame.Game;

import LocalGame.Game.Controller.ModelControllers.GameController;
import LocalGame.Game.View.GameTUI;

import java.util.concurrent.TimeUnit;

public class UnoGame {

    public static void main(String[] args) {
        System.out.println("Welcome to Uno.");
        GameTUI gameTUI = new GameTUI();
        GameController gameController = new GameController(gameTUI);
        gameController.gameStart();
    }
}
