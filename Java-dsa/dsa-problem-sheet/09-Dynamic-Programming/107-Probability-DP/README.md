# Pattern 107 · Probability DP

## 1. Understand the concept — what problem does this pattern solve?
A random process runs step by step (dice, knight moves, soup servings, drawing points), and you want the **probability of an outcome**. The DP state is the process's current situation, and the value is either:
- **forward**: the probability of *being* in this state after t steps. Push the probability mass to the next states, multiplied by the transition probability.
- **backward**: the probability of *eventually succeeding* from this state = the average of the successor states' values.
```
forward:  P[t+1][s'] += P[t][s] · p(s → s')
backward: win(s) = Σ p(s → s') · win(s')
```

## 2. Understand brute force
Enumerate every random sequence (6ⁿ dice rolls, 8ᵏ knight paths) and add up the probability of the good ones. That's exponential.

## 3. Understand optimisation — why the new approach is better
Many sequences end in the same state, so the probability mass of each state is merged once per step: O(steps · states · branching). Further tricks:
- **sliding window** when the transition is uniform over a range (New 21 Game: the window of the last maxPts probabilities);
- **cap / converge**: Soup Servings tends to 1, so for large n the answer is 1;
- **closed form**: Airplane Seat is ½ for every n ≥ 2;
- **counting**: probability = favourable / total arrangements, with multinomials (Two Boxes).

Precision: work in `double`. Compare answers with a tolerance (1e-5 on LeetCode).

## Template
```java
double[] p = new double[S]; p[start] = 1;
for (int step = 0; step < T; step++) {
    double[] q = new double[S];
    for (int s = 0; s < S; s++) if (p[s] > 0)
        for (move m : moves(s)) q[next(s, m)] += p[s] * prob(m);
    p = q;
}
```

## Interview talk
> "Instead of listing every random sequence I track how much probability sits in each state after each step. A state's mass splits evenly over its moves. After k steps I add up the mass in the states I care about. That's O(k × states × moves)."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 1227 Airplane Seat Assignment Probability](Easy/E01_AirplaneSeat.java) | simulate all seatings → recurrence → ½ |
| Medium | [M01 · LC 688 Knight Probability in Chessboard](Medium/M01_KnightProbability.java) | 8ᵏ paths → forward DP on the board |
| Medium | [M02 · LC 808 Soup Servings](Medium/M02_SoupServings.java) | recursion → memo in units of 25 + cap at large n |
| Medium | [M03 · CSES 1725 Dice Probability](Medium/M03_DiceProbability.java) | 6ⁿ sequences → distribution of sums |
| Hard | [H01 · LC 837 New 21 Game](Hard/H01_New21Game.java) | O(n·maxPts) DP → sliding-window sum |
| Hard | [H02 · LC 1467 Probability of a Two Boxes Having The Same Number of Distinct Balls](Hard/H02_TwoBoxesSameDistinct.java) | all permutations → DP over colours with multinomials |
