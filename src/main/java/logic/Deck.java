package logic;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class Deck {

    public enum Suit {
        HEARTS, DIAMONDS, CLUBS, SPADES
    }
    public enum Value {
        TWO, THREE, FOUR, FIVE, SIX, SEVEN, EIGHT, NINE, TEN, JACK, QUEEN, KING, ACE
    }

    public record Card(Suit suit, Value rank) {
        @Override
        public String toString() {
            return rank + " of " + suit;
        }
    }

    private ArrayList<Card> cardDeck;

    public Deck() {
        cardDeck = new ArrayList<>();
        for (Suit suit : Suit.values()) {
            for (Value rank : Value.values()) {
                cardDeck.add(new Card(suit, rank));
            }
        }
    }

    public void sortDeck() {
        cardDeck.sort(Comparator
            .comparing(Card::suit)
            .thenComparing(Card::rank)
        );
    }
    
    public void shuffleDeck() {
        Collections.shuffle(cardDeck);
    }

    public Card deal(){
        if (cardDeck.isEmpty()) {
            throw new IllegalStateException("Deck is empty");
        }
        return cardDeck.remove(cardDeck.size() - 1);
    }

    @Override 
    public String toString(){
        StringBuilder sb = new StringBuilder();
        for (Card card : this.cardDeck) {
            sb.append(card.toString()).append("\n");
        }
        return sb.toString();
    }
}
