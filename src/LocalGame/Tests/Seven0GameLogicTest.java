package LocalGame.Tests;

import LocalGame.Game.Controller.ModelControllers.Seven0GameLogic;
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


import java.io.FileNotFoundException;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Seven0GameLogicTest {
    Human testHuman1;
    Human testHuman2;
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
    //Seven0GameLogic extends from normal GameLogic, which is why most of the methods used are identical to the methods
    //in GameLogic. For this reason, here we will test only the functionality that is specific to the Seven0GameLogic.
    //This includes added functionality for Seven and Zero. Some functionality requires Scanner input by a Human
    //player. This functionality will be tested manually, here we test for a Game of Two players and a game of CPs.
    // Creating a functional two-player game by setting up all relevant components.
    @BeforeEach
    public void setup(){
        // initialize players:
        testHuman1 = new Human("Human1");
        testHuman2 = new Human("Human2");
        testPlayers = new ArrayList<>();
        testPlayers.add(testHuman1);
        testPlayers.add(testHuman2);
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
     * This method will test the switchHandsSeven0 method. When a Game consists of only 2 players, their hands should be
     * swapped.
     */
    @Test
    public void testSwitchHandsSeven0() throws FileNotFoundException {
        Card c1 = new Card(Color.BLUE, Value.SEVEN);
        Card c2 = new Card(Color.RED, Value.FIVE);
        ArrayList<Card>playerHand1 = new ArrayList<>();
        ArrayList<Card>playerHand2 = new ArrayList<>();
        //Setting up player hand 2
        playerHand1.add(c1);
        playerHand1.add(c1);

        //Setting up player hand 3
        playerHand2.add(c1);
        playerHand2.add(c2);
        playerHand2.add(c2);

        Player firstPlayer = testPlayers.get(0);
        Player secondPlayer = testPlayers.get(1);
        firstPlayer.getPlayerHand().setCards(playerHand1);
        secondPlayer.getPlayerHand().setCards(playerHand2);
        table.setCurrentIndex(0);
        table.getDeck().getPlayingStack().add(new Card(Color.BLUE, Value.FOUR));
        int choice = 1;
        Card cardChoice = firstPlayer.getPlayerHand().getCards().get(0);
        seven0GameLogic.applyChoiceSeven0(firstPlayer,choice, cardChoice, table.getCurrentIndex());
        assertEquals(1, secondPlayer.getPlayerHand().getCards().size());
        assertEquals(3, firstPlayer.getPlayerHand().getCards().size());

    }
    /**
     * This method will test the switchHandsSeven0 specifically it will test if a computer player playing a Seven will
     * choose the player with the least cards to switch Hands with.
     */
    @Test
    public void testSwitchHandsSeven0ThreePlayers() throws FileNotFoundException {
        ComputerPlayer computerPlayer = new ComputerPlayer("Bot1");
        ComputerPlayer computerPlayer1 = new ComputerPlayer("Bot2");
        ComputerPlayer computerPlayer2 = new ComputerPlayer("Bot3");
        testPlayers.remove(1);
        testPlayers.remove(0);
        testPlayers.add(computerPlayer);
        testPlayers.add(computerPlayer1);
        testPlayers.add(computerPlayer2);
        Card c1 = new Card(Color.BLUE, Value.SEVEN);
        Card c2 = new Card(Color.RED, Value.FIVE);
        ArrayList<Card>playerHand1 = new ArrayList<>();
        ArrayList<Card>playerHand2 = new ArrayList<>();
        ArrayList<Card>playerHand3 = new ArrayList<>();
        //Setting up player hand 1
        playerHand1.add(c1);
        playerHand1.add(c1);
        playerHand1.add(c2);
        playerHand1.add(c2);
        //Setting up player hand 2
        playerHand2.add(c1);
        playerHand2.add(c2);

        //Setting up player hand 3
        playerHand3.add(c1);
        playerHand3.add(c2);
        playerHand3.add(c2);
        playerHand3.add(c2);
        playerHand3.add(c1);


        Player firstPlayer = testPlayers.get(0);
        Player secondPlayer = testPlayers.get(1);
        Player thirdPlayer = testPlayers.get(2);
        firstPlayer.getPlayerHand().setCards(playerHand1);
        secondPlayer.getPlayerHand().setCards(playerHand2);
        thirdPlayer.getPlayerHand().setCards(playerHand3);
        table.setCurrentIndex(0);
        table.getDeck().getPlayingStack().add(new Card(Color.BLUE, Value.FOUR));
        int choice = 1;
        Card cardChoice = firstPlayer.getPlayerHand().getCards().get(0);
        seven0GameLogic.applyChoiceSeven0(firstPlayer,choice, cardChoice, table.getCurrentIndex());
        assertEquals(3, secondPlayer.getPlayerHand().getCards().size());
        assertEquals(2, firstPlayer.getPlayerHand().getCards().size());
    }

    /**
     * This test checks if, once a Card with value Zero is played, all player hands are passed on to the next player in
     * the direction of play(clockwise).
     *
     */
    @Test
    public void testPassOnHands0() {
        Human human1 = new Human("RonaldMcDonald");
        testPlayers.add(human1);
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
        Human human1 = new Human("RonaldMcDonald");
        testPlayers.add(human1);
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