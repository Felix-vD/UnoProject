package Server.Game.Controller.ModelControllers.Test;

import Client.Player.Factory.Player;
import Client.Player.Hand;
import Client.Player.Human;
import Server.Game.Controller.ModelControllers.Seven0GameLogic;
import Server.Game.Controller.ModelControllers.TableController;
import Server.Game.Model.Card.Card;
import Server.Game.Model.Card.Color;
import Server.Game.Model.Card.Value;
import Server.Game.Model.Game.Game;
import Server.Game.Model.Game.GameType;
import Server.Game.Model.Table.Table;
import Server.Game.View.GameTUI;
import Server.Game.View.PlayerTUI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import java.io.*;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Seven0GameLogicTest {
    Human testHuman;
    Human testHuman2;
    Human testHuman3;
    ArrayList<Player> testPlayers;
    Seven0GameLogic seven0GameLogic;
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
        game = new Game(testPlayers, GameType.SEVEN_O);
        table = game.getTable();
        // initialize game and table controllers:
        tableController = new TableController(table, playerTUI, gameTUI);
        seven0GameLogic = new Seven0GameLogic(game, gameTUI, playerTUI, tableController);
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
        complexCases.add(Value.SEVEN);
        complexCases.add(Value.ZERO);
        // setting up a player with some useful cards:
        ArrayList<Card> cards = new ArrayList<>();
        Card c1 = new Card(Color.BLUE, Value.ZERO);
        Card c2 = new Card(Color.BLUE, Value.REVERSE);
        Card c3 = new Card(Color.BLUE, Value.SKIP);
        Card c4 = new Card(Color.BLUE, Value.DRAW_TWO);
        Card c5 = new Card(Color.SPECIAL, Value.WILD);
        Card c6 = new Card(Color.SPECIAL, Value.WILD_FOUR);
        Card c7 = new Card(Color.BLUE, Value.SEVEN);
        cards.add(c1);
        cards.add(c2);
        cards.add(c3);
        cards.add(c4);
        cards.add(c5);
        cards.add(c6);
        cards.add(c7);
        firstPlayer = testPlayers.get(0);
        firstPlayer.getPlayerHand().setCards(cards);
    }

    /**
     * This method will test the switchHandsSeven0 method. It will create 2 additional players to the one created in the
     * setup method. One of those players will play a seven and then choose one of the other two players to switch hands
     * with. If the Hands are being switched successfully, the test is passed.
     */
    @Test
    public void testSwitchHandsSeven0() throws FileNotFoundException {

        testPlayers.remove (0);
        Card c1 = new Card(Color.BLUE, Value.ZERO);
        Card c2 = new Card(Color.GREEN, Value.SEVEN);
        Card c3 = new Card(Color.RED, Value.FIVE);
        Card c4 = new Card(Color.YELLOW, Value.EIGHT);
        Card c5 = new Card(Color.YELLOW, Value.FOUR);
        Card c6 = new Card(Color.GREEN, Value.SEVEN);
        ArrayList<Card>playerHand = new ArrayList<>();
        ArrayList<Card>playerHand2 = new ArrayList<>();
        //testHuman Hand
        playerHand.add(c1);
        playerHand.add(c2);
        playerHand.add(c3);
        playerHand.add(c4);
        playerHand.add(c5);
        playerHand.add(c6);
        //testHuman2 Hand
        playerHand2.add(c1);
        playerHand2.add(c2);
        playerHand2.add(c3);
        playerHand2.add(c4);
        playerHand2.add(c5);
        playerHand2.add(c5);
        playerHand2.add(c6);
        playerHand2.add(c6);
        testHuman.getPlayerHand().setCards(playerHand);
        testHuman2.getPlayerHand().setCards(playerHand2);
        table.setCurrentIndex(0);
        table.getDeck().getPlayingStack().add(new Card(Color.GREEN, Value.FOUR));
        int choice = 1;
        Card cardChoice = testHuman.getPlayerHand().getCards().get(1);
        seven0GameLogic.applyChoiceSeven0(testHuman,choice, cardChoice, table.getCurrentIndex());
        assertEquals(8, testHuman.getPlayerHand().getCards().size());
        assertEquals(5, testHuman2.getPlayerHand().getCards().size());


    }

    /**
     * This test checks if, once a Card with value Zero is played, all player hands are passed on to the next player in
     * the direction of play(clockwise).
     *
     */
    @Test
    public void testPassOnHands0() {
        Card c1 = new Card(Color.BLUE, Value.ZERO);
        Card c2 = new Card(Color.GREEN, Value.SEVEN);
        Card c3 = new Card(Color.RED, Value.FIVE);
        Card c4 = new Card(Color.YELLOW, Value.EIGHT);
        Card c5 = new Card(Color.YELLOW, Value.FOUR);
        Card c6 = new Card(Color.GREEN, Value.SEVEN);
        ArrayList<Card> playerHand2 = new ArrayList<>();
        ArrayList<Card> playerHand3 = new ArrayList<>();
        //Setting up player hand 2
        playerHand2.add(c1);
        playerHand2.add(c2);
        playerHand2.add(c3);
        playerHand2.add(c4);
        playerHand2.add(c5);
        playerHand2.add(c6);
        //Setting up player hand 3
        playerHand3.add(c1);
        playerHand3.add(c2);
        playerHand3.add(c3);
        playerHand3.add(c4);
        playerHand3.add(c5);
        playerHand3.add(c5);
        playerHand3.add(c6);
        playerHand3.add(c6);
        Player secondPlayer = testPlayers.get(1);
        Player thirdPlayer = testPlayers.get(2);
        secondPlayer.getPlayerHand().setCards(playerHand2);
        thirdPlayer.getPlayerHand().setCards(playerHand3);
        table.setCurrentIndex(1);
        table.getDeck().getPlayingStack().add(new Card(Color.BLUE, Value.FOUR));
        int choice = 0;
        Card cardChoice = secondPlayer.getPlayerHand().getCards().get(0);
        seven0GameLogic.applyChoiceSeven0(secondPlayer, choice, cardChoice, table.getCurrentIndex());
        assertEquals(5, thirdPlayer.getPlayerHand().getCards().size());
        assertEquals(7, secondPlayer.getPlayerHand().getCards().size());
        assertEquals(8,firstPlayer.getPlayerHand().getCards().size());
    }

    /**
     * This test checks that once a Zero is played, all player hands are passed on to the next player in
     * the direction of play (anti-clockwise).
     */
    @Test
    public void testPassOnHands0Reverse() {
        Card c1 = new Card(Color.BLUE, Value.ZERO);
        Card c2 = new Card(Color.GREEN, Value.SEVEN);
        Card c3 = new Card(Color.RED, Value.FIVE);
        Card c4 = new Card(Color.YELLOW, Value.EIGHT);
        Card c5 = new Card(Color.YELLOW, Value.FOUR);
        Card c6 = new Card(Color.GREEN, Value.SEVEN);
        ArrayList<Card> playerHand2 = new ArrayList<>();
        ArrayList<Card> playerHand3 = new ArrayList<>();
        //Setting up player hand 2
        playerHand2.add(c1);
        playerHand2.add(c2);
        playerHand2.add(c3);
        playerHand2.add(c4);
        playerHand2.add(c5);
        playerHand2.add(c6);
        //Setting up player hand 3
        playerHand3.add(c1);
        playerHand3.add(c2);
        playerHand3.add(c3);
        playerHand3.add(c4);
        playerHand3.add(c5);
        playerHand3.add(c5);
        playerHand3.add(c6);
        playerHand3.add(c6);
        Player secondPlayer = testPlayers.get(1);
        Player thirdPlayer = testPlayers.get(2);
        secondPlayer.getPlayerHand().setCards(playerHand2);
        thirdPlayer.getPlayerHand().setCards(playerHand3);
        table.setCurrentIndex(1);
        table.getDeck().getPlayingStack().add(new Card(Color.BLUE, Value.FOUR));
        game.flipDirection();
        int choice = 0;
        Card cardChoice = secondPlayer.getPlayerHand().getCards().get(0);
        seven0GameLogic.applyChoiceSeven0(secondPlayer, choice, cardChoice, table.getCurrentIndex());
        assertEquals(7, thirdPlayer.getPlayerHand().getCards().size());
        assertEquals(8, secondPlayer.getPlayerHand().getCards().size());
        assertEquals(5,firstPlayer.getPlayerHand().getCards().size());
    }

}