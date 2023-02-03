package LocalGame.Tests;

import LocalGame.Game.Controller.ModelControllers.ProgressiveGameLogic;
import LocalGame.Game.Controller.ModelControllers.TableController;
import LocalGame.Game.Model.Player.ComputerPlayer;
import LocalGame.Game.Model.Player.Factory.Player;
import LocalGame.Game.Model.Player.Human;
import LocalGame.Game.Model.Card.Card;
import LocalGame.Game.Model.Card.Color;
import LocalGame.Game.Model.Card.Value;
import LocalGame.Game.Model.Game.Game;
import LocalGame.Game.Model.Game.GameType;
import LocalGame.Game.Model.Table.Table;
import LocalGame.Game.View.GameTUI;
import LocalGame.Game.View.PlayerTUI;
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
    //ProgressiveGameLogic extends from normal GameLogic, which is why most of the methods used are identical to the methods
    //in GameLogic. For this reason, here we will test only the functionality that is specific to the ProgressiveGameLogic.
    //This includes slightly differing functionality for the WildFour card as well as the Draw Two card.
    //Setting up all relevant components for a three player Game of computer players
    @BeforeEach
    public void setup(){
        // initialize players:
        testPlayers = new ArrayList<>();
        ComputerPlayer computerPlayer = new ComputerPlayer("Bot1");
        ComputerPlayer computerPlayer1 = new ComputerPlayer("Bot2");
        ComputerPlayer computerPlayer2 = new ComputerPlayer("Bot3");
        testPlayers.add(computerPlayer);
        testPlayers.add(computerPlayer1);
        testPlayers.add(computerPlayer2);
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

    /**
     * This method is testing a second wild four card played on a first one will result in the third player picking up 4
     * cards. Because this test would involve Scanner input for human players, we are using computer players at this point.
     * Testing the method for humans with Scanner input will be done manually.
     */
    @Test
    public void testWildFourProgressive(){
        Card c1 = new Card(Color.BLUE, Value.ZERO);
        Card c2 = new Card(Color.BLUE, Value.WILD_FOUR);
        Card c3 = new Card(Color.GREEN, Value.FOUR);
        ArrayList<Card>playerHand = new ArrayList<>();
        ArrayList<Card>playerHand1 = new ArrayList<>();
        ArrayList<Card>playerHand2 = new ArrayList<>();
        playerHand.add(c2);
        playerHand.add(c2);
        playerHand.add(c3);
        playerHand1.add(c2);
        playerHand1.add(c2);
        playerHand1.add(c3);
        playerHand2.add(c3);
        playerHand2.add(c3);
        playerHand2.add(c3);
        testPlayers.get(0).getPlayerHand().setCards(playerHand);
        testPlayers.get(1).getPlayerHand().setCards(playerHand1);
        testPlayers.get(2).getPlayerHand().setCards(playerHand2);
        table.setCurrentIndex(0);
        table.getDeck().getPlayingStack().add(new Card(Color.BLUE, Value.WILD_FOUR));
        int choice = 1;
        Card cardChoice = testPlayers.get(0).getPlayerHand().getCards().get(1);
        progressiveGameLogic.applyChoiceProgressive(testPlayers.get(0), choice, cardChoice, progressiveGameLogic.getCurrentIndex());
        progressiveGameLogic.applyChoiceProgressive(testPlayers.get(1), choice, cardChoice, progressiveGameLogic.getCurrentIndex());
        assertEquals(11, playerHand2.size());
    }

    /**
     * This method is testing if a draw two card can be played on top of another draw two card, forcing the next player
     * to draw 4 cards. Because this test would require scanner input for Human players, we decided to use ComputerPlayers
     * for this simulation. This is sufficient testing to ensure that draw two cards are indeed stacked up until one player
     * can no longer respond with another draw two card. The only difference for Human Players is the Scanner input, deciding
     * if a player who has a draw two wants to play it. This will be tested manually.
     */
    @Test
    public void testDrawTwo(){
        Card c1 = new Card(Color.BLUE, Value.ZERO);
        Card c2 = new Card(Color.BLUE, Value.DRAW_TWO);
        Card c3 = new Card(Color.GREEN, Value.FOUR);
        ArrayList<Card>playerHand = new ArrayList<>();
        ArrayList<Card>playerHand1 = new ArrayList<>();
        ArrayList<Card>playerHand2 = new ArrayList<>();
        playerHand.add(c2);
        playerHand.add(c2);
        playerHand.add(c3);
        playerHand1.add(c2);
        playerHand1.add(c2);
        playerHand1.add(c3);
        playerHand2.add(c3);
        playerHand2.add(c3);
        playerHand2.add(c3);
        testPlayers.get(0).getPlayerHand().setCards(playerHand);
        testPlayers.get(1).getPlayerHand().setCards(playerHand1);
        testPlayers.get(2).getPlayerHand().setCards(playerHand2);
        table.setCurrentIndex(0);
        table.getDeck().getPlayingStack().add(new Card(Color.BLUE, Value.DRAW_TWO));
        int choice = 1;
        Card cardChoice = testPlayers.get(0).getPlayerHand().getCards().get(1);
        progressiveGameLogic.applyChoiceProgressive(testPlayers.get(0), choice, cardChoice, progressiveGameLogic.getCurrentIndex());
        progressiveGameLogic.applyChoiceProgressive(testPlayers.get(1), choice, cardChoice, progressiveGameLogic.getCurrentIndex());
        assertEquals(7, playerHand2.size());
    }

}