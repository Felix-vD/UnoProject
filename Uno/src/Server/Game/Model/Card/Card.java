package Server.Game.Model.Card;

import Server.Game.Model.ColorSequences;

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
     * Returns a brief description of the card.
     * @return
     */
    @Override
    public String toString() {
        String output = "";
        String writing = this.getColor() + " " + this.getValue();
        switch(this.getColor()) {
            case BLUE:
               output += ColorSequences.BLUE_BOLD + writing;
               break;
            case RED:
                output += ColorSequences.RED_BOLD + writing;
                break;
            case GREEN:
                output += ColorSequences.GREEN_BOLD + writing;
                break;
            case YELLOW:
                output += ColorSequences.YELLOW_BOLD + writing;
                break;
            case SPECIAL:
                output += ColorSequences.PURPLE_BOLD + writing;
                break;
        }
        return output + "" + ColorSequences.RESET;
    }

    /**
     * Returns the scoring points for this card.
     * Calculating the scores is done as follows:
     * If it is a numbered card, add the value as points.
     * If it is a draw-two, skip, reverse: 20 points per card added to winner
     * If it is wild/wild_four: 50 points per card added to winner.
     * If it is wild swap hands, wild customizable: 40 points per card added to winner.
     * todo: UPDATE THIS METHOD WITH BLANK
     * @return of type int, representing the score of this card.
     */
    public int getFaceValue() {
        switch(this.getValue()) {
            case ONE:
                return 1;
            case TWO:
                return 2;
            case THREE:
                return 3;
            case FOUR:
                return 4;
            case FIVE:
                return 5;
            case SIX:
                return 6;
            case SEVEN:
                return 7;
            case EIGHT:
                return 8;
            case NINE:
                return 9;
            case SKIP:
                return 20;
            case DRAW_TWO:
                return 20;
            case REVERSE:
                return 20;
            case WILD:
                return 50;
            case WILD_FOUR:
                return 50;
            default:
                return 0;
        }
    }

    public static void main(String[] args) {
        Card card = new Card(Color.BLUE, Value.EIGHT);
        System.out.println(card.toString());
    }
}
