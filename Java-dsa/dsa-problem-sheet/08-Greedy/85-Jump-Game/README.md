# Pattern 85 · Jump Game

## 1. Understand the concept — what problem does this pattern solve?
An array where each index says **where you can jump next**: reachability, minimum jumps, or the best path. Two main tools:
- **farthest reach (greedy)**: when every index lets you jump to *any* position within a range, track the farthest index reachable so far. Everything before it is reachable.
- **BFS by levels**: minimum jumps equals BFS levels, and the "window" form of BFS is exactly the greedy for Jump Game II.

```
nums = [2,3,1,1,4]
i=0 reach 2 │ i=1 reach 4 ≥ last ✓
levels: [0] → [1,2] → [3,4]   → 2 jumps
```
When jumps are **specific** (i ± nums[i], same values, bounded descents), it's a graph: use BFS/DFS. Use memoised DFS when moves form a DAG.

## 2. Understand brute force
DFS over every jump choice, which is exponential without memo. DP over indices (dp[i] = reachable / min jumps from earlier indices) is O(n·maxJump).

## 3. Understand optimisation — why the new approach is better
- Farthest reach: O(n), O(1) space.
- Jump Game II: BFS layers expressed as `[curStart, curEnd]` windows, O(n).
- Jump Game VII: sliding-window count / prefix sums of reachable indices, O(n).
- Jump Game IV: BFS over a value → indices map; **clear each value's list after use** to stay O(n).
- Jump Game V: moves go strictly downhill, so memoised DFS or processing in height order is O(n·d).

## Template
```java
int reach = 0;
for (int i = 0; i < n && i <= reach; i++) reach = Math.max(reach, i + nums[i]);
return reach >= n - 1;
```

## Interview talk
> "Any index up to the farthest reach is reachable, so I sweep once and extend the reach. For the minimum number of jumps, I treat ranges as BFS levels: the current window is one jump, and the farthest index reachable from it bounds the next window."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 55 Jump Game](Easy/E01_JumpGame.java) | DFS → DP → farthest reach |
| Medium | [M01 · LC 45 Jump Game II](Medium/M01_JumpGameII.java) | DP O(n²) → BFS windows O(n) |
| Medium | [M02 · LC 1306 Jump Game III](Medium/M02_JumpGameIII.java) *(revisited)* | specific jumps → graph BFS |
| Medium | [M03 · LC 1871 Jump Game VII](Medium/M03_JumpGameVII.java) | DP scanning the window O(n·len) → sliding count O(n) |
| Hard | [H01 · LC 1345 Jump Game IV](Hard/H01_JumpGameIV.java) | BFS re-scanning equal values O(n²) → clear value lists |
| Hard | [H02 · LC 1340 Jump Game V](Hard/H02_JumpGameV.java) | DFS without memo → memo DFS → sort by height DP |
