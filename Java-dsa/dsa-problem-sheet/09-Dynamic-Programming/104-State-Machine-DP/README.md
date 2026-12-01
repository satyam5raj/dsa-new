# Pattern 104 · State Machine DP

## 1. Understand the concept — what problem does this pattern solve?
You walk through a sequence (days, positions, characters) and at each step you're in one of a **few modes**: holding a stock or not, cooling down, the last pick was even or odd, the last pair was swapped or not, how many trailing L's there are. Draw the modes as nodes and the allowed actions as arrows. The DP keeps **one best value per mode** and updates all modes each step:
```
          buy (−p)                      hold  = max(hold,  free − p)
  free ───────────► hold                free  = max(free,  hold + p)
   ▲  ◄───────────  │
   └─── sell (+p) ──┘
```
Extra rules become extra states or a counter:
- cooldown → a `cool` state;
- a fee → subtract it on sell;
- k transactions → a dimension `[t]`;
- an attendance rule → states (absences, trailing lates).

## 2. Understand brute force
Recurse over every action on every day: O(2ⁿ) or worse.

## 3. Understand optimisation — why the new approach is better
The future only depends on **the current mode**, not on how you got there. So you keep O(#modes) numbers per step: O(n·#modes) time and O(#modes) space. Writing down the diagram first prevents most bugs. When updating, use the previous step's values (save them in temporaries), or order the updates so a state never reads a value that was already updated in the same step.

## Template
```java
long hold = -INF, free = 0;              // per state: best value so far
for (int p : prices) {
    long newHold = Math.max(hold, free - p);
    long newFree = Math.max(free, hold + p);
    hold = newHold; free = newFree;
}
return free;
```

## Interview talk
> "I'll model it as a small state machine: holding or not holding, plus whatever the extra rule needs (a cooldown state, a transaction count). Each day every state takes the best of its incoming arrows from yesterday. That's O(n) time with a constant number of variables."

## Problems

| Tier | Problem | Brute → Optimized → Better |
|---|---|---|
| Easy | [E01 · LC 121 Best Time to Buy and Sell Stock](Easy/E01_StockI.java) *(revisited)* | all pairs → 2-state machine, one transaction |
| Medium | [M01 · LC 122 Best Time to Buy and Sell Stock II](Medium/M01_StockII.java) *(revisited)* | recursion → hold/free machine |
| Medium | [M02 · LC 309 Stock with Cooldown](Medium/M02_StockCooldown.java) | recursion → hold / sold / rest |
| Medium | [M03 · LC 714 Stock with Transaction Fee](Medium/M03_StockFee.java) | recursion → hold/free with fee |
| Medium | [M04 · LC 1911 Maximum Alternating Subsequence Sum](Medium/M04_MaxAlternatingSum.java) | subsets → even/odd states → sum of rises |
| Hard | [H01 · LC 123 Stock III](Hard/H01_StockIII.java) | split point O(n²) → prefix/suffix → 4 states |
| Hard | [H02 · LC 188 Stock IV](Hard/H02_StockIV.java) | recursion → dp[k] buy/sell → unlimited when k ≥ n/2 |
| Hard | [H03 · LC 552 Student Attendance Record II](Hard/H03_AttendanceRecordII.java) | all 3ⁿ strings → 6 states → 6×6 matrix power |
| Hard | [H04 · LC 801 Min Swaps To Make Sequences Increasing](Hard/H04_MinSwapsIncreasing.java) | 2ⁿ swap sets → keep/swap states |
