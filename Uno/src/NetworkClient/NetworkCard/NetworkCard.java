package NetworkClient.NetworkCard;

import Server.Game.Model.Card.Card;
import Server.Game.Model.Card.Color;
import Server.Game.Model.Card.Value;

public class NetworkCard {
    // FIELD VARIABLES:

    private NCColor color;
    private NCValue value;

    // CONSTRUCTOR:
    /**
     * The constructor (loaded) that creates an instance of the card.
     * @param color of type String, representing the color of the card.
     * @param value of type String, representing the value of the card.
     */
    public NetworkCard(String color, String value) {
        try {
            this.color = NCColor.valueOf(color);
            this.value = NCValue.valueOf(value);
        } catch (IllegalArgumentException e) {

        }
    }

    // GETTERS:

    /**
     * Returns the color of the card.
     * @return of type NCColor, representing the color.
     */
    public NCColor getColor() {
        return color;
    }

    /**
     * Returns the value of the card.
     * @return of type NCValue, representing the value.
     */
    public NCValue getValue() {
        return value;
    }

    /**
     * This method creates the string that needs to be processed.
     * @return of type String.
     */
    @Override
    public String toString() {
        return getColor().toString() + " " + getValue();
    }

    public static void main(String[] args) {
        NetworkCard nC = new NetworkCard("BLUE", "WILD");
        System.out.println(nC.getColor());
        System.out.println(nC.getValue());
    }
}
