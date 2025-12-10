import java.util.ArrayList;

public class Deck {
    private AVLTree deck;
    private ArrayList<Card> discard;
    private int orderCounter;   // changed back to int
    private int deckSize;

    public Deck() {
        deck = new AVLTree();
        discard = new ArrayList<>();
        orderCounter = 0;
        deckSize = 0;
    }

    // Adding card to the deck
    public void addCard(String name, int Attack, int Health) {
        Card card = new Card(name, Attack, Health, ++orderCounter);
        deck.insert(card);
        deckSize++;
    }

    // Removing card from the deck
    public void remove(Card card) {
        deck.delete(card);
        deckSize--;
    }

    // Fixing the insertion order and putting the card back
    public void reinsert(Card card) {
        card.updateOrder(++orderCounter);
        deck.insert(card);
        deckSize++;
    }

    public int getDeckSize() { return deckSize; }

    // This function first updates card's status, then adds the card to discard pile
    public void moveToDiscard(Card card) {
        card.setRevivalProgress(0);
        card.updateHealthAndAttack(0);
        card.setCurHealth(0);
        discard.add(card);
    }

    public int discardSize() { return discard.size(); }

    public int heal(int healPool) {
        if (healPool <= 0 || discard.isEmpty()) return 0;
        int fullRevivedCount = 0;

        // If healPool is more than 0 continue to try finding cards
        while (healPool > 0 && !discard.isEmpty()) {
            int bestIndex = -1;
            int bestMissing = -1;
            // Trying to find a card that requires the most healing among the ones that can be revived
            for (int i = 0; i < discard.size(); i++) {
                Card card = discard.get(i);
                int miss = card.getMissingHealth();
                if (miss <= healPool && miss > bestMissing) {
                    bestMissing = miss;
                    bestIndex = i;
                }
            }
            // If there is a card that can be fully revived
            if (bestIndex != -1) {
                Card card = discard.remove(bestIndex);
                healPool -= bestMissing;
                card.setRevivalProgress(card.getBaseHealth());
                card.fullyRevivalPenalty();
                card.setCurHealth(card.getBaseHealth());
                card.updateHealthAndAttack(card.getBaseHealth());
                reinsert(card);
                fullRevivedCount++;
                continue;
            }

            // If there is no card that can be fully revived, find the one that requires the least healing
            int minIdx = -1, minMissing = Integer.MAX_VALUE;
            for (int i = 0; i < discard.size(); i++) {
                int miss = discard.get(i).getMissingHealth();
                if (miss < minMissing) {
                    minMissing = miss;
                    minIdx = i;
                }
            }
            // If we couldn't find any card, exit
            if (minIdx == -1) break;

            // If we find a card that requires the least healing
            Card p = discard.get(minIdx);
            int add = Math.min(healPool, p.getMissingHealth());
            p.setRevivalProgress(p.getRevivalProgress() + add);
            healPool -= add;
            p.partialRevivalPenalty();
            discard.remove(minIdx);
            discard.add(p);
        }
        return fullRevivedCount;
    }

    public Card[] findPriorityCard(int strangerAttack, int strangerHealth) {
        Card chosen = null;
        int priority = 0;

        // Trying to find a card with first priority conditions
        // If we cannot find a card we keep going according to priority orders
        chosen = deck.findPriority1(strangerAttack, strangerHealth);
        if (chosen != null) priority = 1;
        else {
            chosen = deck.findPriority2(strangerAttack, strangerHealth);
            if (chosen != null) priority = 2;
            else {
                chosen = deck.findPriority3(strangerAttack, strangerHealth);
                if (chosen != null) priority = 3;
                else {
                    chosen = deck.findPriority4();
                    if (chosen != null) priority = 4;
                }
            }
        }

        // If we find a card we are returning this card as an array
        // 0th index is for the card itself and 1st index is for the card we just created to get the priority
        Card[] cardAndPriority = new Card[2];
        cardAndPriority[0] = chosen;
        if (chosen != null) cardAndPriority[1] = new Card("p", 0, 0, priority);
        return cardAndPriority;
    }

    public Card findSteal(int limitAttack, int limitHealth) {
        return deck.findStealCard(limitAttack, limitHealth);
    }
}
