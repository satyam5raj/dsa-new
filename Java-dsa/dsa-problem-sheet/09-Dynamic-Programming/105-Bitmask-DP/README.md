# Pattern 105 · Bitmask DP

## 1. Understand the concept — what problem does this pattern solve?
When n is **small (≤ 20)** and the state is "**which items are already used or visited**", encode that set as an integer bitmask. Bit i set means item i has been used:
```
mask = 0b1011   → items {0, 1, 3} used
add item i:       mask | (1 << i)
is i used?        (mask >> i & 1) == 1
iterate submasks: for (s = mask; s > 0; s = (s - 1) & mask)
```
Typical states:
- `dp[mask]`: arrangements and assignments (Beautiful Arrangement, Can I Win);
- `dp[mask][last]`: paths and orderings where the last item matters (Hamiltonian paths, Shortest Superstring, TSP);
- `dp[mask] = (groups, loadOfLastGroup)`: packing into bins (Work Sessions, Elevator Rides);
- `dp[k][mask]` with submask enumeration: splitting a set into k groups (Fair Cookies).

## 2. Understand brute force
Try all n! orders or all kⁿ assignments: 20! ≈ 2·10¹⁸.

## 3. Understand optimisation — why the new approach is better
Most orders lead to the **same set of used items**, and the future only depends on that set (and maybe the last item). So the number of states is 2ⁿ (×n), and:
- `dp[mask][last]` costs O(2ⁿ·n²), about 4·10⁸ for n = 20 (borderline). For n ≤ 16 it's fast.
- Submask enumeration over all masks is O(3ⁿ) total.
- BFS over `(node, mask)` gives shortest paths that must visit all nodes.

## Template
```java
int full = (1 << n) - 1;
long[][] dp = new long[1 << n][n];
dp[1 << start][start] = 1;
for (int mask = 1; mask <= full; mask++)
    for (int last = 0; last < n; last++) if (dp[mask][last] != 0)
        for (int nxt = 0; nxt < n; nxt++) if ((mask >> nxt & 1) == 0)
            dp[mask | 1 << nxt][nxt] += dp[mask][last] * w(last, nxt);
```

## Interview talk
> "n is at most 16 or 20, which hints at 2ⁿ. The order I pick things in doesn't matter for the future, only which ones are used (and maybe which was last). So I make the used-set a bitmask and run DP over masks. That's O(2ⁿ·n²) instead of n!."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 1863 Sum of All Subset XOR Totals](Easy/E01_SubsetXorSum.java) *(revisited)* | recursion → enumerate masks → OR trick |
| Medium | [M01 · LC 526 Beautiful Arrangement](Medium/M01_BeautifulArrangement.java) *(revisited)* | backtracking → dp[mask] |
| Medium | [M02 · LC 464 Can I Win](Medium/M02_CanIWin.java) | minimax → memo over the used mask |
| Medium | [M03 · LC 1986 Min Work Sessions to Finish the Tasks](Medium/M03_MinSessions.java) | assignment backtracking → dp[mask] = (sessions, load) |
| Medium | [M04 · LC 2305 Fair Distribution of Cookies](Medium/M04_FairCookies.java) *(revisited)* | kⁿ assignments → dp[k][mask] with submasks |
| Hard | [H01 · LC 847 Shortest Path Visiting All Nodes](Hard/H01_ShortestPathAllNodes.java) | permutations → BFS over (node, mask) |
| Hard | [H02 · LC 943 Find the Shortest Superstring](Hard/H02_ShortestSuperstring.java) | n! orders → dp[mask][last] + reconstruction |
| Hard | [H03 · LC 1125 Smallest Sufficient Team](Hard/H03_SmallestSufficientTeam.java) | subsets of people → dp over skill masks |
| Hard | [H04 · CSES 1690 Hamiltonian Flights](Hard/H04_HamiltonianFlights.java) | DFS over paths → dp[mask][last] |
| Hard | [H05 · CSES 1653 Elevator Rides](Hard/H05_ElevatorRides.java) | permutations → dp[mask] = (rides, load) |
