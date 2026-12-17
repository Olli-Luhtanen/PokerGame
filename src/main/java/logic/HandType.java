package logic;

public enum HandType{
    STRAIGHT_FLUSH(30),
    FOUR_OF_A_KIND(15),
    FULL_HOUSE(10),
    FLUSH(5),
    STRAIGHT(4),
    THREE_OF_A_KIND(3),
    TWO_PAIR(2),
    ONE_PAIR(1),
    HIGH_CARD(0);

    private final int score;

    HandType(int score) {
        this.score = score;
    }

    public int getScore() {
        return score;
    }
}