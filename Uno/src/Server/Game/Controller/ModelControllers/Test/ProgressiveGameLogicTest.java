package Server.Game.Controller.ModelControllers.Test;

import Client.Player.Factory.Player;
import Client.Player.Human;
import Server.Game.Controller.ModelControllers.ProgressiveGameLogic;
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

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class ProgressiveGameLogicTest {
    Human testHuman;
    Human testHuman2;
    Human testHuman3;
    ArrayList<Player> testPlayers;
    ProgressiveGameLogic progressiveGameLogic;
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
        progressiveGameLogic = new ProgressiveGameLogic(game, gameTUI, playerTUI, tableController);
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

    @Test
    public void testDrawTwoTimesTwo(){

    }

    @Test
    public void testWildFourTimesTwo(){
        Card c1 = new Card(Color.BLUE, Value.ZERO);
        Card c2 = new Card(Color.BLUE, Value.SEVEN);
        Card c3 = new Card(Color.BLUE, Value.FIVE);
        Card c4 = new Card(Color.YELLOW, Value.EIGHT);
        Card c5 = new Card(Color.YELLOW, Value.FOUR);
        Card c6 = new Card(Color.SPECIAL, Value.WILD_FOUR);
        ArrayList<Card>playerHand2 = new ArrayList<>();
        ArrayList<Card>playerHand3 = new ArrayList<>();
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
        playerHand3.add(c4);
        Player secondPlayer = testPlayers.get(1);
        Player thirdPlayer = testPlayers.get(2);
        secondPlayer.getPlayerHand().setCards(playerHand2);
        thirdPlayer.getPlayerHand().setCards(playerHand3);
        table.setCurrentIndex(1);
        table.getDeck().getPlayingStack().add(new Card(Color.GREEN, Value.FOUR));
        int choice = 1;
        Card cardChoice = secondPlayer.getPlayerHand().getCards().get(1);
        //seven0GameLogic.applyChoiceSeven0(secondPlayer,choice, cardChoice, table.getCurrentIndex());


    }

}