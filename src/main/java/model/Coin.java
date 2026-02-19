package model;

public enum Coin {
    TWO_POUND(200),
    ONE_POUND(100),
    FIFTY_PENCE(50),
    TWENTY_PENCE(20),
    TEN_PENCE(10),
    FIVE_PENCE(5),
    ONE_PENCE(1);

    private final int value;

    Coin(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static Coin fromValue(int value) {
        for (Coin coin : Coin.values()) {
            if (coin.getValue() == value) {
                return coin;
            }
        }
        return null;
    }
}
