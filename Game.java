public class Game {
    private Deck deck;
    private int survivorScore, strangerScore;

    public Game() {
        deck = new Deck();
        survivorScore = 0;
        strangerScore = 0;
    }

    public String drawCard(String name, int attack, int health) {
        deck.addCard(name, attack, health);
        return "Added " + name + " to the deck";
    }

    // If there healPool isn't given, initialize it
    public String battle(int strangerAttack, int strangerHealth) {
        return battle(strangerAttack, strangerHealth, 0);
    }

    public String battle(int strangerAttack, int strangerHealth, int healPool) {
        // Find the best option
        Card[] cardAndPriority = deck.findPriorityCard(strangerAttack, strangerHealth);
        Card card = cardAndPriority[0];
        int priority = (cardAndPriority[1] == null) ? 0 : cardAndPriority[1].getOrder();

        // Keep counting the revived count for the output even if there is not a suitable card
        int revivedCount = 0;
        if (card == null) {
            strangerScore += 2;
            revivedCount = deck.heal(healPool);
            return "No cards to play, " + revivedCount + " cards revived";
        }
        // If a card is found, remove it from the deck
        deck.remove(card);
        // Update card's statur
        int newH  = card.getCurHealth() - strangerAttack;
        int newStrangerHealth = strangerHealth - card.getCurAttack();
        if (newH < 0) newH = 0;
        if (newStrangerHealth < 0) newStrangerHealth = 0;
        card.updateHealthAndAttack(newH);

        // Update scores
        if (newH <= 0) strangerScore += 2;
        else if (newH < card.getBaseHealth()) strangerScore += 1;

        if (newStrangerHealth <= 0) survivorScore += 2;
        else if (newStrangerHealth < strangerHealth) survivorScore += 1;

        String status;

        // Check card's status
        if (newH <= 0) {
            deck.moveToDiscard(card);
            status = "the played card is discarded";
        } else {
            deck.reinsert(card);
            status = "the played card returned to deck";
        }
        // Calculate the revived count for output again and update the revived card status
        revivedCount = deck.heal(healPool);
        return "Found with priority " + priority + ", Survivor plays " + card.getName() +
                ", " + status + ", " + revivedCount + " cards revived";
    }

    // Find a card to steal if there is no card return "No card to steal"
    // If a card is stolen remove the card form the deck
    public String steal(int limitAttack, int limitHealth) {
        Card card = deck.findSteal(limitAttack, limitHealth);
        if (card == null) return "No card to steal";
        deck.remove(card);
        return "The Stranger stole the card: " + card.getName();
    }

    public String deckCount() { return "Number of cards in the deck: " + deck.getDeckSize(); }
    public String discardCount() { return "Number of cards in the discard pile: " + deck.discardSize(); }

    public String findWinner() {
        if (survivorScore >= strangerScore)
            return "The Survivor, Score: " + survivorScore;
        return "The Stranger, Score: " + strangerScore;
    }
}