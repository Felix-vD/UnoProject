package NetworkServer.Game.Controller.ModelControllers;

import NetworkServer.Game.Model.Player.Factory.Player;
import NetworkServer.Game.Model.Player.Human;
import NetworkServer.Game.Model.Card.Card;
import NetworkServer.Game.Model.Card.Color;
import NetworkServer.Game.Model.Card.Value;
import NetworkServer.Game.Model.Game.Game;
import NetworkServer.Game.Model.Game.GameType;
import NetworkServer.Game.Model.Table.Table;
import NetworkServer.Game.View.GameTUI;
import NetworkServer.Game.View.PlayerTUI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class GameLogicTest {
    Human testHuman;
    Human testHuman2;
    Human testHuman3;
    ArrayList <Player> testPlayers;
    NetworkedGameLogic networkedGameLogic;
    TableController tableController;
    Game game;
    GameTUI gameTUI;
    PlayerTUI playerTUI;
    Table table;
    int initialIndex;
    boolean initialDirection;
    ArrayList<Value> complexCases;
    Player firstPlayer;

    // Creating a functional two-player game by setting up all relevant components.
    @BeforeEach
    public void setup(){
        // initialize players:
        testHuman = new Human("Felix");
        testHuman2 = new Human("Umair");
        testHuman3 = new Human("Test");
        testPlayers = new ArrayList<>();
        testPlayers.add(testHuman);
        testPlayers.add(testHuman2);
        testPlayers.add(testHuman3);
        // initialize TUIs
        gameTUI = new GameTUI();
        playerTUI = new PlayerTUI();
        // initialize game and table
        game = new Game(testPlayers, GameType.NORMAL);
        table = game.getTable();
        // initialize game and table controllers:
        tableController = new TableController(table, playerTUI, gameTUI);
        networkedGameLogic = new NetworkedGameLogic (game, gameTUI, playerTUI, tableController);
        // perform game setup
        game.setup();
        // set up useful values for comparisons
        initialIndex = table.getCurrentIndex();
        initialDirection = game.getDirection();
        complexCases = new ArrayList<>(); // note, WILD_FOUR will never occur as it is dealt with appropriately in the setup() method.
        complexCases.add(Value.WILD);
        complexCases.add(Value.REVERSE);
        complexCases.add(Value.SKIP);
        complexCases.add(Value.DRAW_TWO);
        // setting up a player with some useful cards:
        ArrayList<Card> cards = new ArrayList<>();
        Card c1 = new Card(Color.BLUE, Value.ONE);
        Card c2 = new Card(Color.BLUE, Value.REVERSE);
        Card c3 = new Card(Color.BLUE, Value.SKIP);
        Card c4 = new Card(Color.BLUE, Value.DRAW_TWO);
        Card c5 = new Card(Color.SPECIAL, Value.WILD);
        Card c6 = new Card(Color.SPECIAL, Value.WILD_FOUR);
        cards.add(c1);
        cards.add(c2);
        cards.add(c3);
        cards.add(c4);
        cards.add(c5);
        cards.add(c6);
        firstPlayer = testPlayers.get(0);
        firstPlayer.getPlayerHand().setCards(cards);
    }

    /**
     * This method checks that a player who picks up a card actually picks it up.
     * TODO: This method requires update after gameLogic is updated with picking a card, and possibly playing the card if it is playable.
     */
    @Test
    public void pickNotPlay() {
        assertEquals(6, firstPlayer.getPlayerHand().getCards().size());
        networkedGameLogic.pickNotPlay(firstPlayer);
        assertEquals(7, firstPlayer.getPlayerHand().getCards().size());
    }

    /**
     * This method tests the applyChoice() method when a player places a regular card (no special properties).
     * It tests the following:
     * The card is added to the deck
     * The player's hand size decreases by 1
     * The currentIndex moves to the next player
     * The current color matches the color of the card that was added.
     * TODO: BECAUSE OF THE NATURE OF THE SETUP METHOD
     */
    @Test
    public void testApplyRegularCard() {
        table.setCurrentIndex(0);
        table.getDeck().getPlayingStack().add(new Card(Color.BLUE, Value.THREE));
        int choice = 0;
        Card cardChoice = firstPlayer.getPlayerHand().getCards().get(choice);
        networkedGameLogic.applyChoice(firstPlayer, cardChoice);
        assertEquals(table.getDeck().getTopCardPlayingStack(), cardChoice);
        assertEquals(5, firstPlayer.getPlayerHand().getCards().size());
        assertEquals(1, table.getCurrentIndex());
        assertEquals(cardChoice.getColor(), table.getCurrentColor());
    }

    /**
     * This method tests the applyChoice() method when a player places a reverse card.
     * It tests the following:
     * The card is added to the deck
     * The player's hand size decreases by 1
     * The currentIndex moves to the next appropriate player (starts at 0, should move to 2).
     * The current color matches the color of the card that was added.
     * The direction of the game is set to false.
     */
    @Test
    public void testApplyReverse() {
        table.setCurrentIndex(0);
        table.getDeck().getPlayingStack().add(new Card(Color.BLUE, Value.THREE));
        int choice = 1;
        Card cardChoice = firstPlayer.getPlayerHand().getCards().get(choice);
        networkedGameLogic.applyChoice(firstPlayer, cardChoice);
        assertEquals(table.getDeck().getTopCardPlayingStack(), cardChoice);
        assertEquals(5, firstPlayer.getPlayerHand().getCards().size());
        assertEquals(2, table.getCurrentIndex());
        assertEquals(cardChoice.getColor(), table.getCurrentColor());
        assertFalse(game.getDirection());
    }

    /**
     * This method tests the applyChoice() method when a player places a skip card.
     * It tests the following:
     * The card is added to the deck
     * The player's hand size decreases by 1
     * The currentIndex moves to the next appropriate player (starts at 0, should move to 2).
     * The current color matches the color of the card that was added.
     */
    @Test
    public void testApplySkip() {
        table.setCurrentIndex(0);
        table.getDeck().getPlayingStack().add(new Card(Color.BLUE, Value.THREE));
        int choice = 2;
        Card cardChoice = firstPlayer.getPlayerHand().getCards().get(choice);
        networkedGameLogic.applyChoice(firstPlayer, cardChoice);
        assertEquals(table.getDeck().getTopCardPlayingStack(), cardChoice);
        assertEquals(5, firstPlayer.getPlayerHand().getCards().size());
        assertEquals(2, table.getCurrentIndex());
        assertEquals(cardChoice.getColor(), table.getCurrentColor());
    }

    /**
     * This method tests the applyChoice() method when a player places a draw_two card.
     * It tests the following:
     * The card is added to the deck
     * The player's hand size decreases by 1
     * The currentIndex moves to the next appropriate player (starts at 0, should move to 2 as player at 1 is skipped).
     * The current color matches the color of the card that was added.
     * The player at index position 1 had 7 cards, should have 9 now.
     */
    @Test
    public void testApplyDrawTwo() {
        table.setCurrentIndex(0);
        table.getDeck().getPlayingStack().add(new Card(Color.BLUE, Value.THREE));
//        int previousSize = table.getPlayers().get(1).getPlayerHand().getCards().size();
        int choice = 3;
        Card cardChoice = firstPlayer.getPlayerHand().getCards().get(choice);
        networkedGameLogic.applyChoice(firstPlayer, cardChoice);
        assertEquals(table.getDeck().getTopCardPlayingStack(), cardChoice);
        assertEquals(5, firstPlayer.getPlayerHand().getCards().size());
        assertEquals(2, table.getCurrentIndex());
        assertEquals(cardChoice.getColor(), table.getCurrentColor());
        assertEquals(9, table.getPlayers().get(1).getPlayerHand().getCards().size());
    }

    /**
     * This method tests the applyChoice() method when a player places a wild card.
     * It tests the following:
     * The card is added to the deck
     * The player's hand size decreases by 1
     * The currentIndex moves to the next appropriate player (starts at 0, should move to 1).
     * The current color matches the color of the card that was selected.
     * TODO: AS JUNIT CANNOT USE SCANNERS, PERHAPS TEST WHETHER OR NOT THE GAME RESPONDS TO THE SETTER, OR MODIFY THE METHODS TO ALLOW FOR TESTING.
     */
    @Test
    public void testApplyWild() {

    }

    /**
     * This method tests the applyChoice() method when a player places a wild_four card.
     * It tests the following:
     * The card is added to the deck
     * The player's hand size decreases by 1
     * The currentIndex moves to the next appropriate player (starts at 0, should move to 2 as player at 1 is skipped (due to picking 4 cards)).
     * The current color matches the color of the card that was selected.
     * The player at one should have a hand size 4 greater than previous.
     * TODO: AS JUNIT CANNOT USE SCANNERS, PERHAPS TEST WHETHER OR NOT THE GAME RESPONDS TO THE SETTER, OR MODIFY THE METHODS TO ALLOW FOR TESTING.
     */
    @Test
    public void testApplyWildFour() {

    }

    /**
     * This method will test the execution of the firstTurn method (that initializes the game based on certain unique cases) when a regular card is played.
     * A regular card is one with no special properties. It should simply move the index to the next player.
     */
    @Test
    public void testFirstTurnRegular() {
        table.getDeck().getPlayingStack().add(new Card(Color.BLUE, Value.ONE));
        Value topCardValue = table.getDeck().getTopCardPlayingStack().getValue();
        assertEquals(Value.ONE, topCardValue);
        networkedGameLogic.firstTurn();
        assertEquals(1, table.getCurrentIndex());
    }

    /**
     * This method will test the execution of the firstTurn method (that initializes the game based on certain unique cases) when a reverse card is played.
     * A reverse card should change the direction of the game from true to false, and should make the dealer (index position 0 in the list of players) have the currentIndex.
     */
    @Test
    public void testFirstTurnReverse() {
        table.getDeck().getPlayingStack().add(new Card(Color.BLUE, Value.REVERSE));
        Value topCardValue = table.getDeck().getTopCardPlayingStack().getValue();
        assertEquals(Value.REVERSE, topCardValue);
        networkedGameLogic.firstTurn();
        assertFalse(game.getDirection());
        assertEquals(0, table.getCurrentIndex());
    }

    /**
     * This method will test the execution of the firstTurn method (that initializes the game based on certain unique cases) when a skip card is played.
     * A skip card should skip the player at index position 1 (to the left of the dealer), so it should be with the player at index 2.
     */
    @Test
    public void testFirstTurnSkip() {
        table.getDeck().getPlayingStack().add(new Card(Color.BLUE, Value.SKIP));
        Value topCardValue = table.getDeck().getTopCardPlayingStack().getValue();
        assertEquals(Value.SKIP, topCardValue);
        networkedGameLogic.firstTurn();
        assertEquals(2, table.getCurrentIndex());
    }

    /**
     * This method will test the execution of the firstTurn method (that initializes the game based on certain unique cases) when a draw_two card is played.
     * A draw_two card should skip the player at index position 1 as they are forced to pick up two cards. Hence, play resumes at the player at index position 2.
     */
    @Test
    public void testFirstTurnDrawTwo() {

    }

    /**
     * This method will test the execution of the firstTurn method (that initializes the game based on certain unique cases) when a wild card is played.
     * A wild card requires the display of a menu, but the first turn method's implementation should check that the current index position (property of Table) is with the player to the left of the dealer.
     */
    @Test
    public void testFirstTurnWild() {

    }

    @Test
    public void testFirstTurn() { // W R S D
//        table.getDeck().getPlayingStack().add(new Card(Color.BLUE, Value.REVERSE));
        Value topCardValue = table.getDeck().getTopCardPlayingStack().getValue();
//        assertEquals(Value.REVERSE, topCardValue);
        networkedGameLogic.firstTurn();
        int index = table.getCurrentIndex();
        if (!complexCases.contains(topCardValue)) {
            assertEquals(initialIndex + 1, index); // in our version, the person to the left of the dealer is +1 index away.
            System.out.println("@testFirstTurn(): Tested Regular Card");
        } else {
            if (topCardValue.equals(complexCases.get(0))) {
                assertEquals(initialIndex + 1, index);
                System.out.println("@testFirstTurn(): Tested Wild Card");
            } else if (topCardValue.equals(complexCases.get(1))) {
                assertFalse(game.getDirection());
                assertEquals(0, index);
                System.out.println("@testFirstTurn(): Tested Reverse Card");
            } else if (topCardValue.equals(complexCases.get(2))) {
                assertEquals(2, table.getCurrentIndex());
                System.out.println("@testFirstTurn(): Tested Skip Card");
            } else if (topCardValue.equals(complexCases.get(3))) {
                assertEquals(2, index);
                System.out.println("@testFirstTurn(): Tested Draw_Two Card");
            }
        }
    }

    /**
     * This test attempts to see how the cyclePlayers() method works at regular cases (middle) and edge-cases.
     * The direction for this test is clockwise.
     */
    @Test
    public void cyclePlayersClockwiseTest() {
        table.setCurrentIndex(1);
        assertEquals(1, table.getCurrentIndex());
        networkedGameLogic.cyclePlayers();
        assertEquals(2, table.getCurrentIndex());
        networkedGameLogic.cyclePlayers();
        assertEquals(0, table.getCurrentIndex());
    }

    /**
     * This test attempts to see how the cyclePlayers() method works at regular cases (middle) and edge-cases.
     * The direction for this test is counter-clockwise.
     */
    @Test
    public void cyclePlayersCounterClockwiseTest() {
        table.setCurrentIndex(1);
        assertTrue(game.getDirection());
        game.flipDirection(); // by default, game starts on true (clockwise), so flip-method should make it false.
        assertFalse(game.getDirection());
        networkedGameLogic.cyclePlayers();
        assertEquals(0, table.getCurrentIndex());
        networkedGameLogic.cyclePlayers();
        assertEquals(2, table.getCurrentIndex());
    }
}