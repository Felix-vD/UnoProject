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
        for (Player player1: getGame().getActivePlayers()) {
            if (player1.getName().equals(playerName)) {
                player = player1;
            }
        }
        return player;
    }
    /**
     * This method manages particularly the selection of the game mode and creates a valid
     * game according to the choice.
     */
    public void selectMode(GameType gameType) {
        if(gameType == GameType.NORMAL){
            createGame (GameType.NORMAL);

        } else if (gameType == GameType.PROGRESSIVE) {
            createGame (GameType.PROGRESSIVE);
        }else {
            createGame (GameType.SEVEN_O);
        }
    }

    /**
     * The method creates the game by passing the appropriate arguments to it, regarding the game type and the list of players.
     * @ensures A game is created and can be accessed with the getter.
     */
    public void createGame(GameType gameType) {
        this.game = new Game(PlayersList.getInstance().getList(), gameType);
    }

    /**
     * The method creates the list of players that will be used by invoking the scanner where applicable.
     * @ensures A list of players for the game is initialized and ready for usage.
     */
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

    /**
     * This method is called after the createListOfPlayers() method, before a game is created, to add the CPU players to
     * the game.
     * @ensures The list of active players contains none of a certain number of CPU players.
     */
    public void addCPUPlayers() {
        String output = "";
        int availableSpaces = 10 - PlayersList.getInstance().getList().size();
        switch(availableSpaces) {
            case 0:
                break;
            case 1:
                output += "How many Computer Players would you like to play against? Please type 1 or 0.\n> ";
                break;
            default:
                output += "How many Computer Players would you like to play against? Please add a valid number between 1 and " + availableSpaces + ".\n> ";
        }
        Scanner scanner = new Scanner(System.in);
        boolean validInput = false;
        int value = -1; // to keep it initialized for the while-loop.
        while (!validInput) {
            gameTUI.messageScanner(output);
            String input = scanner.nextLine();
            try {
                value = Integer.parseInt(input);
                if (value == 0) {
                    validInput = true;
                } else if (value >= 1 && value <= availableSpaces) {
                    validInput = true;
                } else {
                    gameTUI.messageWarning("Enter a valid number!");
                }
            } catch (NumberFormatException e) {
                gameTUI.messageWarning("Enter a valid number!");
            }
        }
        if (value != 0) {
            for (int i = 1; i <= value; i++) {
                PlayersList.getInstance().getList().add(new ComputerPlayer("BOT" + i));
            }
            gameTUI.message(value + " computer players were added.");
        }
    }

    /**
     * The method that manages the creation and state of play of the game. Relevant comments are left to describe
     * the processes.
     */
    public void gameStart() {
        // Create Game:
        //selectMode();//Todo: connect GameMode selection to client input/network server switch case
        // Set up relevant variables:
        GameType gameType = getGameType();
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
                ServerMessageManager.getInstance().roundStarted();
                this.networkedGameLogic = new NetworkedGameLogic(game, getGameTUI(), playerTUI, tableController);
                setNetworkedGameLogic(this.networkedGameLogic);
                // Set up the game with the first turn:
                this.networkedGameLogic.firstTurn();
                // Perform game execution until global winner found:
//                while (getGame().getGlobalWinner() == null) {
//                // Turn is over, check for winner:
//                getGame().findWinnerInGame();
//                if (getGame().getRoundWinner() != null) {
//                    ServerMessageManager.getInstance ().roundEnded (getGame ().getRoundWinner ());
//                    game.setup();
//                    this.networkedGameLogic.firstTurn();
//                }
//            }
                break;
            case SEVEN_O:
                gameTUI.message("Starting Seven-0 Uno...");
                ServerMessageManager.getInstance ().roundStarted ();
                this.networkedSeven0GameLogic  = new NetworkedSeven0GameLogic (game, getGameTUI(), playerTUI, tableController);
                // Set up the game with the first turn:
                setNetworkedSeven0GameLogic(this.networkedSeven0GameLogic);
                this.networkedSeven0GameLogic.firstTurnSeven0();
                // Perform game execution until global winner found:
//                while (getGame().getGlobalWinner() == null) {
//                    // Turn is over, check for winner:
//                    getGame().findWinnerInGame();
//                    if (getGame().getRoundWinner() != null) {
//                        ServerMessageManager.getInstance ().roundEnded (getGame ().getRoundWinner ());
//                        game.setup();
//                        networkedSeven0GameLogic.firstTurnSeven0();
//                    }
//                }
                break;
            case PROGRESSIVE:
                gameTUI.message("Starting Progressive Uno...");
                ServerMessageManager.getInstance ().roundStarted ();
                this.networkedProgressiveGameLogic = new NetworkedProgressiveGameLogic (game, getGameTUI(), playerTUI, tableController);
                // Set up the game with the first turn:
                setNetworkedProgressiveGameLogic(this.networkedProgressiveGameLogic);
                this.networkedProgressiveGameLogic.firstTurnProgressive();
                // Perform game execution until global winner found:
//                while (getGame().getGlobalWinner() == null) {
//                    // Turn is over, check for winner:
//                    getGame().findWinnerInGame();
//                    if (getGame().getRoundWinner() != null) {
//                        ServerMessageManager.getInstance ().roundEnded (getGame ().getRoundWinner ());
//                        game.setup();
//                        networkedProgressiveGameLogic.firstTurnProgressive();
//                    }
//                }
                break;
        }
    }
}
