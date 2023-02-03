package LocalGame.Tests;

import LocalGame.Game.Model.Table.Table;
import LocalGame.Game.Model.Player.Factory.Player;
import LocalGame.Game.Model.Player.Human;
import LocalGame.Game.Model.Card.Color;
import LocalGame.Game.Model.Deck.Deck;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class TableTest {

    @BeforeEach
    public void setup(){

    }
    @Test
    public void testGetCurrentIndex(){
        Human Felix = new Human("Felix");
        Human Philipp = new Human("Philipp");

        ArrayList<Player> activePlayers = new ArrayList<>();
        activePlayers.add(Felix);
        activePlayers.add(Philipp);

        Table testTable = new Table(activePlayers);
        assertEquals(0, testTable.getCurrentIndex());
        testTable.setCurrentIndex(1);
        assertEquals(1, testTable.getCurrentIndex());
    }
    @Test
    public void testGetDeckSize(){
        Human Felix = new Human("Felix");
        Human Philipp = new Human("Philipp");

        ArrayList<Player> activePlayers = new ArrayList<>();
        activePlayers.add(Felix);
        activePlayers.add(Philipp);

        Table testTable = new Table(activePlayers);
        assertEquals(0, testTable.getDeck().getPickingStack().size());
        testTable.getDeck().initialize();
        assertEquals(108, testTable.getDeck().getPickingStack().size());
    }
    @Test
    public void testGetDeck(){
        Human Felix = new Human("Felix");
        Human Philipp = new Human("Philipp");

        ArrayList<Player> activePlayers = new ArrayList<>();
        activePlayers.add(Felix);
        activePlayers.add(Philipp);

        Table testTable = new Table(activePlayers);
        assertTrue(testTable.getDeck() instanceof Deck);

    }
    @Test
    public void testGetPlayers(){
        Human Felix = new Human("Felix");
        Human Philipp = new Human("Philipp");

        ArrayList<Player> activePlayers = new ArrayList<>();
        activePlayers.add(Felix);
        activePlayers.add(Philipp);

        Table testTable = new Table(activePlayers);
        assertEquals(activePlayers, testTable.getPlayers());
        assertEquals(Felix, testTable.getPlayers().get(0));
        assertEquals(Philipp, testTable.getPlayers().get(1));
    }

    @Test
    public void testSetColorAndGetColor(){
        Human Felix = new Human("Felix");
        Human Philipp = new Human("Philipp");

        ArrayList<Player> activePlayers = new ArrayList<>();
        activePlayers.add(Felix);
        activePlayers.add(Philipp);

        Table testTable = new Table(activePlayers);
        testTable.setCurrentColor(Color.BLUE);
        assertEquals(Color.BLUE, testTable.getCurrentColor());

    }

}