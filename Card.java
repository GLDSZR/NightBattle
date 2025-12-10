public class Card {
    private String name;
    private int initAttack, baseAttack, curAttack;
    private int initHealth, baseHealth, curHealth;
    private int insertionOrder;

    // For type-2
    private int revivalProgress;

    public Card(String name, int attack, int health, int order) {
        this.name = name;
        this.initAttack = this.baseAttack = this.curAttack = attack;
        this.initHealth = this.baseHealth = this.curHealth = health;
        this.insertionOrder = order;
        this.revivalProgress = 0;
    }

    // Getters
    public String getName() { return name; }
    public int getCurAttack() { return curAttack; }
    public int getCurHealth() { return curHealth; }
    public int getBaseHealth() { return baseHealth; }
    public int getOrder() { return insertionOrder; }

    // Methods to update variables
    // I used Math.max() and Math.min() functions to ensure we don't excess the borders.

    public void updateOrder(int newOrder) { this.insertionOrder = newOrder; }

    public void updateHealthAndAttack(int newHealth) {
        this.curHealth = Math.max(0, Math.min(newHealth, baseHealth));
        this.curAttack = Math.max(1, (int) Math.floor((double) baseAttack * curHealth / baseHealth));
    }

    public void setBaseAttack(int newBaseAttack) {
        this.baseAttack = Math.max(1, newBaseAttack);
    }

    public void setCurHealth(int newHealth) {
        this.curHealth = Math.max(0, Math.min(newHealth, baseHealth));
    }

    // Type-2 methods
    public int getRevivalProgress() { return revivalProgress; }
    public void setRevivalProgress(int value) { this.revivalProgress = value; }
    public int getMissingHealth() { return baseHealth - revivalProgress; }

    public void fullyRevivalPenalty() {
        setBaseAttack((int)Math.floor(this.baseAttack * 0.90));
    }
    public void partialRevivalPenalty() {
        setBaseAttack((int)Math.floor(this.baseAttack * 0.95));
    }
}
