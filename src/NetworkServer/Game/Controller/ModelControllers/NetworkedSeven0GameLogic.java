package NetworkServer.Game.Controller.ModelControllers;

import NetworkServer.Game.Model.Game.Game;
import NetworkServer.Game.View.GameTUI;
import NetworkServer.Game.View.PlayerTUI;

public class NetworkedSeven0GameLogic extends NetworkedGameLogic {

    //CONSTRUCTOR/s

    /**
     * Creates an instance of GameLogic.
     *
     * @param game            of type <>Game</>, which represents the class game.
     * @param gameTUI         of type <>GameTUI</>, representing the gameTUI.
     * @param playerTUI       of type<>PlayerTUI</> representing the PlayerTUI
     * @param tableController of type<>TableController</> representing the TableController
     */
    public NetworkedSeven0GameLogic(Game game, GameTUI gameTUI, PlayerTUI playerTUI, TableController tableController) {
        super (game, gameTUI, playerTUI, tableController);
    }

    //METHODS:

}
