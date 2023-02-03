package Server.Game.Model.Deck;

import Server.Game.Model.Card.Card;
import Server.Game.Model.Card.Color;
import Server.Game.Model.Card.Value;
import Server.Game.View.Contract.StateRepresentation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class Deck implements StateRepresentation {
    private ArrayList<Card> pickingStack;
    private ArrayList<Card> playingStack;

    /**
     * Creates an instance of deck by initializing the parameters:
     * pickingStack, playingStack, currentColor.
     */
    public Deck() {
        pickingStack = new ArrayList<Card>();
        playingStack = new ArrayList<Card>();
    }
    /**
     * A getter for this deck's pickingStack.
     * @return Returns the field variable pickingStack.
     */
    public ArrayList<Card> getPickingStack() {
        return this.pickingStack;
    }

    /**
     * A getter for the deck's playingStack.
     * @return Returns the field variable playingStack.
     */
    public ArrayList<Card> getPlayingStack() {
        return this.playingStack;
    }

    /**
     * This method creates all the cards in the deck (112) in total, abiding by the following information:
     * For each RBGY color, ZERO (1x).
     * For each RBGY color, 1-9 (2x of each).
     * For each RBGY color, SKIP, REVERSE, and DRAW_TWO (2x of each)
     * For SPECIAL, WILD (4x), WILD_FOUR (4x), BLANK (4x)
     */
    public void initialize() { // Might provide error when blank cards are initialized.
        Color[] colors = Color.values();
        Value[] values = Value.values(); // 10th, 11th, 12th index positions are SKIP, REVERSE, DRAW_TWO
        for (Color color: colors) {
            if (!(color.equals(Color.SPECIAL))) {
                getPickingStack().add(new Card(color, values[0]));
                for(int i = 1; i <= 9; i++) { // for values enum.
                    getPickingStack().add(new Card(color, values[i]));
                    getPickingStack().add(new Card(color, values[i]));
                }
                for(int i = 1; i <= 3; i++) {
                    getPickingStack().add(new Card(color, values[i+9]));
                    getPickingStack().add(new Card(color, values[i+9]));
                }
            } else {
                for(int i = 1; i <= 2; i++) {
                    for(int j = 0; j < 4; j++) {
                        getPickingStack().add(new Card(color, values[i+12]));
                    }
                }
            }
        }
    }

    /**
     * When the deck is initialized (after initialize()), then all cards are present
     * in the pickingStack. This method will shuffle all the cards three times.
     * @require ArrayList<Card> pickingStack is initialized (with initialize()).
     * @ensure Cards are shuffled.
     */
    public void shuffle() {
        for(int i = 0; i < 3; i++) {
            Collections.shuffle(getPickingStack());
        }
    }

    /**
     * A method that creates a hand of seven cards for each player.
     * @requires The deck's pickingStack field variable should have been created
     * and shuffled.
     * @return Returns an ArrayList<Card> of size seven, containing random cards.
     */
    public ArrayList<Card> distribute() {
        ArrayList<Card> initialHand = new ArrayList<>();
        Random randomObject = new Random();
        int resultLength = 7;
        while(initialHand.size() != 7) {
            int currentIndex = getPickingStack().size() - 1;
            Card card = getPickingStack().get(currentIndex);
            initialHand.add(card);
            getPickingStack().remove(currentIndex);
        }
        return initialHand;
    }

    /**
     * Due to the orientation of cards in the deck (pickingStack is front-up), the last card in the ArrayList is the
     * top card (most recently added).
     * @requires The playingStack must not be empty for this method to run, must be protected by necessary validation.
     * @return
     */
    public Card getTopCardPlayingStack() { // last added
        try {
            Card topCard = getPlayingStack().get(getPlayingStack().size() - 1); // will it break at this point for an exception?
            return topCard;
        } catch (IndexOutOfBoundsException e) {
            throw new IndexOutOfBoundsException("There are no cards to choose from... The stack is empty");
        }
    }

    /**
     * The method will return the ArrayList<Card> which should be merged to the
     * player's existing hand by the Table. It requires an int to know how many cards
     * to draw from the pickingStack.
     * @param quantity Refers to the number of cards that should be drawn.
     * @return Returns an ArrayList<Card> with the quantity of cards.
     * @ensure pickingCards.size() = pickingCards.size() - quantity
     */
    public ArrayList<Card> draw(int quantity) { // would this method need to have the index as 0? PUT THIS IN THE TABLE CONTROLLER!
        if(quantity > getPickingStack().size()){
            for(Card card : getPlayingStack()){
                if(card.getValue ().equals (Value.WILD_FOUR)){
                    getPickingStack ().add (new Card (Color.SPECIAL, Value.WILD_FOUR));
                } else if (card.getValue ().equals (Value.WILD)) {
                    getPickingStack ().add (new Card(Color.SPECIAL, Value.WILD));
                }else{
                    getPickingStack().add(card);
                }

            }
            shuffle();
        }
        ArrayList<Card> cardList = new ArrayList<>();
        for (int i = 0; i < quantity; i++) {
            Card cardToAdd = getPickingStack().get(getPickingStack().size() - 1);
            getPickingStack().remove(getPickingStack().size() - 1);
            cardList.add(cardToAdd);
        }
        return cardList;
    }

    /**
     * Takes the top card from the pickingStack, and then removes it from this stack.
     * and adds it to the playingStack (to begin the game). Follows the necessary procedure
     * if the card is a special type.
     * @require deck.initialize() has been called.
     * @require deck.distribute() has been called for each of the players. Essentially, this method requires that all distribution is complete.
     * @ensure pickingStack.size() = 1, playingStack.size() = playingStack.size() - 1
     */

    public void setUpPlayingStack() {
        boolean validCard = false;
        ArrayList<Card> cards = new ArrayList<>();
        while (!validCard) {
            cards = draw(1);
            for(Card card: cards) {
                if (card.getValue().equals(Value.WILD_FOUR)) { // invalid starting card, ask about starting with SKIP, REVERSE, DRAW_TWO
                    getPickingStack().add(0, card); // add at the bottom
                    getPlayingStack().remove(card);
                    shuffle();
                } else {
                    validCard = true;
                }
            }
        }
        for (Card card: cards) {
            getPlayingStack().add(card);
        }
    }

    // for preliminary testing purposes.
    public static void main(String[] args) {
        Deck deck = new Deck();
        deck.initialize();
        deck.shuffle();
        for (Card card: deck.getPickingStack()) {
            System.out.println(card.toString());
        }
        System.out.println("Current Size Is: " + deck.getPickingStack().size());
        System.out.println("======");
        for (Card card: deck.distribute()) {
            System.out.println(card.toString());
        }
        System.out.println("New Size Is: " + deck.getPickingStack().size());
        System.out.println("==========\n=========");
        ArrayList<Card> drawn = deck.draw(4);
        System.out.println("New Size is: " + deck.getPickingStack().size());
        System.out.println("Cards Drawn:");
        for (Card card: drawn) {
            System.out.println(card.toString());
        }
        System.out.println("=========================\nTop Card from Picking Stack:");
        System.out.println(deck.getPickingStack().get(deck.getPickingStack().size() - 1));
        System.out.println(deck.getPickingStack().size());


    }
}