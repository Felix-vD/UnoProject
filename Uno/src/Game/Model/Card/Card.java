package Game.Model.Card;

public class Card {
    private Value value;
    private Color color;

    /**
     * The constructor (loaded) that creates an instance of the card.
     * @param value of type <>Value</> (enum) representing the value of the card.
     * @param color of type <>Color</> (enum) representing the color of the card.
     */
    public Card(Color color, Value value) {
        this.color = color;
        this.value = value;
    }

    /**
     * A getter for this card's field variable value.
     * @return Returns the field variable value.
     */
    public Value getValue() {
        return this.value;
    }

    /**
     * A getter for this card's field variable color.
     * @return Returns the field variable color.
     */
    public Color getColor() {
        return this.color;
    }

    /**
     * Returns a brief description of the card. (Should it include instructions of where to place?)
     * @return
     */
    @Override
    public String toString() {
        return "" + this.getColor() + " " + this.getValue();
    }

    public static void main(String[] args) {
        Card card = new Card(Color.BLUE, Value.EIGHT);
        System.out.println(card.toString());
    }
}
