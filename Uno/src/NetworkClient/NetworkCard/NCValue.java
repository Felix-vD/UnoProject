package NetworkClient.NetworkCard;

public enum NCValue {
    ZERO("0"), ONE("1"), TWO("2"), THREE("3"), FOUR("4"), FIVE("5"), SIX("6"), SEVEN("7"), EIGHT("8"), NINE("9"), SKIP("SKIP"),
    REVERSE("REVERSE"), DRAW_TWO("DRAW_2"), WILD("WILD"), WILD_FOUR("WILD_4"); // BLANK is a special card.

    private String value;

    NCValue(String value) {
       this.value = value;
    }

    public String getString() {
        return this.value;
    }

}
