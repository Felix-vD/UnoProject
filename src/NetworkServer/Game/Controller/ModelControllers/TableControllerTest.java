//package NetworkServer.Game.Controller.ModelControllers;
//
//import NetworkServer.Game.Model.Player.ComputerPlayer;
//import NetworkServer.Game.Model.Player.Factory.Player;
//import NetworkServer.Game.Model.Player.Human;
//import NetworkServer.Game.Model.Card.Card;
//import NetworkServer.Game.Model.Card.Color;
//import NetworkServer.Game.Model.Card.Value;
//import NetworkServer.Game.Model.Game.Game;
//import NetworkServer.Game.Model.Game.GameType;
//import NetworkServer.Game.Model.Table.Table;
//import NetworkServer.Game.View.GameTUI;
//import NetworkServer.Game.View.PlayerTUI;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import java.util.ArrayList;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//class TableControllerTest {
//    Human testHuman;
//    Human testHuman2;
//    Human testHuman3;
//    ArrayList<Player> testPlayers;
//    NetworkedGameLogic networkedGameLogic;
//    TableController tableController;
//    Game game;
//    GameTUI gameTUI;
//    PlayerTUI playerTUI;
//    Table table;
//    int initialIndex;
//    boolean initialDirection;
//    ArrayList<Value> complexCases;
//    Player firstPlayer;
//    ArrayList<Card> cards;
//    ComputerPlayer computerPlayer;
//    ArrayList<Card> cardsComp;
//
//    @BeforeEach
//    void setUp() {
//        // initialize players:
//        testHuman = new Human("Felix");
//        testHuman2 = new Human("Umair");
//        testHuman3 = new Human("Test");
//        testPlayers = new ArrayList<>();
//        testPlayers.add(testHuman);
//        testPlayers.add(testHuman2);
//        testPlayers.add(testHuman3);
//        // initialize TUIs
//        gameTUI = new GameTUI();
//        playerTUI = new PlayerTUI();
//        // initialize game and table
//        game = new Game(testPlayers, GameType.NORMAL);
//        table = game.getTable();
//        // initialize game and table controllers:
//        tableController = new TableController(table, playerTUI, gameTUI);
//        networkedGameLogic = new NetworkedGameLogic (game, gameTUI, playerTUI, tableController);
//        // perform game setup
//        game.setup();
//        // set up useful values for comparisons
//        initialIndex = table.getCurrentIndex();
//        initialDirection = game.getDirection();
//        complexCases = new ArrayList<>(); // note, WILD_FOUR will never occur as it is dealt with appropriately in the setup() method.
//        complexCases.add(Value.WILD);
//        complexCases.add(Value.REVERSE);
//        complexCases.add(Value.SKIP);
//        complexCases.add(Value.DRAW_TWO);
//        // setting up a player with some useful cards:
//        cards = new ArrayList<>();
//        Card c1 = new Card(Color.BLUE, Value.ONE);
//        Card c2 = new Card(Color.GREEN, Value.REVERSE);
//        Card c3 = new Card(Color.YELLOW, Value.SKIP);
//        Card c4 = new Card(Color.RED, Value.DRAW_TWO);
//        Card c5 = new Card(Color.SPECIAL, Value.WILD);
//        Card c6 = new Card(Color.SPECIAL, Value.WILD_FOUR);
//        cards.add(c1);
//        cards.add(c2);
//        cards.add(c3);
//        cards.add(c4);
//        cards.add(c5);
//        cards.add(c6);
//        firstPlayer = testPlayers.get(0);
//        firstPlayer.getPlayerHand().setCards(cards);
//        // create computerPlayer
//        computerPlayer = new ComputerPlayer("Windows XP");
//        cardsComp = new ArrayList<>();
//        Card ca1 = new Card(Color.BLUE, Value.ONE);
//        Card ca2 = new Card(Color.GREEN, Value.REVERSE);
//        Card ca3 = new Card(Color.YELLOW, Value.SKIP);
//        Card ca4 = new Card(Color.RED, Value.DRAW_TWO);
//        Card ca5 = new Card(Color.GREEN, Value.ONE);
//        Card ca6 = new Card(Color.YELLOW, Value.NINE);
//        cardsComp.add(ca1);
//        cardsComp.add(ca2);
//        cardsComp.add(ca3);
//        cardsComp.add(ca4);
//        cardsComp.add(ca5);
//        cardsComp.add(ca6);
//        computerPlayer.getPlayerHand().setCards(cardsComp);
//    }
//
//    /**
//     * This method checks whether a card being played is a valid move.
//     * TODO: This method needs to be updated once the Wild_Four logic is updated (cannot be played if user has a card of the same color).
//     */
//    @Test
//    void validMove() {
//        table.getDeck().getPlayingStack().add(new Card(Color.BLUE, Value.THREE));
//        table.setCurrentColor(Color.BLUE);
//        assertTrue(tableController.validMove(cards.get(0)));
//        assertFalse(tableController.validMove(cards.get(1)));
//        assertFalse(tableController.validMove(cards.get(2)));
//        assertFalse(tableController.validMove(cards.get(3)));
//        assertTrue(tableController.validMove(cards.get(4)));
//        assertTrue(tableController.validMove(cards.get(5)));
//    }
//
//    /**
//     * This method checks if the computerPlayer is able to play a move.
//     * TODO: This method needs to be updated once the Wild_Four logic is updated (cannot be played if user has a card of the same color).
//     */
//    @Test
//    void canPlayMove() {
//        table.getDeck().getPlayingStack().add(new Card(Color.BLUE, Value.THREE));
//        table.setCurrentColor(Color.BLUE);
//        assertEquals(0, tableController.canPlayMove(computerPlayer));
//        computerPlayer.getPlayerHand().getCards().remove(0);
//        assertEquals(-1, tableController.canPlayMove(computerPlayer));
//        computerPlayer.getPlayerHand().getCards().add(new Card(Color.SPECIAL, Value.WILD));
//        assertEquals(5, tableController.canPlayMove(computerPlayer));
//    }
//
//    @Test
//    void humanPlayerSelection() {
//    }
//
//    @Test
//    void applyWild() {
//    }
//}