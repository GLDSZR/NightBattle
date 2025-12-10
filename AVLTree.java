public class AVLTree {
    private Node root;

    public AVLTree() {
        this.root = null;
    }

    private int height(Node node){
        if (node == null) return 0;
        else return node.height;
    }

    // To find the max/min health and attack variables in a subtree to get a faster algorithm
    private void updateHelperVariables(Node node){
        if(node==null) return;
        node.height = Math.max(height(node.left), height(node.right)) + 1;

        int maxH = node.card.getCurHealth();
        int minH = node.card.getCurHealth();
        int minA = node.card.getCurAttack();
        int maxA = node.card.getCurAttack();

        if(node.left != null){
            maxH = Math.max(maxH, node.left.maxHealthInSub);
            minH = Math.min(minH, node.left.minHealthInSub);
            minA = Math.min(minA, node.left.minAttackInSub);
            maxA = Math.max(maxA, node.left.maxAttackInSub);
        }
        if(node.right != null){
            maxH = Math.max(maxH, node.right.maxHealthInSub);
            minH = Math.min(minH, node.right.minHealthInSub);
            minA = Math.min(minA, node.right.minAttackInSub);
            maxA = Math.max(maxA, node.right.maxAttackInSub);
        }

        node.maxHealthInSub = maxH;
        node.minHealthInSub = minH;
        node.minAttackInSub = minA;
        node.maxAttackInSub = maxA;
    }

    //Getting height difference to update tree
    private int diff (Node node){
        if(node == null) return 0;
        else return height(node.left) - height(node.right);
    }

    // To do right rotation
    private Node rightRotate(Node y){
        Node x = y.left;
        Node T2 = x.right;
        x.right = y;
        y.left = T2;
        updateHelperVariables(y);
        updateHelperVariables(x);
        return x;
    }

    // To do left rotation
    private Node leftRotate(Node x){
        Node y = x.right;
        Node T2 = y.left;
        y.left = x;
        x.right = T2;
        updateHelperVariables(x);
        updateHelperVariables(y);
        return y;
    }

    // To compare attack health and insertion order variables
    private int compare(Card c1, Card c2){
        // I built an augmented tree, and I wanted my algorithm to first compare attack values then health values lastly insertion order numbers.
        if(c1.getCurAttack() != c2.getCurAttack()) return c1.getCurAttack() - c2.getCurAttack();
        if(c1.getCurHealth() != c2.getCurHealth()) return c1.getCurHealth() - c2.getCurHealth();
        return c1.getOrder()-c2.getOrder();
    }

    private Node insertHelper(Node node, Card card){
        // Putting the cards with lower values to left
        // Putting the cards with higher values to right
        // Doing this recursively to find the right node
        if (node == null) return new Node(card);
        if (compare(card, node.card) < 0){
            node.left = insertHelper(node.left, card);
        } else {node.right = insertHelper(node.right, card);}

        updateHelperVariables(node);

        // This part is to rotate the subtrees to maintain a balanced AVL Tree structure
        // We don't want a height difference more than 1 layer
        int heightDiff = diff(node);
        if(heightDiff > 1 && compare(card, node.left.card) < 0) return rightRotate(node);
        if(heightDiff < -1 && compare(card, node.right.card) > 0) return leftRotate(node);
        if(heightDiff > 1 && compare(card, node.left.card) > 0){
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }
        if(heightDiff < -1 && compare(card, node.right.card) < 0){
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }
        return node;
    }

    public void insert(Card card){
        root = insertHelper(root, card);
    }

    // We are constantly going left to get the node with minimum value
    private Node minNode(Node node){
        while(node.left != null){
            node = node.left;
        }
        return node;
    }

    private Node deleteHelper(Node node, Card card){
        // This method has a similar approach with insertHelper
        // Finding the card (recursively)
        // Updating the tree
        if (node == null) return null;

        if(compare(card, node.card) < 0) {
            node.left = deleteHelper(node.left, card);
        }
        else if (compare(card, node.card) > 0) {
            node.right = deleteHelper(node.right, card);
        } else{
            if(node.left == null || node.right == null) {
                if (node.left != null) {
                    node = node.left;
                } else {
                    node = node.right;
                }
            }
            else{
                Node tmp = minNode(node.right);
                node.card = tmp.card;
                node.right = deleteHelper(node.right, tmp.card);
            }
        }
        if (node == null) return null;
        updateHelperVariables(node);
        int heightDiff = diff(node);
        if(heightDiff > 1 && diff(node.left)>=0) return rightRotate(node);
        if(heightDiff > 1 && diff(node.left)<0){
            node.left=leftRotate(node.left);
            return rightRotate(node); }
        if(heightDiff < -1 && diff(node.right)<=0) return leftRotate(node);
        if(heightDiff < -1 && diff(node.right)>0){
            node.right=rightRotate(node.right);
            return leftRotate(node); }
        return node;
    }

    public void delete(Card card){
        root = deleteHelper(root, card);
    }

    // Priority-1: Find the card with smallest attack and health that we can both survive and kill
    // Condition: attack >= strangerHealth && health > strangerAttack
    private Card priority1(Node node, int strangerAttack, int strangerHealth, Card best){
        if(node == null) return best;

        // There isn't any suitable card option
        if(node.maxHealthInSub <= strangerAttack) return best;  // No card can survive
        if(node.maxAttackInSub < strangerHealth) return best;   // No card can kill

        // If we find the best possible option, stop searching
        if(best != null) {
            // Even the smallest values in this subtree are larger than best
            if(node.minAttackInSub > best.getCurAttack()) return best;
            // Same attack but starts with higher health
            if(node.minAttackInSub == best.getCurAttack() &&
                    node.minHealthInSub > best.getCurHealth()) return best;
        }

        // Check left subtree (smaller values)
        best = priority1(node.left, strangerAttack, strangerHealth, best);

        // Check current node
        if(node.card.getCurAttack() >= strangerHealth && node.card.getCurHealth() > strangerAttack){
            if(best == null || betterP1P3AndSteal(node.card, best) < 0){
                best = node.card;
            }
        }

        // Check right subtree (larger values)
        best = priority1(node.right, strangerAttack, strangerHealth, best);

        return best;
    }

    public Card findPriority1(int strangerAttack, int strangerHealth){
        return priority1(root, strangerAttack, strangerHealth, null);
    }

    // Priority-2: Find the card with highest attack that cannot win
    // Condition: attack < strangerHealth && health > strangerAttack
    private int betterP2(Card a, Card b){
        if(a.getCurAttack() != b.getCurAttack()) return -(a.getCurAttack() - b.getCurAttack()); // Prefer high attack
        if(a.getCurHealth() != b.getCurHealth()) return a.getCurHealth() - b.getCurHealth();    // Prefer low health
        return a.getOrder() - b.getOrder(); // Prefer low order
    }

    private Card priority2(Node node, int strangerAttack, int strangerHealth, Card best) {
        if (node == null) return best;

        // There isn't any suitable card in this subtree
        if (node.maxHealthInSub <= strangerAttack) return best;  // No card can survive
        if (node.minAttackInSub >= strangerHealth) return best;  // All cards can kill

        // If we already have the best option, exit the code.
        if(best != null) {
            // This subtree's highest attack is less than best
            if(node.maxAttackInSub < best.getCurAttack()) return best;
            // Same attack but this subtree's lowest health is higher than best
            if(node.maxAttackInSub == best.getCurAttack() &&
                    node.minHealthInSub > best.getCurHealth()) return best;
        }

        // Check "right" subtree first for higher attack values
        best = priority2(node.right, strangerAttack, strangerHealth, best);

        // Check current node
        if (node.card.getCurAttack() < strangerHealth && node.card.getCurHealth() > strangerAttack) {
            if (best == null || betterP2(node.card, best) < 0) {
                best = node.card;
            }
        }

        // Check left subtree
        best = priority2(node.left, strangerAttack, strangerHealth, best);

        return best;
    }

    public Card findPriority2(int strangerAttack, int strangerHealth){
        return priority2(root, strangerAttack, strangerHealth, null);
    }

    // Priority-3: Find the card with smallest attack that can win but will die
    // Condition: attack >= strangerHealth && health <= strangerAttack
    private Card priority3(Node node, int strangerAttack, int strangerHealth, Card best){
        if(node == null) return best;

        // There isn't a better card option in this subtree
        if(node.maxAttackInSub < strangerHealth) return best;   // No card can kill
        if(node.minHealthInSub > strangerAttack) return best;   // No card will die (we don't want this)

        // If we already have the best possible option, exit
        if(best != null) {
            // Even the smallest attack in this subtree is larger than best
            if(node.minAttackInSub > best.getCurAttack()) return best;
            // Same attack but this subtree's smallest health is higher than best
            if(node.minAttackInSub == best.getCurAttack() &&
                    node.minHealthInSub > best.getCurHealth()) return best;
        }

        // Check left subtree
        best = priority3(node.left, strangerAttack, strangerHealth, best);

        // Check current node
        if(node.card.getCurAttack() >= strangerHealth && node.card.getCurHealth() <= strangerAttack) {
            if (best == null || betterP1P3AndSteal(node.card, best) < 0) {
                best = node.card;
            }
        }

        // Check right subtree
        best = priority3(node.right, strangerAttack, strangerHealth, best);

        return best;
    }

    public Card findPriority3(int strangerAttack, int strangerHealth){
        return priority3(root, strangerAttack, strangerHealth, null);
    }

    // Priority-4: Find the card with highest attack
    public Card findPriority4(){
        if(root == null) return null;
        int maxAttack = root.maxAttackInSub;
        Node current = root;
        Card best = null;

        while(current != null){
            if(current.card.getCurAttack() < maxAttack){
                current = current.right;
            } else if(current.card.getCurAttack() > maxAttack){
                current = current.left;
            } else{
                if (best == null || current.card.getCurHealth() < best.getCurHealth() ||
                        (current.card.getCurHealth() == best.getCurHealth() &&
                                current.card.getOrder() < best.getOrder())){
                    best = current.card;
                }
                current = current.left;
            }
        }
        return best;
    }

    // Stealing Cards
    private Card steal(Node node, int limitAttack, int limitHealth, Card best){
        if (node == null) return best;

        // If there is not any possible option, don't search that tree
        if (node.maxHealthInSub <= limitHealth) return best;
        if (node.maxAttackInSub <= limitAttack) return best;

        // If we already have the best option, exit
        if(best != null) {
            if(node.minAttackInSub > best.getCurAttack()) return best;
            if(node.minAttackInSub == best.getCurAttack() &&
                    node.minHealthInSub > best.getCurHealth()) return best;
        }

        // Left subtree
        best = steal(node.left, limitAttack, limitHealth, best);

        // Current node
        int attack = node.card.getCurAttack();
        int health = node.card.getCurHealth();
        if (attack > limitAttack && health > limitHealth) {
            if (best == null || betterP1P3AndSteal(node.card, best) < 0)
                best = node.card;
        }

        // Right subtree
        best = steal(node.right, limitAttack, limitHealth, best);

        return best;
    }

    public Card findStealCard(int limitAttack, int limitHealth){
        return steal(root, limitAttack, limitHealth, null);
    }

    // Helper method (no changes)
    private int betterP1P3AndSteal(Card a, Card b){
        if(a.getCurAttack() != b.getCurAttack()) return a.getCurAttack() - b.getCurAttack();
        if(a.getCurHealth() != b.getCurHealth()) return a.getCurHealth() - b.getCurHealth();
        return a.getOrder() - b.getOrder();
    }
}
