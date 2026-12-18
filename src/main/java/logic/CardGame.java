package logic;
import java.util.*;
    
public class CardGame {
    private static final int HAND_SIZE = 5;

    private Deck deck;
    private final List<Deck.Card> hand = new ArrayList<>();
    private int credit = 100;
    private int bet = 1;
    private boolean hasDrawn;
    private boolean roundInProgress;


    public void startRound(){
        roundInProgress = true;
        if(credit < bet) throw new IllegalStateException("Not enough credit");
        credit -= bet;
        deck = new Deck();
        deck.shuffleDeck();
        hand.clear();
        for(int i = 0; i < HAND_SIZE; i++){
            hand.add(deck.deal());
        }
        hasDrawn = false;
    }

    public void discard(Collection<Integer> indexes){
        if(hasDrawn) throw new IllegalStateException("Already drawn this round");
        for(int i : indexes) hand.set(i, deck.deal());
        hasDrawn = true;
    }

    public int finishRound(){
        HandType type = Evaluator.evaluate(hand);
        int payout = (int) Math.round(type.getScore() * bet);
        credit += payout;
        roundInProgress = false;
        return payout;
    }

    public HandType currentHandType(){ return Evaluator.evaluate(hand); }
    public List<Deck.Card> getHand() {return List.copyOf(hand);}
    public int getCredit() { return credit; }
    public boolean canPlay() {return credit >= bet;}

    public void setBet(int bet) {
        if(roundInProgress) throw new IllegalStateException("Cannot change bet during a round");
        if(bet <= 0) throw new IllegalArgumentException("Bet must be positive");
        this.bet = bet;
    }
    public int getBet() { return bet; }

    public void sortHandByRank() {
        hand.sort(Comparator.comparing(Deck.Card::rank).thenComparing(Deck.Card::suit));
    }
    public void sortHandBySuit() {
        hand.sort(Comparator.comparing(Deck.Card::suit).thenComparing(Deck.Card::rank));
    }

}