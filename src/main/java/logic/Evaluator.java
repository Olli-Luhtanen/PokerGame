package logic;
import java.util.*;

public final class Evaluator {
    
    private Evaluator() {}

    public static HandType evaluate(List<Deck.Card> hand){
        if(hand.size() != 5){
            throw new IllegalArgumentException("Hand must have 5 cards");
        }

        boolean flush = hand.stream()
            .map(Deck.Card :: suit)
            .distinct()
            .count() == 1;
        
        boolean straight = isStraight(hand);

        Map<Deck.Value, Integer> counts = new EnumMap<>(Deck.Value.class);
        for(Deck.Card card : hand){
            counts.merge(card.rank(), 1, Integer::sum);
        }
        List<Integer> groups = new ArrayList<>(counts.values());
        groups.sort(Comparator.reverseOrder());

        if(straight && flush) 
            return HandType.STRAIGHT_FLUSH;

        if(groups.get(0) == 4) 
            return HandType.FOUR_OF_A_KIND;

        if(groups.get(0) == 3 && groups.get(1) == 2) 
            return HandType.FULL_HOUSE;

        if(flush) 
            return HandType.FLUSH;

        if(straight) 
            return HandType.STRAIGHT;

        if(groups.get(0) == 3) 
            return HandType.THREE_OF_A_KIND;

        if(groups.get(0) == 2 && groups.get(1) == 2) 
            return HandType.TWO_PAIR;

        if(groups.get(0) == 2) 
            return HandType.ONE_PAIR;
        
        return HandType.HIGH_CARD;
    }

    private static boolean isStraight(List<Deck.Card> hand){
        int[] cards = hand.stream()
            .mapToInt(c -> c.rank().ordinal())
            .sorted()
            .toArray();
        
        //Check that there are no pairs
        for(int i = 0; i < cards.length - 1; i++){
            if(cards[i] == cards[i-1]) return false;
        }

        //Normal straights are 4 apart
        if(cards[4]-cards[0] == 4) return true;

        //Ace low exeption, becouse ace is defaulted to high
        return 
            cards[0] == 0 
            && cards[1] == 1 
            && cards[2] == 2 
            && cards[3] == 3 
            && cards[4] == Deck.Value.ACE.ordinal();
    }
}
