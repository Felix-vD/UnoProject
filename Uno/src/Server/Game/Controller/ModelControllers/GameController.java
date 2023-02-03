package Server.Game.Controller.ModelControllers;

import Client.Player.ComputerPlayer;
import Client.Player.Factory.Player;
import Client.Player.Human;
import NetworkServer.ServerMessageManager;
import Server.Game.Model.Card.Card;
import Server.Game.Model.Game.Game;
import Server.Game.Model.Game.GameType;
import Server.Game.Model.PlayerLists.ForfeitedList;
import Server.Game.Model.PlayerLists.PlayersList;
import Server.Game.Model.Table.Table;
import Server.Game.View.GameTUI;
import Server.Game.View.PlayerTUI;

import java.util.Scanner;

public class GameController {
    // FIELD VARIABLE(S):
    private Game game;
    private GameTUI gameTUI;
    private GameType gameType;
    private  NetworkedGameLogic networkedGameLogic;
    private NetworkedSeven0GameLogic networkedSeven0GameLogic;
    private NetworkedProgressiveGameLogic networkedProgressiveGameLogic;


    // CONSTRUCTOR(S):

    /**
     * The constructor for the GameController.
     * @param gameTUI of type <>GameTUI<>.
     */
    public GameController(GameTUI gameTUI) {
        this.gameTUI = gameTUI;
        PlayersList.getInstance(); // instantiates singleton
        ForfeitedList.getInstance(); // instantiates singleton
    }

    //GETTERS

    /**
     * This method returns the gameTUI being used.
     * @return of type <>GameTUI<>, representing the gameTUI.
     */
    public GameTUI getGameTUI() {
        return gameTUI;
    }

    /**
     * The method returns the game (can be null).
     * @return of type <>Game<>, representing the game.
     */
    public Game getGame() {
        if (this.game == null) {
            createGame(GameType.NORMAL);
        }
        return this.game;
    }

    /**
     * Return the GameLogic that the game is occupying.
     * @return of type <>GameLogic<>.
     */
    public NetworkedGameLogic getNetworkedGameLogic() {
        return networkedGameLogic;
    }

    /**
     * This method returns the NetworkedProgressiveGameLogic that is being used in the game.
     * @return of type <>NetworkedProgressiveGameLogic<>
     */
    public NetworkedProgressiveGameLogic getNetworkedProgressiveGameLogic() {
        return networkedProgressiveGameLogic;
    }

    /**
     * This method returns the NetworkedSeven0GameLogic that is being used in the game.
     * @return of type <>NetworkedSeven0GameLogic<>
     */
    public NetworkedSeven0GameLogic getNetworkedSeven0GameLogic() {
        return networkedSeven0GameLogic;
    }

    /**
     * This method returns the GameType of the current game
     * @return
     */
    public GameType getGameType() {
        return gameType;
    }

    // SETTER:

    /**
     * This method sets the GameLogic to be used for the game. Should be done after received from Admin.
     * @param networkedGameLogic of type <>GameLogic<>
     */
    public void setNetworkedGameLogic(NetworkedGameLogic networkedGameLogic) {
        this.networkedGameLogic = networkedGameLogic;
    }

    /**
     * This method sets the GameLogic once the admin has decided.
     * @param networkedProgressiveGameLogic of type <>NetworkedProgressiveGameLogic<>, representing the GameLogic.
     */
    public void setNetworkedProgressiveGameLogic(NetworkedProgressiveGameLogic networkedProgressiveGameLogic) {
        this.networkedProgressiveGameLogic = networkedProgressiveGameLogic;
    }
    /**
     * This method sets the GameLogic once the admin has decided.
     * @param networkedSeven0GameLogic of type <>NetworkedSeven0GameLogic<>, representing the GameLogic.
     */
    public void setNetworkedSeven0GameLogic(NetworkedSeven0GameLogic networkedSeven0GameLogic) {
        this.networkedSeven0GameLogic = networkedSeven0GameLogic;
    }

    /**
     * This method set the GameType according to the choice made by the admin.
     * @param gameType sets the game type
     */
    public void setGameType(GameType gameType) {
        this.gameType = gameType;
    }



    // METHOD(S):

    /**
     * This method gets the Player corresponding to the name.
     * @param playerName of type String, representing the name of the player.
     * @return of type <>Player<>, representing the player.
     */
    public Player findPlayerFromName(String playerName) {
        Player player = null;
        for (Player player1: PlayersList.getInstance ().getList ()) {
            if (player1.getName().equals(playerName)) {
                player = player1;
            }
        }
        return player;
    }

    /**
     * The method creates the game by passing the appropriate arguments to it, regarding the game type and the list of players.
     * @ensures A game is created and can be accessed with the getter.
     */
    public void createGame(GameType gameType) {
        this.game = new Game(PlayersList.getInstance().getList(), gameType);
    }


    /**
     * The method that manages the creation of a game and the corresponding game logic. It also gives the first turn.
     * @precondition a game has to be selected by the client
     * @postcondition a game with the chosen game mode is instantiated
     */
    public void gameStart() {
        // Create Game:
        //selectMode();//Todo: connect GameMode selection to client input/network server switch case
        // Set up relevant variables:
        GameType gameType = getGame().getGameType();
        Game game = getGame();
        Table table = game.getTable();
        PlayerTUI playerTUI = new PlayerTUI();
        // Create TableController:
        TableController tableController = new TableController(table, playerTUI, getGameTUI());
        // Set up the game:
        game.setup();
        switch(gameType) {
            case NORMAL:
                gameTUI.message("Starting Normal Uno...");
                ServerMessageManager.getInstance ().gameStart (getGameType ().toString ());
                ServerMessageManager.getInstance().roundStarted();
                this.networkedGameLogic = new NetworkedGameLogic(game, getGameTUI(), playerTUI, tableController);
                setNetworkedGameLogic(this.networkedGameLogic);
                // Set up the game with the first turn:
                this.networkedGameLogic.firstTurn();
                break;
            case SEVEN_O:
                gameTUI.message("Starting Seven-0 Uno...");
                ServerMessageManager.getInstance ().gameStart (getGameType ().toString ());
                ServerMessageManager.getInstance ().roundStarted ();
                this.networkedSeven0GameLogic  = new NetworkedSeven0GameLogic (game, getGameTUI(), playerTUI, tableController);
                // Set up the game with the first turn:
                setNetworkedSeven0GameLogic(this.networkedSeven0GameLogic);
                setNetworkedGameLogic(this.networkedSeven0GameLogic);
                this.networkedGameLogic.firstTurn();
                break;
            case PROGRESSIVE:
                gameTUI.message("Starting Progressive Uno...");
                ServerMessageManager.getInstance ().gameStart (getGameType ().toString ());
                ServerMessageManager.getInstance ().roundStarted ();
                this.networkedProgressiveGameLogic = new NetworkedProgressiveGameLogic (game, getGameTUI(), playerTUI, tableController);
                // Set up the game with the first turn:
                setNetworkedProgressiveGameLogic(this.networkedProgressiveGameLogic);
                this.networkedProgressiveGameLogic.firstTurnProgressive();
                break;
        }
    }
}
