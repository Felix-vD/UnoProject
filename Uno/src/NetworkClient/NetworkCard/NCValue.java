package NetworkClient.NetworkCard;

public enum NCValue {
    ZERO("0"), ONE("1"), TWO("2"), THREE("3"), FOUR("4"), FIVE("5"), SIX("6"), SEVEN("7"), EIGHT("8"), NINE("9"), SKIP("SKIP"),
    REVERSE("REVERSE"), DRAW_TWO("DRAW_2"), WILD("WILD"), WILD_FOUR("WILD_4"); // BLANK is a special card.

    private String protocolValue;

    /**
     * Private constructor for compatibility with Protocol for Tournament Session.
     * @param protocolValue of type String, representing the protocolValue.
     */
    private NCValue(String protocolValue) {
       this.protocolValue = protocolValue;
    }

    /**
     * Returns the protocol value for a NCValue.
     * @return of type String, representing protocol value for comparison.
     */
    public String getProtocolValue() {
        return this.protocolValue;
    }

}
