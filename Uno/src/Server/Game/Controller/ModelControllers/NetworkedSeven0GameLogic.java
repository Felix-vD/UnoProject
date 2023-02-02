package Server.Game.Controller.ModelControllers;

import Client.Player.ComputerPlayer;
import Client.Player.Factory.Player;
import Client.Player.Hand;
import Client.Player.Human;
import NetworkServer.ServerMessageManager;
import Server.Game.Controller.ModelControllers.NetworkedGameLogic;
import Server.Game.Controller.ModelControllers.TableController;
import Server.Game.Model.Card.Card;
import Server.Game.Model.Card.Color;
import Server.Game.Model.Card.Value;
import Server.Game.Model.Game.Game;
import Server.Game.Model.PlayerLists.PlayersList;
import Server.Game.View.GameTUI;
import Server.Game.View.PlayerTUI;

import java.util.ArrayList;
import java.util.Scanner;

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
