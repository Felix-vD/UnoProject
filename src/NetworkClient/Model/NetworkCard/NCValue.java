package NetworkClient.Model.NetworkCard;

public enum NCValue {
    ZERO("0", 1), ONE("1", 1), TWO("2", 1), THREE("3", 1), FOUR("4", 1), FIVE("5", 1), SIX("6", 1), SEVEN("7", 1), EIGHT("8", 1), NINE("9", 1), SKIP("SKIP", 2),
    REVERSE("REVERSE", 2), DRAW_TWO("DRAW_2", 2), WILD("WILD", 3), WILD_FOUR("WILD_4", 4); // BLANK is a special card.

    private String protocolValue;
    private int powerIndex;

    /**
     * Private constructor for compatibility with Protocol for Tournament Session.
     * @param protocolValue of type String, representing the protocolValue.
     */
    private NCValue(String protocolValue, int powerIndex) {
       this.protocolValue = protocolValue;
       this.powerIndex = powerIndex;
    }

    /**
     * Returns the protocol value for a NCValue.
     * @return of type String, representing protocol value for comparison.
     */
    public String getProtocolValue() {
        return this.protocolValue;
    }

    public int getPowerIndex() {
        return this.powerIndex;
    }

}
