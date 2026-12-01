# Pattern 46 · Diameter and Balanced Trees

## 1. Understand the concept — what problem does this pattern solve?
"Longest/best **path anywhere in the tree**". Every such path has a single highest node where it bends. At that node the path is:

```
   best path through node = (best downward arm on the left) + node + (best downward arm on the right)
```
But the **parent** can only extend one arm, so the recursion must **return one arm** while **updating a global answer with both arms**. This "return one, record two" split is the core of the pattern. It covers diameter, univalue paths, zigzag paths, maximum path sum, and longest paths in general trees (keep the top two child arms).

```
            1           arm(4)=1, arm(5)=1 → arm(2)=2
           / \          at 1: left arm 2 + right arm 1 = 3 edges ← diameter
          2   3
         / \
        4   5
```
Balanced-tree checks use the same postorder: return the height and flag imbalance on the way up.

## 2. Understand brute force
For every node, compute the left height and the right height with separate calls (O(n²)). Or, for every pair of nodes, measure the path between them (O(n²)–O(n³)).

## 3. Understand optimisation — why the new approach is better
One postorder: each call returns its arm length (or height, or gain). The global is updated with `left + right` at every node. Every node is processed once → O(n). For general trees, keep the **two largest** child arms.

## Template
```java
int best = 0;
int arm(TreeNode n) {                 // longest downward path from n (in edges or nodes)
    if (n == null) return 0;
    int L = arm(n.left), R = arm(n.right);
    best = Math.max(best, L + R);     // path bending at n
    return 1 + Math.max(L, R);        // only one side can continue upward
}
```

## Interview talk
> "Any path has a top node. I'll compute, for each node, the longest arm going down; the best path that bends here is left arm + right arm, which I record globally, and I return the longer arm plus one to the parent. That's O(n)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 543 Diameter](Easy/E01_DiameterOfBinaryTree.java) | height() at each node O(n²) → return arm, record L+R |
| Easy | [E02 · LC 110 Balanced](Easy/E02_BalancedBinaryTree.java) *(revisited)* | return height + flag as a pair |
| Medium | [M01 · LC 687 Longest Univalue Path](Medium/M01_LongestUnivaluePath.java) | from every node explore equal-value paths → arm only through equal children |
| Medium | [M02 · LC 1372 Longest ZigZag Path](Medium/M02_LongestZigZag.java) | walk from every node in both directions → return (leftArm, rightArm) pair |
| Hard | [H01 · LC 124 Max Path Sum](Hard/H01_MaxPathSum.java) *(revisited)* | gains with negatives dropped; iterative version |
| Hard | [H02 · LC 2246 Longest Path Different Adjacent Chars](Hard/H02_LongestPathDifferentChars.java) | path from every node → top-two arms in a general tree |
