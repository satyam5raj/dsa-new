# Pattern 82 · Greedy Fundamentals

## 1. Understand the concept — what problem does this pattern solve?
A **greedy** algorithm makes the locally best choice at each step and **never revisits it**. It's correct only when you can show the choice never hurts. The standard proof is an **exchange argument**: take any optimal solution, swap in the greedy choice, and show it's still optimal.

```
Assign Cookies: children greed [1,2,3], cookies [1,1]
smallest cookie → least greedy child it satisfies.
Exchange: if an optimal plan gives a bigger cookie to that child, swapping cookies can't make anyone unhappy.
```
Typical greedy signals:
- "maximum / minimum count" with independent local decisions;
- a sorted order makes the best next choice obvious;
- an invariant you can maintain in one pass (coverable range, balance window, number of change coins).

## 2. Understand brute force
Try all choices: subsets, permutations, or DP over states. That is correct, but exponential or polynomially heavy.

## 3. Understand optimisation — why the new approach is better
One pass (plus maybe a sort): O(n) or O(n log n). The intellectual work is the **proof**. Useful proof shapes:
- **exchange** (swap a choice in an optimal solution);
- **stays ahead** (greedy's partial result is never worse at any step);
- **invariant/range** (track the reachable range or the possible values and keep them exact).

## Template
```java
sort(items by the key that makes the choice obvious);
for (item : items)
    if (taking it now is safe) take it;     // never undo
```

## Interview talk
> "My greedy choice is X. Suppose an optimal solution does something else at this step; I can swap in my choice without making it worse, so there's an optimal solution that agrees with greedy, and by induction greedy is optimal. Then it's one pass after sorting, O(n log n)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 455 Assign Cookies](Easy/E01_AssignCookies.java) | try all matchings → sort + two pointers |
| Easy | [E02 · LC 860 Lemonade Change](Easy/E02_LemonadeChange.java) | search over change options → give a 10 first |
| Easy | [E03 · LC 1005 Max Sum After K Negations](Easy/E03_MaxSumAfterKNegations.java) | try all negation sequences → sort + flip negatives → counting |
| Medium | [M01 · LC 122 Best Time to Buy and Sell Stock II](Medium/M01_StockII.java) | DFS over buy/sell → DP states → sum of positive differences |
| Medium | [M02 · LC 670 Maximum Swap](Medium/M02_MaximumSwap.java) | try all swaps O(d²) → last occurrence of each digit O(d) |
| Medium | [M03 · LC 678 Valid Parenthesis String](Medium/M03_ValidParenthesisString.java) | try every '*' choice → DP → greedy low/high range |
| Hard | [H01 · LC 135 Candy](Hard/H01_Candy.java) | repeated fixing passes → two passes → one-pass slopes |
| Hard | [H02 · LC 330 Patching Array](Hard/H02_PatchingArray.java) | try patch sets → greedy reach `miss` |
