package LocalGame.Tests;


import LocalGame.Game.Model.Card.Card;
import LocalGame.Game.Model.Deck.Deck;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class DeckTest {

    private Deck testDeck;
    private ArrayList<Card> pickingStack;
    private ArrayList<Card> playingStack;

    @BeforeEach
    public void setup(){
        testDeck = new Deck();
    }

    @Test
    public void deckIsComplete(){
        testDeck.initialize();
        assertEquals(108, testDeck.getPickingStack().size());
    }

    @Test
    public void deckCompleteAfterShuffle(){
        testDeck.initialize();
        testDeck.shuffle();
        assertEquals(108, testDeck.getPickingStack().size());
    }

    @Test
    public void newHandHasSevenCards(){
        testDeck.initialize();
        testDeck.shuffle();

        assertEquals(7, testDeck.distribute().size());


    }

    @Test
    public void canDistributeTenHands(){
        testDeck.initialize();
        testDeck.shuffle();

        assertEquals(7, testDeck.distribute().size());
        assertEquals(7, testDeck.distribute().size());
        assertEquals(7, testDeck.distribute().size());
        assertEquals(7, testDeck.distribute().size());
        assertEquals(7, testDeck.distribute().size());
        assertEquals(7, testDeck.distribute().size());
        assertEquals(7, testDeck.distribute().size());
        assertEquals(7, testDeck.distribute().size());
        assertEquals(7, testDeck.distribute().size());
        assertEquals(7, testDeck.distribute().size());
    }
    @Test
    public void pickingStackSizeDecreasedAfterDistributingHands(){
        testDeck.initialize();
        testDeck.shuffle();

        assertEquals(7, testDeck.distribute().size());
        assertEquals(7, testDeck.distribute().size());
        assertEquals(94, testDeck.getPickingStack().size());
    }

    @Test

    public void pickingStackSizeDecreasedAfterDistributeAndDrawCard(){
        testDeck.initialize();
        testDeck.shuffle();

        assertEquals(7, testDeck.distribute().size());
        assertEquals(7, testDeck.distribute().size());
    }
}