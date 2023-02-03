package LocalGame.Tests;

import LocalGame.Game.Model.Game.Game;
import LocalGame.Game.Model.Game.GameType;
import LocalGame.Game.Model.Player.Factory.Player;
import LocalGame.Game.Model.Player.Human;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    @BeforeEach
    public void setup(){
        Human Felix = new Human("Felix");
        Human Philipp = new Human("Philipp");


        ArrayList<Player> activePlayers = new ArrayList<>();
        activePlayers.add(Felix);
        activePlayers.add(Philipp);

        Game testGame = new Game(activePlayers, GameType.NORMAL);
    }

    @Test
    public void getActivePlayersTest(){
        Human Felix = new Human("Felix");
        Human Philipp = new Human("Philipp");

        ArrayList<Player> activePlayers = new ArrayList<>();
        activePlayers.add(Felix);
        activePlayers.add(Philipp);

        Game testGame = new Game(activePlayers, GameType.NORMAL);

        assertEquals(activePlayers.get(0), testGame.getActivePlayers().get(0));
        assertEquals(activePlayers.get(1), testGame.getActivePlayers().get(1));
    }

//    @Test
//    public void getTableTest(){
//        Human Felix = new Human("Felix");
//        Human Philipp = new Human("Philipp");
//
//        ArrayList<Player> activePlayers = new ArrayList<>();
//        activePlayers.add(Felix);
//        activePlayers.add(Philipp);
//
//        Game testGame = new Game(activePlayers);
//
//        assertEquals();
//    }

    @Test
    public void flipDirectionTest(){
        Human Felix = new Human("Felix");
        Human Philipp = new Human("Philipp");

        ArrayList<Player> activePlayers = new ArrayList<>();
        activePlayers.add(Felix);
        activePlayers.add(Philipp);

        Game testGame = new Game(activePlayers, GameType.NORMAL);

        assertTrue(testGame.getDirection());
        testGame.flipDirection();
        assertFalse(testGame.getDirection());
    }

    @Test
    public void setupTestWithTwoPlayers(){
        Human Felix = new Human("Felix");
        Human Philipp = new Human("Philipp");

        ArrayList<Player> activePlayers = new ArrayList<>();
        activePlayers.add(Felix);
        activePlayers.add(Philipp);

        Game testGame = new Game(activePlayers, GameType.NORMAL);
        testGame.setup();
        assertEquals(93, testGame.getTable().getDeck().getPickingStack().size());
        assertEquals(7, Felix.getPlayerHand().getCards().size());
        assertEquals(7, Philipp.getPlayerHand().getCards().size());
        assertEquals(1, testGame.getTable().getDeck().getPlayingStack().size());


    }




}