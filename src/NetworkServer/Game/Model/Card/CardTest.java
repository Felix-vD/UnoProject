package NetworkServer.Game.Model.Card;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CardTest {
    @BeforeEach
    public void setup(){

    }

    @Test
    public void testCardValues(){
        Card testCard = new Card(Color.BLUE, Value.EIGHT);
        Card testCard1 = new Card(Color.RED, Value.REVERSE);
        Card testCard2 = new Card(Color.GREEN, Value.SKIP);
        Card testCard3 = new Card(Color.YELLOW, Value.SIX);
        Card testCard4 = new Card(Color.SPECIAL, Value.WILD_FOUR);
        assertEquals(8, testCard.getFaceValue());
        assertEquals(20, testCard1.getFaceValue());
        assertEquals(20, testCard2.getFaceValue());
        assertEquals(6, testCard3.getFaceValue());
        assertEquals(50, testCard4.getFaceValue());
    }
    @Test
    public void toStringTest(){
        Card testCard = new Card(Color.BLUE, Value.EIGHT);
        Card testCard1 = new Card(Color.RED, Value.REVERSE);
        assertEquals("BLUE EIGHT", testCard.toString());
        assertEquals("RED REVERSE", testCard1.toString());
    }
    @Test
    public void testGetColor(){
        Card testCard = new Card(Color.BLUE, Value.EIGHT);
        Card testCard1 = new Card(Color.RED, Value.REVERSE);
        assertEquals(Color.BLUE, testCard.getColor());
        assertEquals(Color.RED, testCard1.getColor());
    }
    @Test
    public void testGetValue(){
        Card testCard = new Card(Color.BLUE, Value.EIGHT);
        Card testCard1 = new Card(Color.RED, Value.REVERSE);
        assertEquals(Value.EIGHT, testCard.getValue());
        assertEquals(Value.REVERSE, testCard1.getValue());
    }
}