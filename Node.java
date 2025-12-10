public class Node {
    Card card;
    Node left, right;
    int height;

    // Variables for make the algorithm faster
    int maxHealthInSub;
    int minHealthInSub;
    int minAttackInSub;
    int maxAttackInSub;

    public Node(Card card) {
        this.card = card;
        this.height = 1;
        this.maxHealthInSub = card.getCurHealth();
        this.minHealthInSub = card.getCurHealth();
        this.minAttackInSub = card.getCurAttack();
        this.maxAttackInSub = card.getCurAttack();
    }
}
