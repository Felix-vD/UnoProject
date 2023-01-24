package Server.Game.Controller.ModelControllers;

import Client.Player.ComputerPlayer;
import Client.Player.Factory.Player;
import Client.Player.Human;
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
    private  NetworkedGameLogic networkedGameLogic;
    private GameType gameType;
    private Player player;
    private Card card;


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
     * This method returns the gameType that the game uses.
     * @return of type <>GameType<>.
     */
    public GameType getGameType() {
        return this.gameType;
    }

    /**
     * This method returns the current Card
     * @return of type <>Card<>
     */
    public Card getCard() {
        return card;
    }

    /**
     * This method returns the current Player
     * @return of type<>player<>
     */
    public Player getPlayer() {
        return player;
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
     * This method sets the GameType (after receiving from admin).
     * @param gameType of type <>GameType<>
     */
    public void setGameType(GameType gameType) {
        this.gameType = gameType;
    }

    /**
     * This method sets the current card to parameter Card
     * @param card that card field will be set to
     */
    public void setCard(Card card) {
        this.card = card;
    }

    /**
     * This method sets the current player to parameter Player
     * @param player that player field will be set to
     */
    public void setPlayer(Player player) {
        this.player = player;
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
    public void selectMode(String gameMode) {
        if(gameMode.equals ("normal")){
            createGame (GameType.NORMAL);
        } else if (gameMode.equals ("progressive")) {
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
        createListOfPlayers();
        addCPUPlayers();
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
        selectMode();
        // Set up relevant variables:
        GameType gameType = getGame().getGameType();
        Game game = getGame();
        Table table = game.getTable();
        PlayerTUI playerTUI = new PlayerTUI();
        // Create TableController:
        TableController tableController = new TableController(table, playerTUI, getGameTUI());
        // Set up the game:
        game.setup();
        // Create appropriate GameLogic depending on Game Type:
        NetworkedGameLogic networkedGameLogic;
        NetworkedProgressiveGameLogic networkedProgressiveGameLogic;
        NetworkedSeven0GameLogic networkedSeven0GameLogic;
        switch(gameType) {
            case NORMAL:
                gameTUI.message("Starting Normal Uno...");
                networkedGameLogic = new NetworkedGameLogic (game, getGameTUI(), playerTUI, tableController);
                // Set up the game with the first turn:
                networkedGameLogic.firstTurn();
                // Perform game execution until global winner found:
                while (getGame().getGlobalWinner() == null) {
                    networkedGameLogic.applyChoice (getPlayer (), getCard ());
                    setCard (null);
                    setPlayer (null);
                    // Turn is over, check for winner:
                    getGame().findWinnerInGame();
                    if (getGame().getRoundWinner() != null) {
                        String roundWinnerRep = gameTUI.playerRepresentation(getGame().getRoundWinner());
                        gameTUI.message(roundWinnerRep + " has won this round. The next round begins now!");
                        game.setup();
                        this.networkedGameLogic.firstTurn();
                    }
                }
                break;
            case SEVEN_O:
                gameTUI.message("Starting Seven-0 Uno...");
                networkedSeven0GameLogic  = new NetworkedSeven0GameLogic (game, getGameTUI(), playerTUI, tableController);
                // Set up the game with the first turn:
                networkedSeven0GameLogic.firstTurnSeven0();
                // Perform game execution until global winner found:
                while (getGame().getGlobalWinner() == null) {
                    networkedSeven0GameLogic.applyChoiceSeven0 (getPlayer (), getCard ());
                    setPlayer (null);
                    setCard (null);
                    // Turn is over, check for winner:
                    getGame().findWinnerInGame();
                    if (getGame().getRoundWinner() != null) {
                        String roundWinnerRep = gameTUI.playerRepresentation(getGame().getRoundWinner());
                        gameTUI.message(roundWinnerRep + " has won this round. The next round begins now!");
                        game.setup();
                        networkedSeven0GameLogic.firstTurnSeven0();
                    }
                }
                break;
            case PROGRESSIVE:
                gameTUI.message("Starting Progressive Uno...");
                networkedProgressiveGameLogic = new NetworkedProgressiveGameLogic (game, getGameTUI(), playerTUI, tableController);
                // Set up the game with the first turn:
                networkedProgressiveGameLogic.firstTurnProgressive();
                // Perform game execution until global winner found:
                while (getGame().getGlobalWinner() == null) {
                    networkedProgressiveGameLogic.applyChoiceProgressive (getPlayer (), getCard ());
                    setCard (null);
                    setPlayer (null);
                    // Turn is over, check for winner:
                    getGame().findWinnerInGame();
                    if (getGame().getRoundWinner() != null) {
                        String roundWinnerRep = gameTUI.playerRepresentation(getGame().getRoundWinner());
                        gameTUI.message(roundWinnerRep + " has won this round. The next round begins now!");
                        game.setup();
                        networkedProgressiveGameLogic.firstTurnProgressive();
                    }
                }
                break;
        }
        Player winnerGlobal = getGame().getGlobalWinner();
        String gameWinnerRep = gameTUI.playerRepresentation(winnerGlobal);
        gameTUI.messageWarning(gameWinnerRep + " has won the game!");
        System.exit(0);
    }
}
