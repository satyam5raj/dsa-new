# Pattern 90 · Recursion → Memoization

## 1. Understand the concept — what problem does this pattern solve?
Dynamic programming starts as **plain recursion that solves the same subproblem many times**. Memoization caches each subproblem's answer the first time it is computed:
```
fib(5)
├── fib(4)
│   ├── fib(3) ← computed here
│   │   ├── fib(2) …
│   └── fib(2)
└── fib(3)      ← and again here (and fib(2) three times…)
```
DP applies when there are:
- **overlapping subproblems**: the same arguments show up again and again;
- **optimal substructure**: the answer for a state is built from answers for smaller states.

## 2. Understand brute force
Write the recursion directly from the definition: "the answer at state X = combine(answers at the states X can move to)". It's correct, but the number of calls is exponential (fib ≈ 1.6ⁿ calls).

## 3. Understand optimisation — why the new approach is better
Each **distinct state** is now solved once. Time = (#states) × (work per state):
- Fibonacci: n states × O(1) → O(n);
- Unique Paths: m·n states × O(1);
- Word Break: n states × O(n) split points;
- Burst Balloons: n² intervals × O(n) choices of the *last* balloon → O(n³).

The recipe:
1. **Define the state**: the smallest set of arguments that pins down the rest of the problem, e.g. `(i)`, `(r, c)` or `(i, j)`.
2. **Write the recurrence and the base cases.**
3. Add `memo[state]`: check it at the start of the call, store before returning.
4. (Next pattern) Turn it into a bottom-up loop.

## Template
```java
Integer[] memo = new Integer[n + 1];
int solve(int i) {
    if (base case) return ...;
    if (memo[i] != null) return memo[i];
    int ans = combine(solve(smaller states));
    return memo[i] = ans;
}
```

## Interview talk
> "I'll write the recursion straight from the definition first. Subproblems repeat (the same i reached by different paths), so I add a memo keyed by the state. There are n states with O(k) work each, so it's O(n·k) instead of exponential."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 509 Fibonacci Number](Easy/E01_FibonacciNumber.java) *(revisited)* | recursion → memo → two variables |
| Easy | [E02 · LC 70 Climbing Stairs](Easy/E02_ClimbingStairs.java) | recursion → memo → tabulation |
| Easy | [E03 · LC 1137 N-th Tribonacci Number](Easy/E03_Tribonacci.java) | recursion → memo → three variables |
| Medium | [M01 · LC 62 Unique Paths](Medium/M01_UniquePaths.java) | recursion → memo on (r,c) → combinatorics |
| Medium | [M02 · LC 198 House Robber](Medium/M02_HouseRobber.java) | take/skip recursion → memo → two variables |
| Medium | [M03 · LC 139 Word Break](Medium/M03_WordBreak.java) | try every prefix → memo on start index → bottom-up |
| Hard | [H01 · LC 10 Regular Expression Matching](Hard/H01_RegexMatching.java) | recursion on (i,j) → memo → table |
| Hard | [H02 · LC 312 Burst Balloons](Hard/H02_BurstBalloons.java) | every burst order → interval memo on "last balloon" |
